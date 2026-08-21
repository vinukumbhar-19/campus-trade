package com.campustrade.campus_trade.controller;

import com.campustrade.campus_trade.model.Item;
import com.campustrade.campus_trade.model.User;
import com.campustrade.campus_trade.service.ItemService;

import jakarta.servlet.http.HttpSession;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.UUID;

@Controller
public class ItemController {

    private final ItemService itemService;

    private final Path uploadPath =
            Paths.get("uploads/items")
                    .toAbsolutePath()
                    .normalize();

    public ItemController(ItemService itemService) {
        this.itemService = itemService;

        try {
            Files.createDirectories(uploadPath);
        } catch (IOException e) {
            throw new RuntimeException(
                    "Could not create image upload directory.",
                    e
            );
        }
    }

    /* =========================================================
       BROWSE
    ========================================================= */

    @GetMapping("/browse")
    public String browseItems(
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String search,
            Model model) {

        List<Item> items;

        if (search != null && !search.isBlank()) {

            items = itemService.searchByKeyword(search);

            model.addAttribute(
                    "searchQuery",
                    search
            );

        } else if (category != null && !category.isBlank()) {

            items = itemService.searchByCategory(category);

            model.addAttribute(
                    "selectedCategory",
                    category
            );

        } else {

            items = itemService.getAllItems();
        }

        model.addAttribute("items", items);

        model.addAttribute(
                "categories",
                getCategories()
        );

        return "browse";
    }

    /* =========================================================
       ITEM DETAIL
    ========================================================= */

    @GetMapping("/item/{id}")
    public String itemDetail(
            @PathVariable Long id,
            Model model) {

        try {

            Item item =
                    itemService.getItemById(id);

            model.addAttribute(
                    "item",
                    item
            );

            return "item-detail";

        } catch (Exception e) {

            return "redirect:/browse";
        }
    }

    /* =========================================================
       SELL PAGE
    ========================================================= */

    @GetMapping("/sell")
    public String sellPage(
            HttpSession session,
            Model model) {

        User user =
                getCurrentUser(session);

        if (user == null) {
            return "redirect:/login";
        }

        model.addAttribute(
                "item",
                new Item()
        );

        model.addAttribute(
                "categories",
                getCategories()
        );

        model.addAttribute(
                "conditions",
                getConditions()
        );

        return "sell";
    }

    /* =========================================================
       CREATE ITEM
    ========================================================= */

    @PostMapping("/sell")
    public String createItem(
            @ModelAttribute Item item,

            @RequestParam(
                    value = "imageFile",
                    required = false
            )
            MultipartFile imageFile,

            HttpSession session,

            RedirectAttributes redirectAttrs) {

        User user =
                getCurrentUser(session);

        if (user == null) {
            return "redirect:/login";
        }

        try {

            item.setSeller(user);

            if (imageFile != null &&
                    !imageFile.isEmpty()) {

                String imageUrl =
                        saveImage(imageFile);

                item.setImageUrl(imageUrl);
            }

            item.setStatus("AVAILABLE");

            itemService.createItem(item);

            redirectAttrs.addFlashAttribute(
                    "success",
                    "Item listed successfully!"
            );

            return "redirect:/browse";

        } catch (Exception e) {

            redirectAttrs.addFlashAttribute(
                    "error",
                    e.getMessage()
            );

            return "redirect:/sell";
        }
    }

    /* =========================================================
       MY LISTINGS
    ========================================================= */

    @GetMapping("/my-listings")
    public String myListings(
            HttpSession session,
            Model model) {

        User user =
                getCurrentUser(session);

        if (user == null) {
            return "redirect:/login";
        }

        List<Item> items =
                itemService.getItemsBySeller(user);

        model.addAttribute(
                "items",
                items
        );

        return "my-listings";
    }

    /* =========================================================
       EDIT PAGE
    ========================================================= */

