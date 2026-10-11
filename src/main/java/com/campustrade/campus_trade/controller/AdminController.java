package com.campustrade.campus_trade.controller;

import com.campustrade.campus_trade.model.Item;
import com.campustrade.campus_trade.model.User;
import com.campustrade.campus_trade.repository.UserRepository;
import com.campustrade.campus_trade.service.ItemService;

import jakarta.servlet.http.HttpSession;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Collections;
import java.util.List;

@Controller
public class AdminController {

    private final UserRepository userRepository;
    private final ItemService itemService;

    public AdminController(UserRepository userRepository, ItemService itemService) {
        this.userRepository = userRepository;
        this.itemService = itemService;
    }

    @GetMapping("/admin")
    public String adminDashboard(HttpSession session, Model model,
            RedirectAttributes redirectAttributes) {
        User currentUser = (User) session.getAttribute("currentUser");

        if (currentUser == null) {
            return "redirect:/login?redirect=/admin";
        }

        if (!isAdmin(currentUser)) {
            redirectAttributes.addFlashAttribute("error",
                    "You do not have permission to access the admin dashboard.");
            return "redirect:/";
        }

        List<User> users = userRepository.findAll();
        List<Item> items = itemService.searchItems("", "");

        if (users == null)
            users = Collections.emptyList();
        if (items == null)
            items = Collections.emptyList();

        long availableItems = items.stream()
                .filter(i -> "AVAILABLE".equalsIgnoreCase(i.getStatus()))
                .count();
        long soldItems = items.stream()
                .filter(i -> "SOLD".equalsIgnoreCase(i.getStatus()))
                .count();
        long adminCount = users.stream()
                .filter(u -> isAdmin(u))
                .count();

        model.addAttribute("currentUser", currentUser);
        model.addAttribute("users", users);
        model.addAttribute("items", items);
        model.addAttribute("totalUsers", users.size());
        model.addAttribute("totalItems", items.size());
        model.addAttribute("availableItems", availableItems);
        model.addAttribute("soldItems", soldItems);
        model.addAttribute("adminCount", adminCount);
        model.addAttribute("categories", itemService.getCategories());

        return "admin";
    }

    @PostMapping("/admin/items/{id}/delete")
    public String deleteListing(@PathVariable Long id, HttpSession session,
            RedirectAttributes redirectAttributes) {
        User currentUser = (User) session.getAttribute("currentUser");

        if (currentUser == null) {
            return "redirect:/login?redirect=/admin";
        }

        if (!isAdmin(currentUser)) {
            redirectAttributes.addFlashAttribute("error",
                    "Administrator access is required for this action.");
            return "redirect:/";
        }

        Item item = itemService.getItemById(id);
        if (item == null) {
            redirectAttributes.addFlashAttribute("error", "Listing was not found.");
            return "redirect:/admin";
        }

        itemService.deleteItem(id);
        redirectAttributes.addFlashAttribute("success", "Listing removed successfully.");
        return "redirect:/admin#listings";
    }

    private boolean isAdmin(User user) {
        return user != null
                && user.getRole() != null
                && "ADMIN".equalsIgnoreCase(user.getRole().trim());
    }
}
