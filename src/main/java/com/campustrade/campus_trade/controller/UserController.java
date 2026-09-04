package com.campustrade.campus_trade.controller;

import com.campustrade.campus_trade.dto.UserProfileUpdateDto;
import com.campustrade.campus_trade.dto.UserRegistrationDto;
import com.campustrade.campus_trade.model.User;
import com.campustrade.campus_trade.repository.UserRepository;
import com.campustrade.campus_trade.service.LoginHistoryService;
import com.campustrade.campus_trade.service.UserService;

import jakarta.servlet.http.HttpServletRequest;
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

    private final UserRepository userRepository;

    private final LoginHistoryService loginHistoryService;


    // =========================================================
    // CONSTRUCTOR
    // =========================================================

    public UserController(
            UserService userService,
            UserRepository userRepository,
            LoginHistoryService loginHistoryService) {

        this.userService = userService;

        this.userRepository = userRepository;

        this.loginHistoryService =
                loginHistoryService;
    }


    // =========================================================
    // REGISTER PAGE
    // =========================================================

    @GetMapping("/register")
    public String registerPage(
            HttpSession session,
            Model model) {

        User currentUser =
                getCurrentUser(session);

        if (currentUser != null) {
            return "redirect:/";
        }

        if (!model.containsAttribute("userDto")) {

            model.addAttribute(
                    "userDto",
                    new UserRegistrationDto()
            );
        }

        return "register";
    }


    // =========================================================
    // REGISTER USER
    // =========================================================

    @PostMapping("/register")
    public String registerUser(
            @Valid
            @ModelAttribute("userDto")
            UserRegistrationDto dto,

            BindingResult result,

            HttpSession session,

            RedirectAttributes redirectAttrs) {

        if (result.hasErrors()) {

            return "register";
        }

        try {

            User user =
                    userService.register(dto);


            // -------------------------------------------------
            // DEFAULT USER ROLE
            // -------------------------------------------------

            if (user.getRole() == null ||
                    user.getRole().trim().isEmpty()) {

                user.setRole("USER");

                user =
                        userRepository.save(user);
            }


            // -------------------------------------------------
            // SAVE USER IN SESSION
            // -------------------------------------------------

            session.setAttribute(
                    "currentUser",
                    user
            );

            session.setAttribute(
                    "loggedInUser",
                    user.getEmail()
            );


            logger.info(
                    "User registered successfully: {} | ROLE: {}",
                    user.getEmail(),
                    user.getRole()
            );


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


    // =========================================================
    // LOGIN PAGE
    // =========================================================

    @GetMapping("/login")
    public String loginPage(
            @RequestParam(
                    value = "error",
                    required = false
            )
            String error,

            @RequestParam(
                    value = "logout",
                    required = false
            )
            String logout,

            HttpSession session,

            Model model) {

        User currentUser =
                getCurrentUser(session);

        if (currentUser != null) {

            return "redirect:/";
        }


        if (error != null) {

            model.addAttribute(
                    "error",
                    "Invalid email or password."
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
            @RequestParam("email")
            String email,

            @RequestParam("password")
            String password,

            HttpSession session,

            HttpServletRequest request,

            RedirectAttributes redirectAttrs) {

        try {

            // -------------------------------------------------
            // VALIDATE EMAIL
            // -------------------------------------------------

            if (email == null ||
                    email.trim().isEmpty()) {

                redirectAttrs.addFlashAttribute(
                        "error",
                        "Email is required."
                );

                return "redirect:/login";
            }


            // -------------------------------------------------
            // VALIDATE PASSWORD
            // -------------------------------------------------

            if (password == null ||
                    password.isEmpty()) {

                redirectAttrs.addFlashAttribute(
                        "error",
                        "Password is required."
                );

                return "redirect:/login";
            }


            // -------------------------------------------------
            // CLEAN EMAIL
            // -------------------------------------------------

            String cleanEmail =
                    email.trim().toLowerCase();


            // -------------------------------------------------
            // AUTHENTICATE USER
            // -------------------------------------------------

            User authenticatedUser =
                    userService.authenticate(
                            cleanEmail,
                            password
                    );


            // -------------------------------------------------
            // LOGIN FAILED
            // -------------------------------------------------

            if (authenticatedUser == null) {

                logger.warn(
                        "Login failed for email: {}",
                        cleanEmail
                );

                redirectAttrs.addFlashAttribute(
                        "error",
                        "Invalid email or password."
                );

                return "redirect:/login";
            }


            // -------------------------------------------------
            // LOAD FRESH USER FROM DATABASE
            // -------------------------------------------------

            User user =
                    userRepository
                            .findByEmail(cleanEmail)
                            .orElse(null);


            // -------------------------------------------------
            // USER NOT FOUND
            // -------------------------------------------------

            if (user == null) {

                logger.error(
                        "Authenticated user could not be loaded: {}",
                        cleanEmail
                );

                redirectAttrs.addFlashAttribute(
                        "error",
                        "User account could not be loaded."
                );

                return "redirect:/login";
            }


            // -------------------------------------------------
            // DEFAULT ROLE
            // -------------------------------------------------

            if (user.getRole() == null ||
                    user.getRole().trim().isEmpty()) {

                user.setRole("USER");

                user =
                        userRepository.save(user);
            }


            // -------------------------------------------------
            // LOGIN DEBUG
            // -------------------------------------------------

            logger.info(
                    "LOGIN USER: {} | ROLE: {}",
                    user.getEmail(),
                    user.getRole()
            );


            // -------------------------------------------------
            // CLEAR OLD SESSION DATA
            // -------------------------------------------------

            session.removeAttribute(
                    "currentUser"
            );

            session.removeAttribute(
                    "loggedInUser"
            );


            // -------------------------------------------------
            // SAVE USER IN SESSION
            // -------------------------------------------------

            session.setAttribute(
                    "currentUser",
                    user
            );

            session.setAttribute(
                    "loggedInUser",
                    user.getEmail()
            );


            // -------------------------------------------------
            // GET IP ADDRESS
            // -------------------------------------------------

            String ipAddress =
                    request.getRemoteAddr();


            // -------------------------------------------------
            // SAVE LOGIN HISTORY
            // -------------------------------------------------

            try {

                var savedHistory =
                        loginHistoryService.saveLogin(
                                user.getEmail(),
                                ipAddress
                        );


                logger.info(
                        "LOGIN HISTORY SAVED | ID={} | EMAIL={} | TIME={} | IP={}",
                        savedHistory.getId(),
                        savedHistory.getEmail(),
                        savedHistory.getLoginTime(),
                        savedHistory.getIpAddress()
                );


            } catch (Exception historyException) {

                /*
                 * Login itself should not fail just because
                 * login-history saving has a problem.
                 */

                logger.error(
                        "LOGIN HISTORY SAVE FAILED FOR USER: {}",
                        user.getEmail(),
                        historyException
                );
            }


            // -------------------------------------------------
            // LOGIN SUCCESS
            // -------------------------------------------------

            logger.info(
                    "User logged in successfully: {} | ROLE: {} | IP: {}",
                    user.getEmail(),
                    user.getRole(),
                    ipAddress
            );


            return "redirect:/";


        } catch (IllegalArgumentException e) {

            logger.warn(
                    "Login validation failed: {}",
                    e.getMessage()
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


    // =========================================================
    // LOGOUT
    // =========================================================

    @GetMapping("/logout")
    public String logout(
            HttpSession session) {

        try {

            logger.info(
                    "Logging out user: {}",
                    session.getAttribute(
                            "loggedInUser"
                    )
            );


            session.removeAttribute(
                    "currentUser"
            );

            session.removeAttribute(
                    "loggedInUser"
            );

            session.removeAttribute(
                    "resetEmail"
            );


            session.invalidate();


        } catch (IllegalStateException e) {

            logger.debug(
                    "Session was already invalidated."
            );
        }


        return "redirect:/login?logout";
    }


    // =========================================================
    // FORGOT PASSWORD PAGE
    // =========================================================

    @GetMapping("/forgot-password")
    public String forgotPasswordPage(
            HttpSession session) {

        if (getCurrentUser(session) != null) {

            return "redirect:/";
        }

        return "forgot-password";
    }


    // =========================================================
    // FORGOT PASSWORD
    // =========================================================

    @PostMapping("/forgot-password")
    public String forgotPassword(
            @RequestParam("email")
            String email,

            HttpSession session,

            RedirectAttributes redirectAttrs) {

        if (email == null ||
                email.trim().isEmpty()) {

            redirectAttrs.addFlashAttribute(
                    "error",
                    "Please enter your email address."
            );

            return "redirect:/forgot-password";
        }


        String cleanEmail =
                email.trim().toLowerCase();


        User user =
                userRepository
                        .findByEmail(cleanEmail)
                        .orElse(null);


        if (user == null) {

            redirectAttrs.addFlashAttribute(
                    "error",
                    "No account found with this email."
            );

            return "redirect:/forgot-password";
        }


        session.setAttribute(
                "resetEmail",
                cleanEmail
        );


        return "redirect:/reset-password";
    }


    // =========================================================
    // RESET PASSWORD PAGE
    // =========================================================

    @GetMapping("/reset-password")
    public String resetPasswordPage(
            HttpSession session,

            Model model,

            RedirectAttributes redirectAttrs) {

        String email =
                (String) session.getAttribute(
                        "resetEmail"
                );


        if (email == null ||
                email.trim().isEmpty()) {

            redirectAttrs.addFlashAttribute(
                    "error",
                    "Please verify your email first."
            );

            return "redirect:/forgot-password";
        }


        User user =
                userRepository
                        .findByEmail(
                                email.trim().toLowerCase()
                        )
                        .orElse(null);


        if (user == null) {

            session.removeAttribute(
                    "resetEmail"
            );

            redirectAttrs.addFlashAttribute(
                    "error",
                    "Account not found."
            );

            return "redirect:/forgot-password";
        }


        model.addAttribute(
                "email",
                user.getEmail()
        );


        return "reset-password";
    }


    // =========================================================
    // RESET PASSWORD
    // =========================================================

    @PostMapping("/reset-password")
    public String resetPassword(
            @RequestParam("password")
            String password,

            @RequestParam("confirmPassword")
            String confirmPassword,

            HttpSession session,

            RedirectAttributes redirectAttrs) {

        String email =
                (String) session.getAttribute(
                        "resetEmail"
                );


        if (email == null ||
                email.trim().isEmpty()) {

            redirectAttrs.addFlashAttribute(
                    "error",
                    "Password reset session expired. Please try again."
            );

            return "redirect:/forgot-password";
        }


        if (password == null ||
                password.length() < 6) {

            redirectAttrs.addFlashAttribute(
                    "error",
                    "Password must contain at least 6 characters."
            );

            return "redirect:/reset-password";
        }


        if (confirmPassword == null ||
                !password.equals(confirmPassword)) {

            redirectAttrs.addFlashAttribute(
                    "error",
                    "Passwords do not match."
            );

            return "redirect:/reset-password";
        }


        try {

            userService.resetPassword(
                    email,
                    password
            );


            session.removeAttribute(
                    "resetEmail"
            );


            redirectAttrs.addFlashAttribute(
                    "success",
                    "Password reset successfully. Please login."
            );


            return "redirect:/login";


        } catch (IllegalArgumentException e) {

            redirectAttrs.addFlashAttribute(
                    "error",
                    e.getMessage()
            );

            return "redirect:/reset-password";


        } catch (Exception e) {

            logger.error(
                    "Password reset failed",
                    e
            );

            redirectAttrs.addFlashAttribute(
                    "error",
                    "Unable to reset password. Please try again."
            );

            return "redirect:/reset-password";
        }
    }


    // =========================================================
    // PROFILE
    // =========================================================

    @GetMapping("/profile")
    public String profilePage(
            HttpSession session,

            Model model) {

        User user =
                getCurrentUser(session);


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
    // EDIT PROFILE PAGE
    // =========================================================

    @GetMapping("/profile/edit")
    public String editProfilePage(
            HttpSession session,

            Model model) {

        User user =
                getCurrentUser(session);


        if (user == null) {

            return "redirect:/login";
        }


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


    // =========================================================
    // UPDATE PROFILE
    // =========================================================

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


        if (currentUser == null) {

            return "redirect:/login";
        }


        if (result.hasErrors()) {

            return "edit-profile";
        }


        try {

            User updated =
                    userService.updateProfile(
                            currentUser.getId(),
                            dto
                    );


            User freshUser =
                    userRepository
                            .findById(updated.getId())
                            .orElse(updated);


            session.setAttribute(
                    "currentUser",
                    freshUser
            );


            session.setAttribute(
                    "loggedInUser",
                    freshUser.getEmail()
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
                    "Unexpected profile update error",
                    e
            );


            redirectAttrs.addFlashAttribute(
                    "error",
                    "Unable to update profile. Please try again."
            );
        }


        return "redirect:/profile";
    }


    // =========================================================
    // CURRENT USER
    // =========================================================

    private User getCurrentUser(
            HttpSession session) {

        if (session == null) {

            return null;
        }


        Object user =
                session.getAttribute(
                        "currentUser"
                );


        if (user instanceof User) {

            return (User) user;
        }


        return null;
    }
}