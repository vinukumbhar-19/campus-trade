package com.campustrade.campus_trade.service;

import com.campustrade.campus_trade.model.Item;
import com.campustrade.campus_trade.model.User;
import com.campustrade.campus_trade.repository.ItemRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class ItemService {

    private final ItemRepository itemRepository;

    public ItemService(ItemRepository itemRepository) {
        this.itemRepository = itemRepository;
    }

    public Item createItem(Item item) {
        return itemRepository.save(item);
    }

    public List<Item> getAllItems() {
        return itemRepository.findAllByOrderByCreatedAtDesc();
    }

    public Item getItemById(Long id) {
        return itemRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Item not found."));
    }

    public List<Item> getItemsBySeller(User seller) {
        return itemRepository.findBySeller(seller);
    }

    public List<Item> searchByCategory(String category) {
        return itemRepository.findByCategoryIgnoreCase(category);
    }

    public List<Item> searchByKeyword(String keyword) {
        return itemRepository.findByTitleContainingIgnoreCase(keyword);
    }

    // ---------- Update Item ----------

    public Item updateItem(Long id, Item updatedItem, User currentUser) {

        Item item = getItemById(id);

        if (!item.getSeller().getId().equals(currentUser.getId())) {
            throw new IllegalArgumentException(
                    "You can only edit your own items.");
        }

        item.setTitle(updatedItem.getTitle());
        item.setDescription(updatedItem.getDescription());
        item.setPrice(updatedItem.getPrice());
        item.setCategory(updatedItem.getCategory());
        item.setItemCondition(updatedItem.getItemCondition());
        item.setImageUrl(updatedItem.getImageUrl());

        return itemRepository.save(item);
    }

    // ---------- Delete Item ----------

    public void deleteItem(Long id, User currentUser) {

        Item item = getItemById(id);

        if (!item.getSeller().getId().equals(currentUser.getId())) {
            throw new IllegalArgumentException(
                    "You can only delete your own items.");
        }

        itemRepository.delete(item);
    }
}