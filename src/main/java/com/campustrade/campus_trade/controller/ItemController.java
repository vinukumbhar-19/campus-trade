package com.campustrade.campus_trade.controller;

import com.campustrade.campus_trade.model.Item;
import com.campustrade.campus_trade.model.User;
import com.campustrade.campus_trade.service.ItemService;

import jakarta.servlet.http.HttpSession;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
public class ItemController {

    private final ItemService itemService;

    public ItemController(ItemService itemService) {
        this.itemService = itemService;
    }

    /* ---------- Browse / List ---------- */

    @GetMapping("/browse")
    public String browseItems(
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String search,
            Model model) {

        List<Item> items;

        if (search != null && !search.isBlank()) {
            items = itemService.searchByKeyword(search);
            model.addAttribute("searchQuery", search);

        } else if (category != null && !category.isBlank()) {
            items = itemService.searchByCategory(category);
            model.addAttribute("selectedCategory", category);

        } else {
            items = itemService.getAllItems();
        }

        model.addAttribute("items", items);

        model.addAttribute(
                "categories",
                new String[]{
                        "Textbooks",
                        "Electronics",
                        "Furniture",
                        "Clothing",
                        "Sports",
                        "Others"
                }
        );

        return "browse";
    }

    /* ---------- Item Detail ---------- */

    @GetMapping("/item/{id}")
    public String itemDetail(
            @PathVariable Long id,
            Model model) {

        Item item = itemService.getItemById(id);

        model.addAttribute("item", item);

        return "item-detail";
    }

    /* ---------- Sell / Add Item ---------- */

    @GetMapping("/sell")
    public String sellPage(
            HttpSession session,
            Model model) {

        User user = getCurrentUser(session);

        if (user == null) {
            return "redirect:/login";
        }

        model.addAttribute("item", new Item());

        model.addAttribute(
                "categories",
                new String[]{
                        "Textbooks",
                        "Electronics",
                        "Furniture",
                        "Clothing",
                        "Sports",
                        "Others"
                }
        );

        model.addAttribute(
                "conditions",
                new String[]{
                        "New",
                        "Like New",
                        "Good",
                        "Fair"
                }
        );

        return "sell";
    }

    @PostMapping("/sell")
    public String createItem(
            @ModelAttribute Item item,
            HttpSession session,
            RedirectAttributes redirectAttrs) {

        User user = getCurrentUser(session);

        if (user == null) {
            return "redirect:/login";
        }

        item.setSeller(user);

        itemService.createItem(item);

        redirectAttrs.addFlashAttribute(
                "success",
                "Item listed successfully!"
        );

        return "redirect:/browse";
    }

    /* ---------- My Listings ---------- */

    @GetMapping("/my-listings")
    public String myListings(
            HttpSession session,
            Model model) {

        User user = getCurrentUser(session);

        if (user == null) {
            return "redirect:/login";
        }

        List<Item> items = itemService.getItemsBySeller(user);

        model.addAttribute("items", items);

        return "my-listings";
    }

    /* ---------- Edit Item ---------- */

    @GetMapping("/item/{id}/edit")
    public String editItemPage(
            @PathVariable Long id,
            HttpSession session,
            Model model,
            RedirectAttributes redirectAttrs) {

        User user = getCurrentUser(session);

        if (user == null) {
            return "redirect:/login";
        }

        try {

            Item item = itemService.getItemById(id);

            // Security check
            if (!item.getSeller().getId().equals(user.getId())) {

                redirectAttrs.addFlashAttribute(
                        "error",
                        "You can only edit your own items."
                );

                return "redirect:/my-listings";
            }

            model.addAttribute("item", item);

            model.addAttribute(
                    "categories",
                    new String[]{
                            "Textbooks",
                            "Electronics",
                            "Furniture",
                            "Clothing",
                            "Sports",
                            "Others"
                    }
            );

            model.addAttribute(
                    "conditions",
                    new String[]{
                            "New",
                            "Like New",
                            "Good",
                            "Fair"
                    }
            );

            return "edit-item";

        } catch (Exception e) {

            redirectAttrs.addFlashAttribute(
                    "error",
                    e.getMessage()
            );

            return "redirect:/my-listings";
        }
    }

    /* ---------- Update Item ---------- */

    @PostMapping("/item/{id}/edit")
    public String updateItem(
            @PathVariable Long id,
            @ModelAttribute Item updatedItem,
            HttpSession session,
            RedirectAttributes redirectAttrs) {

        User user = getCurrentUser(session);

        if (user == null) {
            return "redirect:/login";
        }

        try {

            itemService.updateItem(
                    id,
                    updatedItem,
                    user
            );

            redirectAttrs.addFlashAttribute(
                    "success",
                    "Item updated successfully!"
            );

        } catch (Exception e) {

            redirectAttrs.addFlashAttribute(
                    "error",
                    e.getMessage()
            );
        }

        return "redirect:/my-listings";
    }

    /* ---------- Delete Item ---------- */

    @PostMapping("/item/{id}/delete")
    public String deleteItem(
            @PathVariable Long id,
            HttpSession session,
            RedirectAttributes redirectAttrs) {

        User user = getCurrentUser(session);

        if (user == null) {
            return "redirect:/login";
        }

        try {

            itemService.deleteItem(id, user);

            redirectAttrs.addFlashAttribute(
                    "success",
                    "Item deleted successfully."
            );

        } catch (Exception e) {

            redirectAttrs.addFlashAttribute(
                    "error",
                    e.getMessage()
            );
        }

        return "redirect:/my-listings";
    }

    /* ---------- Helper ---------- */

    private User getCurrentUser(HttpSession session) {

        return (User) session.getAttribute("currentUser");
    }
}