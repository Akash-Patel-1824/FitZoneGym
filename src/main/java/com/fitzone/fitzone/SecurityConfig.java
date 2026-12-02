package com.fitzone.fitzone;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;

import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@Configuration
public class SecurityConfig {

    // BCrypt password encryption
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // Authentication provider
    @Bean
    public AuthenticationProvider authenticationProvider(
            FitZoneUserDetailsService userDetailsService,
            PasswordEncoder passwordEncoder) {

        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();

        provider.setUserDetailsService(userDetailsService);
        provider.setPasswordEncoder(passwordEncoder);

        return provider;
    }

    // Redirect after successful login
    @Bean
    public AuthenticationSuccessHandler authenticationSuccessHandler() {

        return new AuthenticationSuccessHandler() {

            @Override
            public void onAuthenticationSuccess(
                    HttpServletRequest request,
                    HttpServletResponse response,
                    Authentication authentication)
                    throws IOException, ServletException {

                for (GrantedAuthority authority : authentication.getAuthorities()) {

                    String role = authority.getAuthority();

                    // Admin
                    if (role.equals("ROLE_ADMIN")
                            || role.equals("ADMIN")) {

                        response.sendRedirect("/admin/dashboard");
                        return;
                    }

                    // Trainer
                    if (role.equals("ROLE_TRAINER")
                            || role.equals("TRAINER")) {

                        response.sendRedirect("/trainer/dashboard");
                        return;
                    }

                    // Client
                    if (role.equals("ROLE_CLIENT")
                            || role.equals("CLIENT")) {

                        response.sendRedirect("/client/dashboard");
                        return;
                    }
                }

                response.sendRedirect("/");
            }
        };
    }

    // Spring Security configuration
    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            AuthenticationProvider authenticationProvider,
            AuthenticationSuccessHandler authenticationSuccessHandler)
            throws Exception {

        http
                .authenticationProvider(authenticationProvider)

                .authorizeHttpRequests(auth -> auth

                        // Public pages
                        .requestMatchers(
                                "/",
                                "/login",
                                "/register",
                                "/register/**",
                                "/forgot-password",
                                "/reset-password",
                                "/enquiry",
                                "/contact",
                                "/about")
                        .permitAll()

                        // Static resources
                        .requestMatchers(
                                "/css/**",
                                "/js/**",
                                "/images/**",
                                "/fonts/**",
                                "/webjars/**",
                                "/favicon.ico")
                        .permitAll()

                        // Admin pages
                        .requestMatchers("/admin/**")
                        .hasAnyAuthority("ROLE_ADMIN", "ADMIN")

                        // Trainer pages
                        .requestMatchers("/trainer/**")
                        .hasAnyAuthority("ROLE_TRAINER", "TRAINER")

                        // Client pages
                        .requestMatchers("/client/**")
                        .hasAnyAuthority("ROLE_CLIENT", "CLIENT")

                        // Other requests
                        .anyRequest().authenticated())

                // Login configuration
                .formLogin(form -> form

                        .loginPage("/login")

                        .loginProcessingUrl("/login")

                        .usernameParameter("email")

                        .passwordParameter("password")

                        .successHandler(authenticationSuccessHandler)

                        .failureUrl("/login?error")

                        .permitAll())

                // Logout configuration
                .logout(logout -> logout

                        .logoutUrl("/logout")

                        .logoutSuccessUrl("/login?logout")

                        .invalidateHttpSession(true)

                        .clearAuthentication(true)

                        .deleteCookies("JSESSIONID")

                        .permitAll());

        return http.build();
    }
}