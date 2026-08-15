package com.campustrade.campus_trade.controller;

import com.campustrade.campus_trade.dto.UserProfileUpdateDto;
import com.campustrade.campus_trade.dto.UserRegistrationDto;
import com.campustrade.campus_trade.model.User;
import com.campustrade.campus_trade.service.UserService;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class UserController {

    private static final Logger logger = LoggerFactory.getLogger(UserController.class);
    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    /* ---------- Registration ---------- */

    @GetMapping("/register")
    public String registerPage(Model model) {
        model.addAttribute("userDto", new UserRegistrationDto());
        return "register";
    }

    @PostMapping("/register")
    public String registerUser(
            @Valid @ModelAttribute("userDto") UserRegistrationDto dto,
            BindingResult result,
            HttpSession session,
            RedirectAttributes redirectAttrs) {

        if (result.hasErrors()) {
            return "register";
        }

        try {
            User user = userService.register(dto);
            session.setAttribute("currentUser", user);
            return "redirect:/";

        } catch (IllegalArgumentException e) {
            redirectAttrs.addFlashAttribute("error", e.getMessage());
            return "redirect:/register";
        }
    }

    /* ---------- Login ---------- */

    @GetMapping("/login")
    public String loginPage(@RequestParam(required = false) String error,
                            @RequestParam(required = false) String logout,
                            Model model) {
        if (error != null) {
            model.addAttribute("error", "Invalid email or password.");
        }
        if (logout != null) {
            model.addAttribute("success", "You have been logged out.");
        }
        return "login";
    }

    @PostMapping("/login")
    public String loginUser(@RequestParam String email,
                            @RequestParam String password,
                            HttpSession session,
                            RedirectAttributes redirectAttrs) {

        try {
            User user = userService.authenticate(email, password);
            session.setAttribute("currentUser", user);
            return "redirect:/";

        } catch (IllegalArgumentException e) {
            redirectAttrs.addFlashAttribute("error", e.getMessage());
            return "redirect:/login";
        }
    }

    /* ---------- Logout ---------- */

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login?logout";
    }

    /* ---------- Profile ---------- */

    @GetMapping("/profile")
    public String profilePage(HttpSession session, Model model) {
        User user = getCurrentUser(session);
        if (user == null) return "redirect:/login";

        model.addAttribute("user", user);
        return "profile";
    }

    @GetMapping("/profile/edit")
    public String editProfilePage(HttpSession session, Model model) {
        User user = getCurrentUser(session);
        if (user == null) return "redirect:/login";

        UserProfileUpdateDto dto = new UserProfileUpdateDto();
        dto.setName(user.getName());
        dto.setEmail(user.getEmail());

        model.addAttribute("updateDto", dto);
        return "edit-profile";
    }

    @PostMapping("/profile/update")
    public String updateProfile(
            @Valid @ModelAttribute("updateDto") UserProfileUpdateDto dto,
            BindingResult result,
            HttpSession session,
            RedirectAttributes redirectAttrs) {

        User currentUser = getCurrentUser(session);
        if (currentUser == null) {
            return "redirect:/login";
        }

        if (result.hasErrors()) {
            return "edit-profile";
        }

        try {
            User updated = userService.updateProfile(currentUser.getId(), dto);
            session.setAttribute("currentUser", updated);
            redirectAttrs.addFlashAttribute("success", "Profile updated successfully!");

        } catch (Exception e) {
            logger.error("Profile update failed for user {}", currentUser.getId(), e);
            redirectAttrs.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/profile";
    }

    /* ---------- Helpers ---------- */

    private User getCurrentUser(HttpSession session) {
        return (User) session.getAttribute("currentUser");
    }
}