package com.Notification.service;

import com.Notification.Model.Notification;
import com.Notification.Model.UserPreferences;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import jakarta.mail.internet.MimeMessage;
import java.util.Map;

@Service
@Slf4j
@RequiredArgsConstructor
public class EmailService {

    private final JavaMailSender mailSender;
    private final TemplateEngine templateEngine;

    @Value("${app.notification.email.from-address}")
    private String fromAddress;

    public void sendEmail(Notification notification, UserPreferences preferences, Map<String, Object> templateData) {
        if (!preferences.isEmailEnabled() || preferences.getEmail() == null) {
            throw new IllegalStateException("Email notifications are disabled or email not configured");
        }

        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setFrom(fromAddress);
            helper.setTo(preferences.getEmail());
            helper.setSubject(notification.getTitle());

            // Process template if template name is provided, otherwise use plain text
            String content;
            if (templateData != null && templateData.containsKey("template")) {
                String templateName = (String) templateData.get("template");
                Context context = new Context();
                templateData.forEach(context::setVariable);
                content = templateEngine.process(templateName, context);
                helper.setText(content, true); // true indicates HTML
            } else {
                helper.setText(notification.getMessage());
            }

            mailSender.send(message);
            log.info("Email sent successfully to: {} using template: {}",
                    preferences.getEmail(),
                    templateData != null ? templateData.get("template") : "plain");

        } catch (Exception e) {
            log.error("Failed to send email: {}", e.getMessage());
            throw new RuntimeException("Failed to send email", e);
        }
    }
}
