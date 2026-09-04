package com.campustrade.campus_trade.controller;

import com.campustrade.campus_trade.model.Item;
import com.campustrade.campus_trade.model.User;
import com.campustrade.campus_trade.service.ItemService;

import jakarta.servlet.http.HttpSession;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Controller
public class ItemController {

    private final ItemService itemService;

    private static final String UPLOAD_DIR = "uploads/items";

    public ItemController(ItemService itemService) {
        this.itemService = itemService;
    }

    // =========================================================
    // BROWSE ITEMS
    // GET /browse
    // =========================================================

    @GetMapping("/browse")
    public String browseItems(
            @RequestParam(required = false, defaultValue = "") String search,
            @RequestParam(required = false, defaultValue = "") String category,
            HttpSession session,
            Model model) {

        User currentUser =
                (User) session.getAttribute("currentUser");

        String searchQuery =
                search == null ? "" : search.trim();

        String selectedCategory =
                category == null ? "" : category.trim();

        List<Item> items =
                itemService.searchItems(
                        searchQuery,
                        selectedCategory
                );

        model.addAttribute("currentUser", currentUser);
        model.addAttribute("items", items);
        model.addAttribute(
                "categories",
                itemService.getCategories()
        );
        model.addAttribute("searchQuery", searchQuery);
        model.addAttribute(
                "selectedCategory",
                selectedCategory
        );

        return "browse";
    }


    // =========================================================
    // SELL ITEM PAGE
    // GET /sell
    // =========================================================

    @GetMapping("/sell")
    public String sellPage(
            HttpSession session,
            Model model) {

        User currentUser =
                (User) session.getAttribute("currentUser");

        // Login required
        if (currentUser == null) {
            return "redirect:/login";
        }

        Item item = new Item();

        model.addAttribute("item", item);
        model.addAttribute("currentUser", currentUser);

        List<String> categories =
                itemService.getCategories();

        // If database has no categories yet,
        // show default categories.
        if (categories == null || categories.isEmpty()) {

            categories = List.of(
                    "Books",
                    "Electronics",
                    "Academic Tools",
                    "Sports Equipment",
                    "Project Materials",
                    "Other"
            );
        }

        model.addAttribute(
                "categories",
                categories
        );

        model.addAttribute(
                "conditions",
                List.of(
                        "New",
                        "Like New",
                        "Good",
                        "Fair",
                        "Used"
                )
        );

        return "sell";
    }


    // =========================================================
    // SELL ITEM
    // POST /sell
    // =========================================================

