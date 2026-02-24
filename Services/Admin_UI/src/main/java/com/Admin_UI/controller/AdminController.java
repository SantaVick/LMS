package com.Admin_UI.controller;

import com.Admin_UI.service.GatewayService;
import com.Admin_UI.service.SessionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientService;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import java.util.Map;
import java.util.HashMap;

@Controller
@RequestMapping("/admin")
public class AdminController {

    @Autowired
    private GatewayService gatewayService;

    @Autowired
    private SessionService sessionService;

    @Autowired
    private OAuth2AuthorizedClientService authorizedClientService;

    // =================== PAGE RENDERING ENDPOINTS (Return HTML) ===================

    @GetMapping("/dashboard")
    public String adminDashboard(Model model, OAuth2AuthenticationToken auth) {
        sessionService.addUserAttributesToModel(auth, model);
        model.addAttribute("pageTitle", "Admin Dashboard");
        return "admin/admin-dashboard";
    }

    @GetMapping("/users")
    public String userManagement(Model model, OAuth2AuthenticationToken auth) {
        sessionService.addUserAttributesToModel(auth, model);
        model.addAttribute("pageTitle", "User Management");
        return "admin/user-management";
    }

    @GetMapping("/users/create")
    public String createUserForm(Model model, OAuth2AuthenticationToken auth) {
        sessionService.addUserAttributesToModel(auth, model);
        model.addAttribute("pageTitle", "Create User");
        return "admin/create-user";
    }

    @GetMapping("/users/{id}/edit")
    public String editUserForm(@PathVariable String id,
                               Model model,
                               OAuth2AuthenticationToken auth) {
        sessionService.addUserAttributesToModel(auth, model);
        model.addAttribute("pageTitle", "Edit User");
        model.addAttribute("userId", id);
        return "admin/edit-user";
    }

    @GetMapping("/roles")
    public String roleManagement(Model model, OAuth2AuthenticationToken auth) {
        sessionService.addUserAttributesToModel(auth, model);
        model.addAttribute("pageTitle", "Role Management");
        return "admin/role-management";
    }

    @GetMapping("/analytics")
    public String systemAnalytics(Model model,
                                  @RequestParam(defaultValue = "month") String period,
                                  OAuth2AuthenticationToken auth) {
        sessionService.addUserAttributesToModel(auth, model);
        model.addAttribute("pageTitle", "System Analytics");
        return "admin/system-analytics";
    }

    // =================== API ENDPOINTS (Return JSON) ===================

    @GetMapping("/api/users")
    @ResponseBody
    public Mono<Map<String, Object>> getUsersApi(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String sort,
            OAuth2AuthenticationToken auth) {

        return gatewayService.getAllUsers(Map.class, auth)
                .map(result -> {
                    Map<String, Object> response = new HashMap<>();
                    if (result instanceof Map) {
                        return (Map<String, Object>) result;
                    } else {
                        response.put("content", result);
                        response.put("totalElements", 1);
                        response.put("totalPages", 1);
                        response.put("number", page);
                        response.put("size", size);
                        response.put("first", page == 0);
                        response.put("last", true);
                        return response;
                    }
                });
    }

    @GetMapping("/api/users/{id}")
    @ResponseBody
    public Mono<Object> getUserByIdApi(@PathVariable String id, OAuth2AuthenticationToken auth) {
        return gatewayService.getUserById(id, Object.class, auth);
    }

    @PostMapping("/api/users")
    @ResponseBody
    public Mono<Object> createUserApi(@RequestBody Map<String, Object> userData, OAuth2AuthenticationToken auth) {
        return gatewayService.createUser(userData, Object.class, auth);
    }

    @PutMapping("/api/users/{id}")
    @ResponseBody
    public Mono<Object> updateUserApi(@PathVariable String id,
                                      @RequestBody Map<String, Object> userData,
                                      OAuth2AuthenticationToken auth) {
        return gatewayService.updateUser(id, userData, Object.class, auth);
    }

