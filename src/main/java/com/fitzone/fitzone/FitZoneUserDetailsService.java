package com.fitzone.fitzone;

import com.fitzone.fitzone.model.User;
import com.fitzone.fitzone.repository.UserRepository;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import org.springframework.stereotype.Service;

import java.util.Locale;

@Service
public class FitZoneUserDetailsService
        implements UserDetailsService {

    private final UserRepository userRepository;

    public FitZoneUserDetailsService(
            UserRepository userRepository) {

        this.userRepository = userRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username)
            throws UsernameNotFoundException {

        String email = username.trim()
                .toLowerCase(Locale.ROOT);

        User user = userRepository
                .findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException(
                        "User not found: " + email));

        // Get role from database
        String role = user.getRole()
                .trim()
                .toUpperCase(Locale.ROOT);

        // Add ROLE_ prefix if missing
        if (!role.startsWith("ROLE_")) {
            role = "ROLE_" + role;
        }

        // Return user details to Spring Security
        return org.springframework.security.core.userdetails.User
                .withUsername(user.getEmail())
                .password(user.getPassword())
                .authorities(role)
                .disabled(!user.isActive())
                .build();
    }
}