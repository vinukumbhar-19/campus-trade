package com.campustrade.campus_trade.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    // =========================================================
    // PASSWORD ENCODER
    // =========================================================

    @Bean
    public PasswordEncoder passwordEncoder() {

        return new BCryptPasswordEncoder();
    }

    // =========================================================
    // SECURITY CONFIGURATION
    // =========================================================

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http) throws Exception {

        http
            // -------------------------------------------------
            // CSRF
            // -------------------------------------------------
            .csrf(csrf -> csrf.disable())

            // -------------------------------------------------
            // AUTHORIZATION
            // -------------------------------------------------
            .authorizeHttpRequests(auth -> auth

                // PUBLIC PAGES
                .requestMatchers(
                        "/",
                        "/login",
                        "/register",
                        "/css/**",
                        "/js/**",
                        "/images/**",
                        "/uploads/**",
                        "/favicon.ico"
                ).permitAll()

                // PUBLIC BROWSE
                .requestMatchers(
                        "/browse",
                        "/item/**"
                ).permitAll()

                // ALL OTHER REQUESTS
                .anyRequest().permitAll()
            )

            // -------------------------------------------------
            // SPRING SECURITY FORM LOGIN
            // -------------------------------------------------
            .formLogin(form -> form.disable())

            // -------------------------------------------------
            // SPRING SECURITY LOGOUT
            // -------------------------------------------------
            .logout(logout -> logout.disable());

        return http.build();
    }
}