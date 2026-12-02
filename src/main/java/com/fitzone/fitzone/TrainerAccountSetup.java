package com.fitzone.fitzone;

import com.fitzone.fitzone.model.User;
import com.fitzone.fitzone.repository.UserRepository;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class TrainerAccountSetup {

        @Bean
        public CommandLineRunner createTrainerAccounts(
                        UserRepository userRepository,
                        PasswordEncoder passwordEncoder) {

                return args -> {

                        createTrainer(
                                        userRepository,
                                        passwordEncoder,
                                        "rahul@fitzone.com",
                                        "Rahul@123");

                        createTrainer(
                                        userRepository,
                                        passwordEncoder,
                                        "   ",
                                        "Arjun@123");

                        createTrainer(
                                        userRepository,
                                        passwordEncoder,
                                        "priya@fitzone.com",
                                        "Priya@123");

                        System.out.println("Trainer login accounts created successfully!");
                };
        }

        private void createTrainer(
                        UserRepository userRepository,
                        PasswordEncoder passwordEncoder,
                        String email,
                        String password) {

                User user = userRepository.findByEmail(email)
                                .orElse(new User());

                user.setEmail(email);
                user.setPassword(passwordEncoder.encode(password));
                user.setRole("TRAINER");

                userRepository.save(user);
        }
}