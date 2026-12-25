
package com.greenhaven.backend.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.greenhaven.backend.entity.User;
import com.greenhaven.backend.entity.UserRole;
import com.greenhaven.backend.repository.UserRepository;

@Configuration
public class AdminInitializer {

    @Value("${app.admin.email:}")
    private String adminEmail;

    @Value("${app.admin.password:}")
    private String adminPassword;

    @Value("${app.admin.full-name:Green Haven Admin}")
    private String adminFullName;

    @Value("${app.admin.phone:0770000000}")
    private String adminPhone;

    @Bean
    CommandLineRunner createInitialAdmin(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {

        return args -> {

            if (adminEmail.isBlank() || adminPassword.isBlank()) {
                System.out.println(
                    "Admin setup skipped. Configure admin credentials.");
                return;
            }

            if (userRepository.existsByEmail(adminEmail)) {
                System.out.println("Admin account already exists.");
                return;
            }

            User admin = new User();

            admin.setFullName(adminFullName);
            admin.setEmail(adminEmail);
            admin.setPassword(
                passwordEncoder.encode(adminPassword));
            admin.setPhone(adminPhone);
            admin.setRole(UserRole.ADMIN);
            admin.setActive(true);

            userRepository.save(admin);

            System.out.println("Initial Admin account created successfully.");
        };
    }
}