    @PostMapping("/sell")
    public String sellItem(
            @ModelAttribute("item") Item item,

            @RequestParam(
                    value = "imageFile",
                    required = false
            )
            MultipartFile imageFile,

            HttpSession session,
            Model model) {

        User currentUser =
                (User) session.getAttribute("currentUser");

        // Login required
        if (currentUser == null) {
            return "redirect:/login";
        }

        try {

            // =================================================
            // VALIDATE TITLE
            // =================================================

            if (item.getTitle() == null ||
                    item.getTitle().trim().isEmpty()) {

                throw new IllegalArgumentException(
                        "Item title is required."
                );
            }

            // =================================================
            // VALIDATE PRICE
            // =================================================

            if (item.getPrice() == null ||
                    item.getPrice() < 0) {

                throw new IllegalArgumentException(
                        "Please enter a valid price."
                );
            }

            // =================================================
            // VALIDATE CATEGORY
            // =================================================

            if (item.getCategory() == null ||
                    item.getCategory().trim().isEmpty()) {

                throw new IllegalArgumentException(
                        "Please select a category."
                );
            }

            // =================================================
            // VALIDATE CONDITION
            // =================================================

            if (item.getItemCondition() == null ||
                    item.getItemCondition().trim().isEmpty()) {

                throw new IllegalArgumentException(
                        "Please select the item condition."
                );
            }

            // =================================================
            // CLEAN DATA
            // =================================================

            item.setTitle(
                    item.getTitle().trim()
            );

            item.setDescription(
                    item.getDescription() == null
                            ? ""
                            : item.getDescription().trim()
            );

            item.setCategory(
                    item.getCategory().trim()
            );

            item.setItemCondition(
                    item.getItemCondition().trim()
            );

            // =================================================
            // SET SELLER
            // =================================================

            item.setSeller(currentUser);

            // =================================================
            // SET STATUS
            // =================================================

            item.setStatus("AVAILABLE");

            // =================================================
            // SET CREATED DATE
            // =================================================

            if (item.getCreatedAt() == null) {

                item.setCreatedAt(
                        LocalDateTime.now()
                );
            }

            // =================================================
            // IMAGE UPLOAD
            // =================================================

            if (imageFile != null &&
                    !imageFile.isEmpty()) {

                // ---------------------------------------------
                // MAXIMUM SIZE = 5 MB
                // ---------------------------------------------

                long maxSize =
                        5L * 1024L * 1024L;

                if (imageFile.getSize() > maxSize) {

                    throw new IllegalArgumentException(
                            "Image size must be less than 5 MB."
                    );
                }

                // ---------------------------------------------
                // VALIDATE IMAGE TYPE
                // ---------------------------------------------

                String contentType =
                        imageFile.getContentType();

                if (contentType == null ||
                        !(
                                contentType.equalsIgnoreCase(
                                        "image/jpeg"
                                )
                                ||
                                contentType.equalsIgnoreCase(
                                        "image/png"
                                )
                                ||
                                contentType.equalsIgnoreCase(
                                        "image/webp"
                                )
                        )) {

                    throw new IllegalArgumentException(
                            "Only JPG, JPEG, PNG or WEBP images are allowed."
                    );
                }

                // ---------------------------------------------
                // CREATE UPLOAD DIRECTORY
                // ---------------------------------------------

                Path uploadPath =
                        Paths.get(UPLOAD_DIR);

                if (!Files.exists(uploadPath)) {

                    Files.createDirectories(
                            uploadPath
                    );
                }

                // ---------------------------------------------
                // ORIGINAL FILE NAME
                // ---------------------------------------------

                String originalName =
                        imageFile.getOriginalFilename();

                // ---------------------------------------------
                // FILE EXTENSION
                // ---------------------------------------------

                String extension = "";

                if (originalName != null &&
                        originalName.contains(".")) {

                    extension =
                            originalName
                                    .substring(
                                            originalName
                                                    .lastIndexOf(".")
                                    )
                                    .toLowerCase();
                }

                // ---------------------------------------------
                // UNIQUE FILE NAME
                // ---------------------------------------------

                String fileName =
                        UUID.randomUUID()
                                .toString()
                                + extension;

                // ---------------------------------------------
                // FINAL FILE PATH
                // ---------------------------------------------

                Path filePath =
                        uploadPath.resolve(fileName);

                // ---------------------------------------------
                // SAVE IMAGE
                // ---------------------------------------------

                Files.copy(
                        imageFile.getInputStream(),
                        filePath,
                        StandardCopyOption.REPLACE_EXISTING
                );

                // ---------------------------------------------
                // SAVE IMAGE URL IN DATABASE
                // ---------------------------------------------

                item.setImageUrl(
                        "/uploads/items/" + fileName
                );
            }

            // =================================================
            // SAVE ITEM
            // =================================================

            itemService.saveItem(item);

            // =================================================
            // SUCCESS
            // =================================================

            return "redirect:/my-listings";

        } catch (IllegalArgumentException e) {

            model.addAttribute(
                    "error",
                    e.getMessage()
            );

        } catch (IOException e) {

            model.addAttribute(
                    "error",
                    "Unable to upload the image. Please try again."
            );

        } catch (Exception e) {

            model.addAttribute(
                    "error",
                    "Unable to list the item. Please try again."
            );
        }

        // =====================================================
        // RELOAD SELL PAGE AFTER ERROR
        // =====================================================

        model.addAttribute(
                "currentUser",
                currentUser
        );

        List<String> categories =
                itemService.getCategories();

        if (categories == null ||
                categories.isEmpty()) {

            categories = List.of(
                    "Books",
                    "Electronics",
                    "Academic Tools",
                    "Sports Equipment",
                    "Project Materials",
                    "Other"
            );
        }

        model.addAttribute(
                "categories",
                categories
        );

        model.addAttribute(
                "conditions",
                List.of(
                        "New",
                        "Like New",
                        "Good",
                        "Fair",
                        "Used"
                )
        );

        return "sell";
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
                (User) session.getAttribute("currentUser");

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
                (User) session.getAttribute("currentUser");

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
                (User) session.getAttribute("currentUser");

        if (currentUser == null) {
            return "redirect:/login";
        }

        Item item =
                itemService.getItemById(id);

        if (item == null) {
            return "redirect:/my-listings";
        }

        // Only owner can edit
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
                (User) session.getAttribute("currentUser");

        if (currentUser == null) {
            return "redirect:/login";
        }

        Item item =
                itemService.getItemById(id);

        if (item == null) {
            return "redirect:/my-listings";
        }

        // Only owner can update
        if (!isOwner(item, currentUser)) {
            return "redirect:/my-listings";
        }

        // Update title
        item.setTitle(
                title == null
                        ? ""
                        : title.trim()
        );

        // Update description
        item.setDescription(
                description == null
                        ? ""
                        : description.trim()
        );

        // Update price
        item.setPrice(price);

        // Update category
        item.setCategory(
                category == null
                        ? ""
                        : category.trim()
        );

        // Update condition
        item.setItemCondition(
                itemCondition == null
                        ? ""
                        : itemCondition.trim()
        );

        // Update image URL if supplied
        if (imageUrl != null &&
                !imageUrl.trim().isEmpty()) {

            item.setImageUrl(
                    imageUrl.trim()
            );
        }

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
                (User) session.getAttribute("currentUser");

        if (currentUser == null) {
            return "redirect:/login";
        }

        Item item =
                itemService.getItemById(id);

        if (item == null) {
            return "redirect:/my-listings";
        }

        // Only owner can mark sold
        if (!isOwner(item, currentUser)) {
            return "redirect:/my-listings";
        }

        item.setStatus("SOLD");

        itemService.saveItem(item);

        return "redirect:/my-listings";
    }


    // =========================================================
    // MARK ITEM AS AVAILABLE
    // POST /item/mark-available/{id}
    // =========================================================

    @PostMapping("/item/mark-available/{id}")
    public String markItemAvailable(
            @PathVariable Long id,
            HttpSession session) {

        User currentUser =
                (User) session.getAttribute("currentUser");

        if (currentUser == null) {
            return "redirect:/login";
        }

        Item item =
                itemService.getItemById(id);

        if (item == null) {
            return "redirect:/my-listings";
        }

        // Only owner can mark available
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
                (User) session.getAttribute("currentUser");

        if (currentUser == null) {
            return "redirect:/login";
        }

        Item item =
                itemService.getItemById(id);

        if (item == null) {
            return "redirect:/my-listings";
        }

        // Only owner can delete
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