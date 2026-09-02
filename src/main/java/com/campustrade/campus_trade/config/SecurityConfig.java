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
    // SECURITY FILTER CHAIN
    // =========================================================

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http) throws Exception {

        http

            // =================================================
            // CSRF
            // =================================================
            // Disabled because the current project uses
            // custom session-based authentication.
            // =================================================

            .csrf(csrf -> csrf.disable())


            // =================================================
            // AUTHORIZATION
            // =================================================

            .authorizeHttpRequests(auth -> auth

                // -------------------------------------------------
                // PUBLIC PAGES
                // -------------------------------------------------

                .requestMatchers(
                        "/",
                        "/login",
                        "/register",
                        "/forgot-password",
                        "/reset-password",
                        "/browse",
                        "/item/**",

                        // CSS
                        "/css/**",

                        // JavaScript
                        "/js/**",

                        // Images
                        "/images/**",

                        // Uploaded item images
                        "/uploads/**",

                        // Favicon
                        "/favicon.ico"
                ).permitAll()


                // -------------------------------------------------
                // OTHER REQUESTS
                // -------------------------------------------------

                /*
                 * UserController, ItemController and other
                 * controllers perform their own session checks.
                 */
                .anyRequest().permitAll()
            )


            // =================================================
            // SPRING SECURITY LOGIN
            // =================================================

            /*
             * We are NOT using Spring Security's default
             * login system.
             *
             * Login is handled by:
             *
             * UserController -> /login
             */

            .formLogin(form -> form.disable())


            // =================================================
            // SPRING SECURITY LOGOUT
            // =================================================

            /*
             * Logout is handled by:
             *
             * UserController -> /logout
             *
             * Therefore Spring Security logout is disabled.
             */

            .logout(logout -> logout.disable());


        return http.build();
    }
}