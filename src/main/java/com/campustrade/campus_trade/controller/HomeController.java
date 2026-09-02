package com.campustrade.campus_trade.controller;

import com.campustrade.campus_trade.repository.ItemRepository;
import com.campustrade.campus_trade.repository.UserRepository;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    private final ItemRepository itemRepository;
    private final UserRepository userRepository;

    public HomeController(
            ItemRepository itemRepository,
            UserRepository userRepository) {

        this.itemRepository = itemRepository;
        this.userRepository = userRepository;
    }

    // =========================================================
    // HOME PAGE
    // =========================================================

    @GetMapping("/")
    public String home(Model model) {

        // -----------------------------------------------------
        // REAL-TIME DATABASE COUNTS
        // -----------------------------------------------------

        long totalItems = itemRepository.count();

        long totalStudents = userRepository.count();


        // -----------------------------------------------------
        // SEND DATA TO INDEX.HTML
        // -----------------------------------------------------

        model.addAttribute(
                "totalItems",
                totalItems
        );

        model.addAttribute(
                "totalStudents",
                totalStudents
        );


        // -----------------------------------------------------
        // STATIC PROJECT INFORMATION
        // -----------------------------------------------------

        model.addAttribute(
                "waysToTrade",
                3
        );

        model.addAttribute(
                "studentFocused",
                "100%"
        );


        return "index";
    }
}