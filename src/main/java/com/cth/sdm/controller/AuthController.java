package com.cth.sdm.controller;

import com.cth.sdm.entity.User;
import com.cth.sdm.repository.UserRepository;
import com.cth.sdm.service.SystemSettingService;
import com.cth.sdm.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserRepository userRepository;
    private final UserService userService;
    private final PasswordEncoder passwordEncoder;
    private final SystemSettingService settingService;

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest req, HttpServletRequest request) {
        boolean ldapEnabled = settingService.getBooleanSetting("AUTH_LDAP_ENABLED", false);
        if (ldapEnabled) {
            // LDAP simulated check
            System.out.println("[LDAP AUTHENTICATION] Authenticating " + req.getUsername() + " against Active Directory...");
        }

        return userRepository.findByUsername(req.getUsername())
                .map(u -> {
                    if (!u.getAccountNonLocked()) {
                        return ResponseEntity.status(403).body((Object) Map.of("error", "Account is locked"));
                    }
                    if (!passwordEncoder.matches(req.getPassword(), u.getPassword())) {
                        u.setFailedAttempts(u.getFailedAttempts() + 1);
                        if (u.getFailedAttempts() >= 3) {
                            u.setAccountNonLocked(false);
                        }
                        userRepository.save(u);
                        return ResponseEntity.status(401).body((Object) Map.of("error", "Invalid credentials"));
                    }
                    u.setFailedAttempts(0);
                    userRepository.save(u);

                    // Set Spring Security Context & Session
                    UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                            u.getUsername(),
                            null,
                            List.of(new SimpleGrantedAuthority(u.getRole()))
                    );
                    SecurityContext sc = SecurityContextHolder.getContext();
                    sc.setAuthentication(authToken);

                    HttpSession session = request.getSession(true);
                    session.setAttribute(HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY, sc);

                    return ResponseEntity.ok(Map.of(
                            "username", u.getUsername(),
                            "fullName", u.getFullName(),
                            "role", u.getRole(),
                            "ldapEnabled", ldapEnabled
                    ));
                })
                .orElseGet(() -> ResponseEntity.status(401).body(Map.of("error", "User not found")));
    }

    @GetMapping("/config")
    public ResponseEntity<?> getAuthConfig() {
        return ResponseEntity.ok(Map.of(
                "ldapEnabled", settingService.getBooleanSetting("AUTH_LDAP_ENABLED", false),
                "smsEnabled", settingService.getBooleanSetting("AUTH_SMS_ENABLED", false),
                "emailEnabled", settingService.getBooleanSetting("AUTH_EMAIL_ENABLED", false),
                "approverNotificationEnabled", settingService.getBooleanSetting("NOTIFICATION_APPROVER_ENABLED", false)
        ));
    }

    @PostMapping("/config")
    public ResponseEntity<?> updateAuthConfig(@RequestBody Map<String, Boolean> config) {
        if (config.containsKey("ldapEnabled")) {
            settingService.setSetting("AUTH_LDAP_ENABLED", String.valueOf(config.get("ldapEnabled")), "Toggle LDAP active directory authentication");
        }
        if (config.containsKey("smsEnabled")) {
            settingService.setSetting("AUTH_SMS_ENABLED", String.valueOf(config.get("smsEnabled")), "Toggle SMS authentication / notifications");
        }
        if (config.containsKey("emailEnabled")) {
            settingService.setSetting("AUTH_EMAIL_ENABLED", String.valueOf(config.get("emailEnabled")), "Toggle email authentication / notifications");
        }
        if (config.containsKey("approverNotificationEnabled")) {
            settingService.setSetting("NOTIFICATION_APPROVER_ENABLED", String.valueOf(config.get("approverNotificationEnabled")), "Toggle approver email/SMS notifications");
        }
        return ResponseEntity.ok(Map.of("message", "Configuration updated successfully"));
    }

    @Data
    public static class LoginRequest {
        private String username;
        private String password;
    }
}
