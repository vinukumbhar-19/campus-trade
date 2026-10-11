package com.campustrade.campus_trade.controller;

import com.campustrade.campus_trade.model.LoginHistory;
import com.campustrade.campus_trade.model.User;
import com.campustrade.campus_trade.repository.UserRepository;
import com.campustrade.campus_trade.service.LoginHistoryService;

import jakarta.servlet.http.HttpSession;

import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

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
    // ADMIN: VIEW REGISTERED USERS AND LOGIN HISTORY SUMMARY
    // =========================================================

    @GetMapping("/login-history")
    public String loginHistory(
            HttpSession session,
            Model model) {

        User admin = getAdminUser(session);

        if (admin == null) {
            return getRedirect(session);
        }

        // Load all registered users for the account-selection table.
        List<User> users = userRepository.findAll();

        // Load all login records for the total and existing page data.
        List<LoginHistory> loginHistory =
                loginHistoryService.getAllLoginHistory();

        model.addAttribute("currentUser", admin);
        model.addAttribute("users", users);
        model.addAttribute("loginHistory", loginHistory);

        model.addAttribute(
                "totalRegisteredStudents",
                users.size()
        );

        model.addAttribute(
                "totalLoginRecords",
                loginHistoryService.countAllLoginHistory()
        );

        return "login-history";
    }

    // =========================================================
    // ADMIN: VIEW SELECTED USER'S LOGIN HISTORY
    // =========================================================

    @GetMapping("/login-history/user/{id}")
    public String selectedUserHistory(
            @PathVariable Long id,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            HttpSession session,
            Model model) {

        User admin = getAdminUser(session);

        if (admin == null) {
            return getRedirect(session);
        }

        User selectedUser =
                userRepository.findById(id).orElse(null);

        if (selectedUser == null) {
            return "redirect:/login-history";
        }

        int safePage = Math.max(page, 0);
        int safeSize = Math.min(Math.max(size, 1), 100);

        Page<LoginHistory> historyPage =
                loginHistoryService.getLoginHistoryByEmail(
                        selectedUser.getEmail(),
                        safePage,
                        safeSize
                );

        // If the requested page is beyond the last page,
        // return the first page instead.
        if (historyPage.getTotalPages() > 0
                && safePage >= historyPage.getTotalPages()) {

            safePage = 0;

            historyPage =
                    loginHistoryService.getLoginHistoryByEmail(
                            selectedUser.getEmail(),
                            safePage,
                            safeSize
                    );
        }

        model.addAttribute("currentUser", admin);
        model.addAttribute("selectedUser", selectedUser);
        model.addAttribute(
                "loginHistory",
                historyPage.getContent()
        );
        model.addAttribute("historyPage", historyPage);
        model.addAttribute("currentPage", safePage);
        model.addAttribute("pageSize", safeSize);

        model.addAttribute(
                "totalLoginRecords",
                historyPage.getTotalElements()
        );

        return "user-login-history";
    }

    // =========================================================
    // ADMIN AUTHORIZATION
    // =========================================================

    private User getAdminUser(HttpSession session) {

        if (session == null) {
            return null;
        }

        Object sessionEmail =
                session.getAttribute("loggedInUser");

        if (sessionEmail == null) {
            return null;
        }

        String email = sessionEmail.toString()
                .trim()
                .toLowerCase();

        if (email.isEmpty()) {
            return null;
        }

        User user =
                userRepository.findByEmail(email).orElse(null);

        if (user == null || !isAdmin(user.getRole())) {
            return null;
        }

        return user;
    }

    private boolean isAdmin(String role) {

        if (role == null) {
            return false;
        }

        String normalizedRole = role
                .trim()
                .toUpperCase()
                .replace(" ", "");

        return normalizedRole.equals("ADMIN")
                || normalizedRole.equals("ROLE_ADMIN");
    }

    private String getRedirect(HttpSession session) {

        if (session == null
                || session.getAttribute("loggedInUser") == null) {

            return "redirect:/login";
        }

        return "redirect:/";
    }
}