    @GetMapping("/item/{id}/edit")
    public String editItemPage(
            @PathVariable Long id,
            HttpSession session,
            Model model,
            RedirectAttributes redirectAttrs) {

        User user =
                getCurrentUser(session);

        if (user == null) {
            return "redirect:/login";
        }

        try {

            Item item =
                    itemService.getItemById(id);

            if (item.getSeller() == null ||
                    !item.getSeller()
                            .getId()
                            .equals(user.getId())) {

                redirectAttrs.addFlashAttribute(
                        "error",
                        "You can only edit your own items."
                );

                return "redirect:/my-listings";
            }

            model.addAttribute(
                    "item",
                    item
            );

            model.addAttribute(
                    "categories",
                    getCategories()
            );

            model.addAttribute(
                    "conditions",
                    getConditions()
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

    /* =========================================================
       UPDATE ITEM
    ========================================================= */

    @PostMapping("/item/{id}/edit")
    public String updateItem(
            @PathVariable Long id,

            @ModelAttribute Item updatedItem,

            @RequestParam(
                    value = "imageFile",
                    required = false
            )
            MultipartFile imageFile,

            HttpSession session,

            RedirectAttributes redirectAttrs) {

        User user =
                getCurrentUser(session);

        if (user == null) {
            return "redirect:/login";
        }

        try {

            Item existingItem =
                    itemService.getItemById(id);

            if (existingItem.getSeller() == null ||
                    !existingItem.getSeller()
                            .getId()
                            .equals(user.getId())) {

                throw new IllegalArgumentException(
                        "You can only edit your own items."
                );
            }

            if (imageFile != null &&
                    !imageFile.isEmpty()) {

                String imageUrl =
                        saveImage(imageFile);

                updatedItem.setImageUrl(
                        imageUrl
                );

                deleteImage(
                        existingItem.getImageUrl()
                );

            } else {

                updatedItem.setImageUrl(
                        existingItem.getImageUrl()
                );
            }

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

    /* =========================================================
       MARK AS SOLD
    ========================================================= */

    @PostMapping("/item/{id}/sold")
    public String markAsSold(
            @PathVariable Long id,
            HttpSession session,
            RedirectAttributes redirectAttrs) {

        User user =
                getCurrentUser(session);

        if (user == null) {
            return "redirect:/login";
        }

        try {

            itemService.markAsSold(
                    id,
                    user
            );

            redirectAttrs.addFlashAttribute(
                    "success",
                    "Item marked as sold."
            );

        } catch (Exception e) {

            redirectAttrs.addFlashAttribute(
                    "error",
                    e.getMessage()
            );
        }

        return "redirect:/my-listings";
    }

    /* =========================================================
       MARK AS AVAILABLE
    ========================================================= */

    @PostMapping("/item/{id}/available")
    public String markAsAvailable(
            @PathVariable Long id,
            HttpSession session,
            RedirectAttributes redirectAttrs) {

        User user =
                getCurrentUser(session);

        if (user == null) {
            return "redirect:/login";
        }

        try {

            itemService.markAsAvailable(
                    id,
                    user
            );

            redirectAttrs.addFlashAttribute(
                    "success",
                    "Item is available again."
            );

        } catch (Exception e) {

            redirectAttrs.addFlashAttribute(
                    "error",
                    e.getMessage()
            );
        }

        return "redirect:/my-listings";
    }

    /* =========================================================
       DELETE
    ========================================================= */

    @PostMapping("/item/{id}/delete")
    public String deleteItem(
            @PathVariable Long id,
            HttpSession session,
            RedirectAttributes redirectAttrs) {

        User user =
                getCurrentUser(session);

        if (user == null) {
            return "redirect:/login";
        }

        try {

            Item item =
                    itemService.getItemById(id);

            if (item.getSeller() == null ||
                    !item.getSeller()
                            .getId()
                            .equals(user.getId())) {

                throw new IllegalArgumentException(
                        "You can only delete your own items."
                );
            }

            itemService.deleteItem(
                    id,
                    user
            );

            deleteImage(
                    item.getImageUrl()
            );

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

    /* =========================================================
       SAVE IMAGE
    ========================================================= */

    private String saveImage(
            MultipartFile imageFile)
            throws IOException {

        if (imageFile == null ||
                imageFile.isEmpty()) {

            throw new IllegalArgumentException(
                    "Please select an image."
            );
        }

        long maxSize =
                5L * 1024 * 1024;

        if (imageFile.getSize() > maxSize) {

            throw new IllegalArgumentException(
                    "Image size must be less than 5 MB."
            );
        }

        String contentType =
                imageFile.getContentType();

        if (contentType == null ||
                !isAllowedImageType(contentType)) {

            throw new IllegalArgumentException(
                    "Only JPG, JPEG, PNG and WEBP images are allowed."
            );
        }

        String originalFilename =
                imageFile.getOriginalFilename();

        if (originalFilename == null ||
                originalFilename.isBlank()) {

            throw new IllegalArgumentException(
                    "Invalid image filename."
            );
        }

        String extension =
                getFileExtension(
                        originalFilename
                );

        if (extension.isBlank()) {

            throw new IllegalArgumentException(
                    "Invalid image extension."
            );
        }

        String filename =
                UUID.randomUUID()
                        .toString()
                        + extension;

        Path destination =
                uploadPath
                        .resolve(filename)
                        .normalize();

        if (!destination.startsWith(
                uploadPath
        )) {

            throw new IllegalArgumentException(
                    "Invalid image path."
            );
        }

        Files.copy(
                imageFile.getInputStream(),
                destination
        );

        return "/uploads/items/" + filename;
    }

    /* =========================================================
       IMAGE TYPE
    ========================================================= */

    private boolean isAllowedImageType(
            String contentType) {

        return contentType.equalsIgnoreCase(
                "image/jpeg"
        )
                ||
                contentType.equalsIgnoreCase(
                        "image/png"
                )
                ||
                contentType.equalsIgnoreCase(
                        "image/webp"
                );
    }

    /* =========================================================
       FILE EXTENSION
    ========================================================= */

    private String getFileExtension(
            String filename) {

        int lastDot =
                filename.lastIndexOf('.');

        if (lastDot == -1) {
            return "";
        }

        String extension =
                filename.substring(lastDot)
                        .toLowerCase();

        if (extension.equals(".jpg")
                || extension.equals(".jpeg")
                || extension.equals(".png")
                || extension.equals(".webp")) {

            return extension;
        }

        return "";
    }

    /* =========================================================
       DELETE IMAGE
    ========================================================= */

    private void deleteImage(
            String imageUrl) {

        if (imageUrl == null ||
                imageUrl.isBlank()) {

            return;
        }

        String prefix =
                "/uploads/items/";

        if (!imageUrl.startsWith(prefix)) {
            return;
        }

        try {

            String filename =
                    imageUrl.substring(
                            prefix.length()
                    );

            Path imagePath =
                    uploadPath
                            .resolve(filename)
                            .normalize();

            if (!imagePath.startsWith(
                    uploadPath
            )) {
                return;
            }

            Files.deleteIfExists(
                    imagePath
            );

        } catch (Exception ignored) {
        }
    }

    /* =========================================================
       CATEGORIES
    ========================================================= */

    private String[] getCategories() {

        return new String[]{
                "Textbooks",
                "Electronics",
                "Furniture",
                "Clothing",
                "Sports",
                "Others"
        };
    }

    /* =========================================================
       CONDITIONS
    ========================================================= */

    private String[] getConditions() {

        return new String[]{
                "New",
                "Like New",
                "Good",
                "Fair"
        };
    }

    /* =========================================================
       CURRENT USER
    ========================================================= */

    private User getCurrentUser(
            HttpSession session) {

        return (User)
                session.getAttribute(
                        "currentUser"
                );
    }
}