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

        name = name.trim();
        email = email.trim().toLowerCase();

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
            @RequestParam(required = false) String logout,
            Model model) {

        if ("true".equals(registered)) {

            model.addAttribute(
                    "success",
                    "Registration successful. Please login."
            );
        }

        if (logout != null) {

            model.addAttribute(
                    "success",
                    "You have been logged out successfully."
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

        email = email.trim().toLowerCase();

        User user =
                userRepository
                        .findByEmail(email)
                        .orElse(null);

        // Invalid credentials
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

        // =====================================================
        // CREATE SESSION
        // =====================================================

        HttpSession session =
                request.getSession(true);

        /*
         * MAIN LOGIN SESSION
         *
         * All controllers should use currentUser.
         */
        session.setAttribute(
                "currentUser",
                user
        );

        /*
         * Compatibility attributes.
         * These can be used by existing HTML pages.
         */
        session.setAttribute(
                "loggedInUser",
                user.getEmail()
        );

        session.setAttribute(
                "userName",
                user.getName()
        );

        // =====================================================
        // LOGIN HISTORY
        // =====================================================

        String ipAddress =
                request.getRemoteAddr();

        LoginHistory loginHistory =
                new LoginHistory(
                        user.getEmail(),
                        LocalDateTime.now(),
                        ipAddress
                );

        loginHistoryRepository.save(loginHistory);

        // =====================================================
        // GO TO HOME
        // =====================================================

        return "redirect:/";
    }

    // =========================================================
    // PROFILE
    // =========================================================

    @GetMapping("/profile")
    public String profile(
            HttpServletRequest request,
            Model model) {

        HttpSession session =
                request.getSession(false);

        if (session == null) {
            return "redirect:/login";
        }

        User user =
                (User) session.getAttribute("currentUser");

        if (user == null) {
            return "redirect:/login";
        }

        model.addAttribute(
                "user",
                user
        );

        return "profile";
    }

    // =========================================================
    // EDIT PROFILE
    // =========================================================

    @GetMapping("/profile/edit")
    public String editProfile(
            HttpServletRequest request,
            Model model) {

        HttpSession session =
                request.getSession(false);

        if (session == null) {
            return "redirect:/login";
        }

        User user =
                (User) session.getAttribute("currentUser");

        if (user == null) {
            return "redirect:/login";
        }

        model.addAttribute(
                "user",
                user
        );

        return "edit-profile";
    }

    // =========================================================
    // UPDATE PROFILE
    // =========================================================

    @PostMapping("/profile/update")
    public String updateProfile(
            @RequestParam String name,
            @RequestParam String email,
            HttpServletRequest request,
            Model model) {

        HttpSession session =
                request.getSession(false);

        if (session == null) {
            return "redirect:/login";
        }

        User currentUser =
                (User) session.getAttribute("currentUser");

        if (currentUser == null) {
            return "redirect:/login";
        }

        name = name.trim();
        email = email.trim().toLowerCase();

        // =====================================================
        // CHECK EMAIL
        // =====================================================

        User existingUser =
                userRepository
                        .findByEmail(email)
                        .orElse(null);

        if (existingUser != null &&
                !existingUser.getId()
                        .equals(currentUser.getId())) {

            model.addAttribute(
                    "error",
                    "Email is already registered by another user."
            );

            model.addAttribute(
                    "user",
                    currentUser
            );

            return "edit-profile";
        }

        // =====================================================
        // UPDATE USER
        // =====================================================

        currentUser.setName(name);
        currentUser.setEmail(email);

        userRepository.save(currentUser);

        // =====================================================
        // UPDATE SESSION
        // =====================================================

        session.setAttribute(
                "currentUser",
                currentUser
        );

        session.setAttribute(
                "loggedInUser",
                currentUser.getEmail()
        );

        session.setAttribute(
                "userName",
                currentUser.getName()
        );

        return "redirect:/profile?success=Profile updated successfully";
    }

    // =========================================================
    // LOGIN HISTORY
    // =========================================================

    @GetMapping("/login-history")
    public String loginHistory(
            HttpServletRequest request,
            Model model) {

        HttpSession session =
                request.getSession(false);

        if (session == null) {
            return "redirect:/login";
        }

        User user =
                (User) session.getAttribute("currentUser");

        if (user == null) {
            return "redirect:/login";
        }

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
    public String logout(
            HttpServletRequest request) {

        HttpSession session =
                request.getSession(false);

        if (session != null) {
            session.invalidate();
        }

        return "redirect:/login?logout=true";
    }
}