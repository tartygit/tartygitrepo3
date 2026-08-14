package com.cth.sdm.service;

import com.cth.sdm.entity.User;
import com.cth.sdm.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final SystemSettingService settingService;

    @Value("${sdm.auth.sms.enabled:false}")
    private boolean defaultSmsEnabled;

    @Value("${sdm.auth.email.enabled:false}")
    private boolean defaultEmailEnabled;

    public User createUser(User user) {
        if (userRepository.existsByUsername(user.getUsername())) {
            throw new IllegalArgumentException("Username already exists: " + user.getUsername());
        }
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setFailedAttempts(0);
        user.setAccountNonLocked(true);
        user.setEnabled(true);
        if (user.getPasswordExpiryDate() == null) {
            user.setPasswordExpiryDate(LocalDateTime.now().plusDays(90));
        }

        User saved = userRepository.save(user);

        // Check toggle switches for SMS/Email auth on account creation
        boolean smsEnabled = settingService.getBooleanSetting("AUTH_SMS_ENABLED", defaultSmsEnabled);
        boolean emailEnabled = settingService.getBooleanSetting("AUTH_EMAIL_ENABLED", defaultEmailEnabled);

        if (smsEnabled) {
            System.out.println("[SMS NOTIFICATION SIMULATOR] Account created for " + saved.getUsername() + ". Verification SMS sent to " + saved.getPhone());
        }
        if (emailEnabled) {
            System.out.println("[EMAIL NOTIFICATION SIMULATOR] Account created for " + saved.getUsername() + ". Verification Email sent to " + saved.getEmail());
        }

        return saved;
    }

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    public User lockUser(Long userId) {
        User u = userRepository.findById(userId).orElseThrow(() -> new IllegalArgumentException("User not found"));
        u.setAccountNonLocked(false);
        return userRepository.save(u);
    }

    public User unlockUser(Long userId) {
        User u = userRepository.findById(userId).orElseThrow(() -> new IllegalArgumentException("User not found"));
        u.setAccountNonLocked(true);
        u.setFailedAttempts(0);
        return userRepository.save(u);
    }

    public User resetPassword(Long userId, String newPassword) {
        User u = userRepository.findById(userId).orElseThrow(() -> new IllegalArgumentException("User not found"));
        u.setPassword(passwordEncoder.encode(newPassword));
        u.setPasswordExpiryDate(LocalDateTime.now().plusDays(90));
        return userRepository.save(u);
    }

    public void initDefaultUsers() {
        if (!userRepository.existsByUsername("admin")) {
            createUser(User.builder()
                    .username("admin")
                    .password("admin123")
                    .fullName("System Administrator")
                    .email("admin@cth.com")
                    .phone("+10000000000")
                    .role("ROLE_ADMIN")
                    .build());
        }
        if (!userRepository.existsByUsername("maker")) {
            createUser(User.builder()
                    .username("maker")
                    .password("maker123")
                    .fullName("Default Maker")
                    .email("maker@cth.com")
                    .phone("+10000000001")
                    .role("ROLE_MAKER")
                    .build());
        }
        if (!userRepository.existsByUsername("checker")) {
            createUser(User.builder()
                    .username("checker")
                    .password("checker123")
                    .fullName("Default Checker")
                    .email("checker@cth.com")
                    .phone("+10000000002")
                    .role("ROLE_CHECKER")
                    .build());
        }
    }
}
