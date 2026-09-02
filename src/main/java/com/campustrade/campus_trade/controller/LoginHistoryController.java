package com.campustrade.campus_trade.controller;

import com.campustrade.campus_trade.model.LoginHistory;
import com.campustrade.campus_trade.model.User;
import com.campustrade.campus_trade.repository.LoginHistoryRepository;
import com.campustrade.campus_trade.repository.UserRepository;

import jakarta.servlet.http.HttpSession;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;

import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@Controller
public class LoginHistoryController {

    private static final Logger logger =
            LoggerFactory.getLogger(LoginHistoryController.class);

    private final LoginHistoryRepository loginHistoryRepository;
    private final UserRepository userRepository;

    public LoginHistoryController(
            LoginHistoryRepository loginHistoryRepository,
            UserRepository userRepository) {

        this.loginHistoryRepository = loginHistoryRepository;
        this.userRepository = userRepository;
    }

    // =========================================================
    // LOGIN HISTORY
    // =========================================================

    @GetMapping("/login-history")
    public String loginHistory(
            HttpSession session,
            Model model) {

        // -----------------------------------------------------
        // GET EMAIL FROM SESSION
        // -----------------------------------------------------

        Object loggedInUserObject =
                session.getAttribute("loggedInUser");

        if (loggedInUserObject == null) {

            logger.warn(
                    "Login History blocked: No loggedInUser in session."
            );

            return "redirect:/login";
        }

        String email =
                loggedInUserObject
                        .toString()
                        .trim()
                        .toLowerCase();

        logger.info(
                "Login History requested by: {}",
                email
        );

        // -----------------------------------------------------
        // GET FRESH USER FROM DATABASE
        // -----------------------------------------------------

        User currentUser =
                userRepository
                        .findByEmail(email)
                        .orElse(null);

        if (currentUser == null) {

            logger.warn(
                    "Login History blocked: User not found: {}",
                    email
            );

            session.invalidate();

            return "redirect:/login";
        }

        // -----------------------------------------------------
        // DEBUG
        // -----------------------------------------------------

        logger.info(
                "Login History user: {} | Role: {}",
                currentUser.getEmail(),
                currentUser.getRole()
        );

        // -----------------------------------------------------
        // ADMIN CHECK
        // -----------------------------------------------------

        if (currentUser.getRole() == null) {

            logger.warn(
                    "Login History blocked: Role is NULL for {}",
                    currentUser.getEmail()
            );

            return "redirect:/";
        }

        if (!currentUser.getRole().trim().equalsIgnoreCase("ADMIN")) {

            logger.warn(
                    "Login History blocked: {} is not ADMIN. Role = {}",
                    currentUser.getEmail(),
                    currentUser.getRole()
            );

            return "redirect:/";
        }

        // -----------------------------------------------------
        // ADMIN VERIFIED
        // -----------------------------------------------------

        logger.info(
                "ADMIN ACCESS GRANTED: {}",
                currentUser.getEmail()
        );

        // -----------------------------------------------------
        // GET LOGIN HISTORY
        // -----------------------------------------------------

        List<LoginHistory> loginHistory =
                loginHistoryRepository
                        .findAllByOrderByLoginTimeDesc();

        // -----------------------------------------------------
        // SEND DATA TO HTML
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
                "totalLogins",
                loginHistory.size()
        );

        return "login-history";
    }
}