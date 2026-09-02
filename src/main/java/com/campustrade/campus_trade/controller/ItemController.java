package com.campustrade.campus_trade.controller;

import com.campustrade.campus_trade.model.Item;
import com.campustrade.campus_trade.model.User;
import com.campustrade.campus_trade.service.ItemService;

import jakarta.servlet.http.HttpSession;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
public class ItemController {

    private final ItemService itemService;

    public ItemController(ItemService itemService) {
        this.itemService = itemService;
    }


    // =========================================================
    // BROWSE ITEMS
    // GET /browse
    // =========================================================

    @GetMapping("/browse")
    public String browseItems(
            @RequestParam(
                    required = false,
                    defaultValue = ""
            )
            String search,

            @RequestParam(
                    required = false,
                    defaultValue = ""
            )
            String category,

            HttpSession session,
            Model model) {

        User currentUser =
                (User) session.getAttribute("currentUser");

        model.addAttribute(
                "currentUser",
                currentUser
        );

        String searchQuery =
                search == null
                        ? ""
                        : search.trim();

        String selectedCategory =
                category == null
                        ? ""
                        : category.trim();

        List<Item> items =
                itemService.searchItems(
                        searchQuery,
                        selectedCategory
                );

        model.addAttribute(
                "items",
                items
        );

        model.addAttribute(
                "categories",
                itemService.getCategories()
        );

        model.addAttribute(
                "searchQuery",
                searchQuery
        );

        model.addAttribute(
                "selectedCategory",
                selectedCategory
        );

        return "browse";
    }


    // =========================================================
    // MY LISTINGS
    // GET /my-listings
    // =========================================================

    @GetMapping("/my-listings")
    public String myListings(
            HttpSession session,
            Model model) {

        User currentUser =
                (User) session.getAttribute(
                        "currentUser"
                );

        if (currentUser == null) {
            return "redirect:/login";
        }

        List<Item> items =
                itemService.getItemsBySeller(
                        currentUser
                );

        model.addAttribute(
                "currentUser",
                currentUser
        );

        model.addAttribute(
                "items",
                items
        );

        return "my-listings";
    }


    // =========================================================
    // ITEM DETAIL
    // GET /item/{id}
    // =========================================================

    @GetMapping("/item/{id}")
    public String itemDetail(
            @PathVariable Long id,
            HttpSession session,
            Model model) {

        User currentUser =
                (User) session.getAttribute(
                        "currentUser"
                );

        Item item =
                itemService.getItemById(id);

        if (item == null) {
            return "redirect:/browse";
        }

        model.addAttribute(
                "currentUser",
                currentUser
        );

        model.addAttribute(
                "item",
                item
        );

        return "item-detail";
    }


    // =========================================================
    // EDIT ITEM PAGE
    // GET /item/edit/{id}
    // =========================================================

    @GetMapping("/item/edit/{id}")
    public String editItemPage(
            @PathVariable Long id,
            HttpSession session,
            Model model) {

        User currentUser =
                (User) session.getAttribute(
                        "currentUser"
                );

        if (currentUser == null) {
            return "redirect:/login";
        }

        Item item =
                itemService.getItemById(id);

        if (item == null) {
            return "redirect:/my-listings";
        }

        // -----------------------------------------------------
        // ONLY OWNER CAN EDIT
        // -----------------------------------------------------

        if (!isOwner(item, currentUser)) {
            return "redirect:/my-listings";
        }

        model.addAttribute(
                "item",
                item
        );

        model.addAttribute(
                "currentUser",
                currentUser
        );

        return "edit-item";
    }


    // =========================================================
    // UPDATE ITEM
    // POST /item/edit/{id}
    // =========================================================

