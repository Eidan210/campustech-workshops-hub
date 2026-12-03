package com.campustech.hub.config;

import com.campustech.hub.model.Role;
import com.campustech.hub.model.User;
import com.campustech.hub.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Locale;

@Configuration
public class DataInitializer {
    @Bean
    public CommandLineRunner createInitialAdmin(UserRepository userRepository,
                                                PasswordEncoder passwordEncoder,
                                                @Value("${app.admin.name}") String adminName,
                                                @Value("${app.admin.email}") String adminEmail,
                                                @Value("${app.admin.password}") String adminPassword) {
        return args -> {

            String email = adminEmail.strip().toLowerCase(Locale.ROOT);

            if (userRepository.existsByEmail(email)) {
                return;
            }

            User admin = new User(
                    adminName,
                    email,
                    passwordEncoder.encode(adminPassword),
                    Role.ADMIN
            );

            userRepository.save(admin);

        };
    }
}
