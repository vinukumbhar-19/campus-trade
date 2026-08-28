package com.campustrade.campus_trade.controller;
import com.campustrade.campus_trade.model.User;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    // =========================================================
    // HOME PAGE
    // =========================================================

    @GetMapping("/")
    public String home(
            HttpServletRequest request,
            Model model) {

        /*
         * Do NOT create a new session here.
         *
         * false means:
         * "Give me the existing session if one exists."
         */
        HttpSession session =
                request.getSession(false);

        User user = null;

        if (session != null) {

            user =
                    (User) session.getAttribute(
                            "currentUser"
                    );
        }

        /*
         * Home page is PUBLIC.
         *
         * If user is logged in:
         * show user information.
         *
         * If user is NOT logged in:
         * still show the home page.
         */
        if (user != null) {

            model.addAttribute(
                    "user",
                    user
            );

            model.addAttribute(
                    "userName",
                    user.getName()
            );

            model.addAttribute(
                    "loggedIn",
                    true
            );

        } else {

            model.addAttribute(
                    "loggedIn",
                    false
            );
        }

        return "index";
    }
}