    @PostMapping("/item/edit/{id}")
    public String updateItem(
            @PathVariable Long id,

            @RequestParam String title,

            @RequestParam(required = false)
            String description,

            @RequestParam Double price,

            @RequestParam String category,

            @RequestParam String itemCondition,

            @RequestParam(required = false)
            String imageUrl,

            HttpSession session) {

        User currentUser =
                (User) session.getAttribute(
                        "currentUser"
                );

        if (currentUser == null) {
            return "redirect:/login";
        }

        Item item =
                itemService.getItemById(id);

        if (item == null) {
            return "redirect:/my-listings";
        }

        // -----------------------------------------------------
        // ONLY OWNER CAN UPDATE
        // -----------------------------------------------------

        if (!isOwner(item, currentUser)) {
            return "redirect:/my-listings";
        }

        // -----------------------------------------------------
        // UPDATE FIELDS
        // -----------------------------------------------------

        item.setTitle(title.trim());

        item.setDescription(
                description == null
                        ? ""
                        : description.trim()
        );

        item.setPrice(price);

        item.setCategory(
                category.trim()
        );

        item.setItemCondition(
                itemCondition.trim()
        );

        if (imageUrl != null) {
            item.setImageUrl(
                    imageUrl.trim()
            );
        }

        // -----------------------------------------------------
        // SAVE
        // -----------------------------------------------------

        itemService.saveItem(item);

        return "redirect:/my-listings";
    }


    // =========================================================
    // MARK ITEM AS SOLD
    // POST /item/mark-sold/{id}
    // =========================================================

    @PostMapping("/item/mark-sold/{id}")
    public String markItemSold(
            @PathVariable Long id,
            HttpSession session) {

        User currentUser =
                (User) session.getAttribute(
                        "currentUser"
                );

        if (currentUser == null) {
            return "redirect:/login";
        }

        Item item =
                itemService.getItemById(id);

        if (item == null) {
            return "redirect:/my-listings";
        }

        // -----------------------------------------------------
        // ONLY OWNER CAN MARK SOLD
        // -----------------------------------------------------

        if (!isOwner(item, currentUser)) {
            return "redirect:/my-listings";
        }

        item.setStatus("SOLD");

        itemService.saveItem(item);

        return "redirect:/my-listings";
    }


    // =========================================================
    // MARK ITEM AS AVAILABLE AGAIN
    // POST /item/mark-available/{id}
    // =========================================================

    @PostMapping("/item/mark-available/{id}")
    public String markItemAvailable(
            @PathVariable Long id,
            HttpSession session) {

        User currentUser =
                (User) session.getAttribute(
                        "currentUser"
                );

        if (currentUser == null) {
            return "redirect:/login";
        }

        Item item =
                itemService.getItemById(id);

        if (item == null) {
            return "redirect:/my-listings";
        }

        if (!isOwner(item, currentUser)) {
            return "redirect:/my-listings";
        }

        item.setStatus("AVAILABLE");

        itemService.saveItem(item);

        return "redirect:/my-listings";
    }


    // =========================================================
    // DELETE ITEM
    // POST /item/delete/{id}
    // =========================================================

    @PostMapping("/item/delete/{id}")
    public String deleteItem(
            @PathVariable Long id,
            HttpSession session) {

        User currentUser =
                (User) session.getAttribute(
                        "currentUser"
                );

        if (currentUser == null) {
            return "redirect:/login";
        }

        Item item =
                itemService.getItemById(id);

        if (item == null) {
            return "redirect:/my-listings";
        }

        // -----------------------------------------------------
        // ONLY OWNER CAN DELETE
        // -----------------------------------------------------

        if (!isOwner(item, currentUser)) {
            return "redirect:/my-listings";
        }

        itemService.deleteItem(id);

        return "redirect:/my-listings";
    }


    // =========================================================
    // OWNER CHECK
    // =========================================================

    private boolean isOwner(
            Item item,
            User currentUser) {

        if (item == null ||
                item.getSeller() == null ||
                item.getSeller().getId() == null ||
                currentUser == null ||
                currentUser.getId() == null) {

            return false;
        }

        return item.getSeller()
                .getId()
                .equals(currentUser.getId());
    }
}