package com.campustrade.campus_trade.controller;

import com.campustrade.campus_trade.model.LoginHistory;
import com.campustrade.campus_trade.model.User;
import com.campustrade.campus_trade.repository.LoginHistoryRepository;
import com.campustrade.campus_trade.repository.UserRepository;

import jakarta.servlet.http.HttpSession;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@Controller
public class LoginHistoryController {

    private final LoginHistoryRepository loginHistoryRepository;
    private final UserRepository userRepository;

    public LoginHistoryController(
            LoginHistoryRepository loginHistoryRepository,
            UserRepository userRepository) {

        this.loginHistoryRepository = loginHistoryRepository;
        this.userRepository = userRepository;
    }

    @GetMapping("/login-history")
    public String loginHistory(HttpSession session, Model model) {

        // -------------------------------------------------
        // CHECK LOGIN SESSION
        // -------------------------------------------------

        Object loggedInUserObject = session.getAttribute("loggedInUser");

        if (loggedInUserObject == null) {
            return "redirect:/login";
        }

        // -------------------------------------------------
        // GET CURRENT USER FROM DATABASE
        // -------------------------------------------------

        String email = loggedInUserObject
                .toString()
                .trim()
                .toLowerCase();

        User currentUser = userRepository
                .findByEmail(email)
                .orElse(null);

        // User does not exist
        if (currentUser == null) {
            session.invalidate();
            return "redirect:/login";
        }

        // -------------------------------------------------
        // ADMIN CHECK
        // -------------------------------------------------

        if (currentUser.getRole() == null ||
                !currentUser.getRole().trim().equalsIgnoreCase("ADMIN")) {

            return "redirect:/";
        }

        // -------------------------------------------------
        // GET LOGIN HISTORY
        // -------------------------------------------------

        List<LoginHistory> loginHistory =
                loginHistoryRepository.findAllByOrderByLoginTimeDesc();

        // -------------------------------------------------
        // SEPARATE COUNTS
        // -------------------------------------------------

        // Number of registered students/users
        long totalRegisteredStudents = userRepository.count();

        // Number of actual login records
        long totalLoginRecords = loginHistory.size();

        // -------------------------------------------------
        // SEND DATA TO HTML
        // -------------------------------------------------

        model.addAttribute("currentUser", currentUser);

        model.addAttribute("loginHistory", loginHistory);

        model.addAttribute(
                "totalRegisteredStudents",
                totalRegisteredStudents
        );

        model.addAttribute(
                "totalLoginRecords",
                totalLoginRecords
        );

        return "login-history";
    }
}