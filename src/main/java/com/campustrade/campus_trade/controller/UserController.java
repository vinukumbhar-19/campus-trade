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

    private static final Logger logger =
            LoggerFactory.getLogger(UserController.class);

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }


    /* =========================================================
       REGISTRATION
    ========================================================== */

    @GetMapping("/register")
    public String registerPage(Model model) {

        /*
         * Prevent creating a new DTO every time
         * Thymeleaf needs it.
         */
        if (!model.containsAttribute("userDto")) {
            model.addAttribute(
                    "userDto",
                    new UserRegistrationDto()
            );
        }

        return "register";
    }


    @PostMapping("/register")
    public String registerUser(
            @Valid
            @ModelAttribute("userDto")
            UserRegistrationDto dto,

            BindingResult result,

            HttpSession session,

            RedirectAttributes redirectAttrs) {

        /*
         * Validation errors.
         */
        if (result.hasErrors()) {
            return "register";
        }

        try {

            /*
             * Register user.
             */
            User user =
                    userService.register(dto);

            /*
             * Store logged-in user in session.
             */
            session.setAttribute(
                    "currentUser",
                    user
            );

            /*
             * Redirect to home.
             */
            return "redirect:/";

        } catch (IllegalArgumentException e) {

            logger.warn(
                    "Registration failed: {}",
                    e.getMessage()
            );

            redirectAttrs.addFlashAttribute(
                    "error",
                    e.getMessage()
            );

            return "redirect:/register";

        } catch (Exception e) {

            logger.error(
                    "Unexpected registration error",
                    e
            );

            redirectAttrs.addFlashAttribute(
                    "error",
                    "Registration failed. Please try again."
            );

            return "redirect:/register";
        }
    }


    /* =========================================================
       LOGIN PAGE
    ========================================================== */

    @GetMapping("/login")
    public String loginPage(
            @RequestParam(
                    required = false
            )
            String error,

            @RequestParam(
                    required = false
            )
            String logout,

            Model model) {

        /*
         * Login error.
         */
        if (error != null) {

            model.addAttribute(
                    "error",
                    "Invalid email or password."
            );
        }


        /*
         * Logout message.
         */
        if (logout != null) {

            model.addAttribute(
                    "success",
                    "You have been logged out successfully."
            );
        }

        return "login";
    }


    /* =========================================================
       LOGIN
    ========================================================== */

    @PostMapping("/login")
    public String loginUser(
            @RequestParam String email,

            @RequestParam String password,

            HttpSession session,

            RedirectAttributes redirectAttrs) {

        try {

            /*
             * Authenticate user.
             */
            User user =
                    userService.authenticate(
                            email,
                            password
                    );

            /*
             * Store user in session.
             */
            session.setAttribute(
                    "currentUser",
                    user
            );

            /*
             * Go to home page.
             */
            return "redirect:/";

        } catch (IllegalArgumentException e) {

            logger.warn(
                    "Login failed for email: {}",
                    email
            );

            redirectAttrs.addFlashAttribute(
                    "error",
                    "Invalid email or password."
            );

            return "redirect:/login";

        } catch (Exception e) {

            logger.error(
                    "Unexpected login error",
                    e
            );

            redirectAttrs.addFlashAttribute(
                    "error",
                    "Unable to login. Please try again."
            );

            return "redirect:/login";
        }
    }


    /* =========================================================
       LOGOUT
    ========================================================== */

    @GetMapping("/logout")
    public String logout(
            HttpSession session) {

        /*
         * Completely remove the current session.
         */
        session.invalidate();

        return "redirect:/login?logout";
    }


    /* =========================================================
       PROFILE
    ========================================================== */

    @GetMapping("/profile")
    public String profilePage(
            HttpSession session,
            Model model) {

        User user =
                getCurrentUser(session);

        /*
         * User must be logged in.
         */
        if (user == null) {
            return "redirect:/login";
        }

        model.addAttribute(
                "user",
                user
        );

        return "profile";
    }


    /* =========================================================
       EDIT PROFILE PAGE
    ========================================================== */

    @GetMapping("/profile/edit")
    public String editProfilePage(
            HttpSession session,
            Model model) {

        User user =
                getCurrentUser(session);

        if (user == null) {
            return "redirect:/login";
        }

        /*
         * Create DTO from existing user.
         */
        UserProfileUpdateDto dto =
                new UserProfileUpdateDto();

        dto.setName(
                user.getName()
        );

        dto.setEmail(
                user.getEmail()
        );

        model.addAttribute(
                "updateDto",
                dto
        );

        return "edit-profile";
    }


    /* =========================================================
       UPDATE PROFILE
    ========================================================== */

    @PostMapping("/profile/update")
    public String updateProfile(
            @Valid
            @ModelAttribute("updateDto")
            UserProfileUpdateDto dto,

            BindingResult result,

            HttpSession session,

            RedirectAttributes redirectAttrs) {

        User currentUser =
                getCurrentUser(session);

        /*
         * Login required.
         */
        if (currentUser == null) {
            return "redirect:/login";
        }


        /*
         * Validation errors.
         */
        if (result.hasErrors()) {

            return "edit-profile";
        }


        try {

            /*
             * Update user information.
             */
            User updated =
                    userService.updateProfile(
                            currentUser.getId(),
                            dto
                    );


            /*
             * Update session with
             * latest user information.
             */
            session.setAttribute(
                    "currentUser",
                    updated
            );


            redirectAttrs.addFlashAttribute(
                    "success",
                    "Profile updated successfully!"
            );


        } catch (IllegalArgumentException e) {

            logger.warn(
                    "Profile update failed for user {}: {}",
                    currentUser.getId(),
                    e.getMessage()
            );

            redirectAttrs.addFlashAttribute(
                    "error",
                    e.getMessage()
            );


        } catch (Exception e) {

            logger.error(
                    "Unexpected profile update error for user {}",
                    currentUser.getId(),
                    e
            );

            redirectAttrs.addFlashAttribute(
                    "error",
                    "Unable to update profile. Please try again."
            );
        }


        return "redirect:/profile";
    }


    /* =========================================================
       HELPER
    ========================================================== */

    private User getCurrentUser(
            HttpSession session) {

        return (User) session.getAttribute(
                "currentUser"
        );
    }
}