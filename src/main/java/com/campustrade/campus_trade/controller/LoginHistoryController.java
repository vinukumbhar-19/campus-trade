package com.campustrade.campus_trade.controller;

import com.campustrade.campus_trade.model.LoginHistory;
import com.campustrade.campus_trade.model.User;
import com.campustrade.campus_trade.repository.UserRepository;
import com.campustrade.campus_trade.service.LoginHistoryService;

import jakarta.servlet.http.HttpSession;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@Controller
public class LoginHistoryController {

    private final LoginHistoryService loginHistoryService;
    private final UserRepository userRepository;

    public LoginHistoryController(
            LoginHistoryService loginHistoryService,
            UserRepository userRepository) {

        this.loginHistoryService = loginHistoryService;
        this.userRepository = userRepository;
    }

    // =========================================================
    // LOGIN HISTORY PAGE
    // =========================================================

    @GetMapping("/login-history")
    public String loginHistory(
            HttpSession session,
            Model model) {

        // -----------------------------------------------------
        // CHECK SESSION
        // -----------------------------------------------------

        if (session == null) {
            return "redirect:/login";
        }

        Object loggedInUserObject =
                session.getAttribute("loggedInUser");

        if (loggedInUserObject == null) {
            return "redirect:/login";
        }

        // -----------------------------------------------------
        // GET LOGGED-IN USER EMAIL
        // -----------------------------------------------------

        String email =
                loggedInUserObject
                        .toString()
                        .trim()
                        .toLowerCase();

        if (email.isEmpty()) {
            return "redirect:/login";
        }

        // -----------------------------------------------------
        // LOAD USER FROM DATABASE
        // -----------------------------------------------------

        User currentUser =
                userRepository
                        .findByEmail(email)
                        .orElse(null);

        if (currentUser == null) {

            session.removeAttribute("currentUser");
            session.removeAttribute("loggedInUser");

            return "redirect:/login";
        }

        // -----------------------------------------------------
        // ADMIN ROLE CHECK
        // -----------------------------------------------------

        String role = currentUser.getRole();

        if (role == null || role.trim().isEmpty()) {

            return "redirect:/";
        }

        role = role.trim().toUpperCase();

        /*
         * Accept both:
         *
         * ADMIN
         * ROLE_ADMIN
         *
         * This prevents the admin page from incorrectly
         * redirecting to the homepage.
         */

        boolean isAdmin =
                role.equals("ADMIN") ||
                role.equals("ROLE_ADMIN");

        if (!isAdmin) {

            return "redirect:/";
        }

        // -----------------------------------------------------
        // GET ALL LOGIN HISTORY
        // -----------------------------------------------------

        List<LoginHistory> loginHistory =
                loginHistoryService
                        .getAllLoginHistory();

        // -----------------------------------------------------
        // REGISTERED USERS COUNT
        // -----------------------------------------------------

        long totalRegisteredStudents =
                userRepository.count();

        // -----------------------------------------------------
        // LOGIN RECORD COUNT
        // -----------------------------------------------------

        long totalLoginRecords =
                loginHistory.size();

        // -----------------------------------------------------
        // SEND DATA TO THYMELEAF
        // -----------------------------------------------------

        model.addAttribute(
                "currentUser",
                currentUser
        );

        model.addAttribute(
                "loginHistory",
                loginHistory
        );

        model.addAttribute(
                "totalRegisteredStudents",
                totalRegisteredStudents
        );

        model.addAttribute(
                "totalLoginRecords",
                totalLoginRecords
        );

        // -----------------------------------------------------
        // OPEN PAGE
        // -----------------------------------------------------

        return "login-history";
    }
}