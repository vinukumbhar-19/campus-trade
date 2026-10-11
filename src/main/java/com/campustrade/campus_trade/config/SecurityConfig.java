package com.campustrade.campus_trade.config;

import java.io.IOException;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.filter.OncePerRequestFilter;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http) throws Exception {

        http
            .csrf(csrf -> csrf.disable())

            .authorizeHttpRequests(auth -> auth
                .anyRequest().permitAll()
            )

            .formLogin(form -> form.disable())
            .logout(logout -> logout.disable())

            .addFilterBefore(
                new PaymentLoginFilter(),
                org.springframework.security.web
                    .context.SecurityContextHolderFilter.class
            );

        return http.build();
    }

    /**
     * Requires the existing custom session login
     * before checkout and payment operations.
     */
    private static class PaymentLoginFilter
            extends OncePerRequestFilter {

        @Override
        protected boolean shouldNotFilter(
                HttpServletRequest request) {

            String path = request.getServletPath();

            // Protect checkout and every payment API.
            return !(
                path.equals("/payments/checkout")
                || path.startsWith("/api/payments/")
            );
        }

        @Override
        protected void doFilterInternal(
                HttpServletRequest request,
                HttpServletResponse response,
                FilterChain filterChain)
                throws ServletException, IOException {

            HttpSession session = request.getSession(false);

            boolean loggedIn =
                session != null
                && session.getAttribute("loggedInUser") != null;

            if (!loggedIn) {
                String path = request.getServletPath();

                if (path.equals("/payments/checkout")
                        && "GET".equalsIgnoreCase(
                                request.getMethod())) {

                    String query = request.getQueryString();

                    String checkoutUrl = request.getRequestURI();

                    if (query != null && !query.isBlank()) {
                        checkoutUrl += "?" + query;
                    }

                    String loginUrl = request.getContextPath()
                            + "/login?redirect="
                            + java.net.URLEncoder.encode(
                                checkoutUrl,
                                java.nio.charset.StandardCharsets.UTF_8
                            );

                    response.sendRedirect(loginUrl);
                    return;
                }

                // Payment API requests must not proceed
                // without an authenticated session.
                response.setStatus(
                    HttpServletResponse.SC_UNAUTHORIZED
                );
                response.setContentType("application/json");
                response.setCharacterEncoding("UTF-8");

                response.getWriter().write(
                    "{\"success\":false,"
                    + "\"message\":\"Please log in before making a payment.\"}"
                );
                return;
            }

            filterChain.doFilter(request, response);
        }
    }
}