    @DeleteMapping("/api/users/{id}")
    @ResponseBody
    public Mono<String> deleteUserApi(@PathVariable String id, OAuth2AuthenticationToken auth) {
        return gatewayService.deleteUser(id, auth)
                .thenReturn("User deleted successfully");
    }

    @GetMapping("/api/users/stats")
    @ResponseBody
    public Mono<Map<String, Object>> getUserStatsApi(OAuth2AuthenticationToken auth) {
        // Create mock stats for now - replace with actual implementation
        return Mono.just(Map.of(
                "total", 150,
                "activeToday", 45,
                "newThisMonth", 23,
                "pending", 5
        ));
    }

    @GetMapping("/api/roles")
    @ResponseBody
    public Mono<Object> getRolesApi(OAuth2AuthenticationToken auth) {
        return gatewayService.getAllRoles(Object.class, auth);
    }

    @GetMapping("/api/roles/{id}")
    @ResponseBody
    public Mono<Object> getRoleByIdApi(@PathVariable String id, OAuth2AuthenticationToken auth) {
        return gatewayService.getRoleById(id, Object.class, auth);
    }

    @PostMapping("/api/roles")
    @ResponseBody
    public Mono<Object> createRoleApi(@RequestBody Map<String, Object> roleData, OAuth2AuthenticationToken auth) {
        return gatewayService.createRole(roleData, Object.class, auth);
    }

    @PutMapping("/api/roles/{id}")
    @ResponseBody
    public Mono<Object> updateRoleApi(@PathVariable String id,
                                      @RequestBody Map<String, Object> roleData,
                                      OAuth2AuthenticationToken auth) {
        return gatewayService.updateRole(id, roleData, Object.class, auth);
    }

    @DeleteMapping("/api/roles/{id}")
    @ResponseBody
    public Mono<String> deleteRoleApi(@PathVariable String id, OAuth2AuthenticationToken auth) {
        return gatewayService.deleteRole(id, auth)
                .thenReturn("Role deleted successfully");
    }

    @GetMapping("/api/roles/stats")
    @ResponseBody
    public Mono<Map<String, Object>> getRoleStatsApi(OAuth2AuthenticationToken auth) {
        return Mono.just(Map.of(
                "totalRoles", 8,
                "usersPerRole", Map.of("ADMIN", 3, "INSTRUCTOR", 12, "STUDENT", 135)
        ));
    }

    @GetMapping("/api/dashboard/stats")
    @ResponseBody
    public Mono<Map<String, Object>> getDashboardStatsApi(OAuth2AuthenticationToken auth) {
        return gatewayService.getAdminDashboardStats(auth)
                .map(stats -> {
                    if (stats instanceof Map) {
                        return (Map<String, Object>) stats;
                    }
                    return Map.of(
                            "totalUsers", 150,
                            "totalCourses", 45,
                            "activeSessions", 23,
                            "revenue", 15000
                    );
                });
    }

    @GetMapping("/api/dashboard/recent-activity")
    @ResponseBody
    public Mono<Object> getRecentActivityApi(@RequestParam(defaultValue = "10") int limit,
                                             OAuth2AuthenticationToken auth) {
        return gatewayService.getRecentActivity("admin", limit, Object.class, auth);
    }

    @GetMapping("/api/analytics")
    @ResponseBody
    public Mono<Object> getAnalyticsApi(@RequestParam String type,
                                        @RequestParam(defaultValue = "month") String period,
                                        OAuth2AuthenticationToken auth) {
        return gatewayService.getSystemAnalytics(type, period, Object.class, auth);
    }

    @GetMapping("/settings")
    public String systemSettings(Model model,
                                  @RequestParam(defaultValue = "month") String period,
                                  OAuth2AuthenticationToken auth) {
        sessionService.addUserAttributesToModel(auth, model);
        model.addAttribute("pageTitle", "System settings");
        return "admin/system-settings";
    }

}