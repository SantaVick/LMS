package com.Notification.config;

import org.springframework.context.annotation.Bean;

@Bean
public RestTemplate restTemplate() {
    return new RestTemplate();
}
