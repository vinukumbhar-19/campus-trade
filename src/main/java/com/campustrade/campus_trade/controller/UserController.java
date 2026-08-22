package com.campustrade.campus_trade.controller;

import com.campustrade.campus_trade.model.LoginHistory;
import com.campustrade.campus_trade.model.User;
import com.campustrade.campus_trade.repository.LoginHistoryRepository;
import com.campustrade.campus_trade.repository.UserRepository;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDateTime;

@Controller
public class UserController {

    private final UserRepository userRepository;
    private final LoginHistoryRepository loginHistoryRepository;
    private final PasswordEncoder passwordEncoder;

    public UserController(
            UserRepository userRepository,
            LoginHistoryRepository loginHistoryRepository,
            PasswordEncoder passwordEncoder) {

        this.userRepository = userRepository;
        this.loginHistoryRepository = loginHistoryRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // =========================================================
    // REGISTER PAGE
    // =========================================================

    @GetMapping("/register")
    public String registerPage() {
        return "register";
    }

    // =========================================================
    // REGISTER USER
    // =========================================================

    @PostMapping("/register")
    public String registerUser(
            @RequestParam String name,
            @RequestParam String email,
            @RequestParam String password,
            Model model) {

        if (userRepository.findByEmail(email).isPresent()) {

            model.addAttribute(
                    "error",
                    "Email already registered"
            );

            return "register";
        }

        User user = new User(
                name,
                email,
                passwordEncoder.encode(password)
        );

        userRepository.save(user);

        return "redirect:/login?registered=true";
    }

    // =========================================================
    // LOGIN PAGE
    // =========================================================

    @GetMapping("/login")
    public String loginPage(
            @RequestParam(required = false) String registered,
            Model model) {

        if ("true".equals(registered)) {

            model.addAttribute(
                    "success",
                    "Registration successful. Please login."
            );
        }

        return "login";
    }

    // =========================================================
    // LOGIN USER
    // =========================================================

    @PostMapping("/login")
    public String loginUser(
            @RequestParam String email,
            @RequestParam String password,
            HttpServletRequest request,
            Model model) {

        User user =
                userRepository.findByEmail(email).orElse(null);

        if (user == null ||
                !passwordEncoder.matches(
                        password,
                        user.getPassword())) {

            model.addAttribute(
                    "error",
                    "Invalid email or password"
            );

            return "login";
        }

        // Create session
        HttpSession session = request.getSession();

        session.setAttribute(
                "loggedInUser",
                user.getEmail()
        );

        session.setAttribute(
                "userName",
                user.getName()
        );

        // Get IP
        String ipAddress = request.getRemoteAddr();

        // Save login history
        LoginHistory loginHistory =
                new LoginHistory(
                        user.getEmail(),
                        LocalDateTime.now(),
                        ipAddress
                );

        loginHistoryRepository.save(loginHistory);

        return "redirect:/browse";
    }

    // =========================================================
    // LOGIN HISTORY
    // =========================================================

    @GetMapping("/login-history")
    public String loginHistory(Model model) {

        model.addAttribute(
                "loginHistory",
                loginHistoryRepository
                        .findAllByOrderByLoginTimeDesc()
        );

        return "login-history";
    }

    // =========================================================
    // LOGOUT
    // =========================================================

    @GetMapping("/logout")
    public String logout(HttpServletRequest request) {

        HttpSession session =
                request.getSession(false);

        if (session != null) {
            session.invalidate();
        }

        return "redirect:/login";
    }
}