package com.campustrade.campus_trade.service;

import com.campustrade.campus_trade.model.Item;
import com.campustrade.campus_trade.model.User;
import com.campustrade.campus_trade.repository.ItemRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class ItemService {

    private final ItemRepository itemRepository;

    public ItemService(ItemRepository itemRepository) {
        this.itemRepository = itemRepository;
    }


    // =========================================================
    // SAVE ITEM
    // =========================================================

    public Item saveItem(Item item) {
        return itemRepository.save(item);
    }


    // =========================================================
    // GET ALL AVAILABLE ITEMS
    // =========================================================

    public List<Item> getAvailableItems() {

        return itemRepository
                .findByStatusOrderByCreatedAtDesc("AVAILABLE");
    }


    // =========================================================
    // GET ALL ITEMS
    // =========================================================

    public List<Item> getAllItems() {

        return itemRepository
                .findAllByOrderByCreatedAtDesc();
    }


    // =========================================================
    // SEARCH ITEMS
    // =========================================================

    public List<Item> searchItems(
            String search,
            String category) {

        String searchQuery =
                search == null
                        ? ""
                        : search.trim();

        String selectedCategory =
                category == null
                        ? ""
                        : category.trim();

        // -----------------------------------------------------
        // NO SEARCH + NO CATEGORY
        // -----------------------------------------------------

        if (searchQuery.isEmpty()
                && selectedCategory.isEmpty()) {

            return getAvailableItems();
        }


        // -----------------------------------------------------
        // SEARCH + CATEGORY
        // -----------------------------------------------------

        if (!searchQuery.isEmpty()
                && !selectedCategory.isEmpty()) {

            return itemRepository
                    .searchByKeywordAndCategory(
                            searchQuery,
                            selectedCategory,
                            "AVAILABLE"
                    );
        }


        // -----------------------------------------------------
        // SEARCH ONLY
        // -----------------------------------------------------

        if (!searchQuery.isEmpty()) {

            return itemRepository
                    .searchAvailableItems(
                            searchQuery,
                            "AVAILABLE"
                    );
        }


        // -----------------------------------------------------
        // CATEGORY ONLY
        // -----------------------------------------------------

        return itemRepository
                .findByCategoryIgnoreCaseAndStatusOrderByCreatedAtDesc(
                        selectedCategory,
                        "AVAILABLE"
                );
    }


    // =========================================================
    // GET ITEM BY ID
    // =========================================================

    public Item getItemById(Long id) {

        if (id == null) {
            return null;
        }

        Optional<Item> item =
                itemRepository.findById(id);

        return item.orElse(null);
    }


    // =========================================================
    // GET ITEMS BY SELLER
    // =========================================================

    public List<Item> getItemsBySeller(User seller) {

        if (seller == null) {
            return List.of();
        }

        return itemRepository
                .findBySellerOrderByCreatedAtDesc(seller);
    }


    // =========================================================
    // GET ITEMS BY STATUS
    // =========================================================

    public List<Item> getItemsByStatus(String status) {

        if (status == null || status.trim().isEmpty()) {
            return List.of();
        }

        return itemRepository.findByStatus(status.trim());
    }


    // =========================================================
    // GET CATEGORIES
    // =========================================================

    public List<String> getCategories() {

        return itemRepository
                .findAll()
                .stream()
                .map(Item::getCategory)
                .filter(category ->
                        category != null
                                && !category.trim().isEmpty())
                .map(String::trim)
                .distinct()
                .sorted()
                .toList();
    }


    // =========================================================
    // DELETE ITEM
    // =========================================================

    @Transactional
    public void deleteItem(Long id) {

        if (id == null) {
            return;
        }

        if (itemRepository.existsById(id)) {
            itemRepository.deleteById(id);
        }
    }
}