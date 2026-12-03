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

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationProvider authenticationProvider(
            FitZoneUserDetailsService userDetailsService,
            PasswordEncoder passwordEncoder) {

        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();

        provider.setUserDetailsService(userDetailsService);
        provider.setPasswordEncoder(passwordEncoder);

        return provider;
    }

    @Bean
    public AuthenticationSuccessHandler authenticationSuccessHandler() {

        return (request, response, authentication) -> {

            for (GrantedAuthority authority : authentication.getAuthorities()) {

                String role = authority.getAuthority();

                if (role.equals("ROLE_ADMIN")
                        || role.equals("ADMIN")) {
                    response.sendRedirect("/admin/dashboard");
                    return;
                }

                if (role.equals("ROLE_TRAINER")
                        || role.equals("TRAINER")) {
                    response.sendRedirect("/trainer/dashboard");
                    return;
                }

                if (role.equals("ROLE_CLIENT")
                        || role.equals("CLIENT")) {
                    response.sendRedirect("/client/dashboard");
                    return;
                }
            }

            response.sendRedirect("/");
        };
    }

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            AuthenticationProvider authenticationProvider,
            AuthenticationSuccessHandler successHandler)
            throws Exception {

        http
                .authenticationProvider(authenticationProvider)

                .authorizeHttpRequests(auth -> auth

                        .requestMatchers(
                                "/",
                                "/login",
                                "/register",
                                "/register/**",
                                "/forgot-password",
                                "/reset-password",
                                "/enquiry",
                                "/contact",
                                "/about",
                                "/error")
                        .permitAll()

                        .requestMatchers(
                                "/css/**",
                                "/js/**",
                                "/images/**",
                                "/fonts/**",
                                "/webjars/**",
                                "/favicon.ico")
                        .permitAll()

                        .requestMatchers("/admin/**")
                        .hasAnyAuthority("ROLE_ADMIN", "ADMIN")

                        .requestMatchers("/trainer/**")
                        .hasAnyAuthority("ROLE_TRAINER", "TRAINER")

                        .requestMatchers("/client/**")
                        .hasAnyAuthority("ROLE_CLIENT", "CLIENT")

                        .anyRequest().authenticated())

                .formLogin(form -> form
                        .loginPage("/login")
                        .loginProcessingUrl("/login")
                        .usernameParameter("email")
                        .passwordParameter("password")
                        .successHandler(successHandler)
                        .failureUrl("/login?error")
                        .permitAll())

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