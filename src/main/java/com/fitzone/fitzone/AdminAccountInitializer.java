package com.fitzone.fitzone;

import com.fitzone.fitzone.model.User;
import com.fitzone.fitzone.repository.UserRepository;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class AdminAccountInitializer {

    @Bean
    public CommandLineRunner createAdminAccount(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {

        return args -> {

            String adminEmail = "admin@fitzone.com";
            String adminPassword = "Admin@123";

            // Find existing Admin or create new one
            User admin = userRepository
                    .findByEmail(adminEmail)
                    .orElse(new User());

            // Admin account details
            admin.setFullName("FitZone Admin");
            admin.setEmail(adminEmail);
            admin.setRole("ADMIN");
            admin.setActive(true);

            // Encrypt Admin password
            admin.setPassword(
                    passwordEncoder.encode(adminPassword));

            // Save Admin account
            userRepository.save(admin);

            // Read saved account from database
            User savedAdmin = userRepository
                    .findByEmail(adminEmail)
                    .orElseThrow();

            // Check password
            boolean passwordMatches = passwordEncoder.matches(
                    adminPassword,
                    savedAdmin.getPassword());

            // Print result in terminal
            System.out.println("--------------------------------");
            System.out.println("FITZONE ADMIN ACCOUNT");
            System.out.println("Email: " + savedAdmin.getEmail());
            System.out.println("Role: " + savedAdmin.getRole());
            System.out.println("Active: " + savedAdmin.isActive());
            System.out.println(
                    "Admin password match: " + passwordMatches);
            System.out.println("--------------------------------");
        };
    }
}