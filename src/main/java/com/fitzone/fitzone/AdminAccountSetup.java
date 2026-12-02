package com.fitzone.fitzone;

import com.fitzone.fitzone.model.User;
import com.fitzone.fitzone.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class AdminAccountSetup {

    @Bean
    public CommandLineRunner createAdmin(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {

        return args -> {

            String email = "admin@fitzone.com";
            String password = "Admin@123";

            User admin = userRepository.findByEmail(email)
                    .orElseGet(User::new);

            admin.setFullName("FitZone Admin");
            admin.setEmail(email);
            admin.setPassword(passwordEncoder.encode(password));
            admin.setRole("ADMIN");
            admin.setActive(true);

            userRepository.save(admin);

            System.out.println("Admin account created or updated!");
        };
    }
}