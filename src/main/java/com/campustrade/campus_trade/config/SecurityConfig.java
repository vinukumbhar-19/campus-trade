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

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {

        http
            // Allow access to all Campus Trade pages.
            // Login and user access are currently handled
            // by our own controllers/session logic.
            .authorizeHttpRequests(auth -> auth
                .requestMatchers(
                    "/",
                    "/login",
                    "/register",
                    "/browse",
                    "/sell",
                    "/profile",
                    "/profile/**",
                    "/item/**",
                    "/my-listings",
                    "/css/**",
                    "/js/**",
                    "/images/**",
                    "/uploads/**"
                ).permitAll()
                .anyRequest().permitAll()
            )

            // We are using our own login form/controller.
            .formLogin(form -> form.disable())

            // Logout is handled by our own /logout controller.
            .logout(logout -> logout.disable())

            // Currently disabled because your custom login
            // controller is not using Spring Security authentication.
            .csrf(csrf -> csrf.disable());

        return http.build();
    }

    /**
     * BCrypt encoder used when storing user passwords.
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}