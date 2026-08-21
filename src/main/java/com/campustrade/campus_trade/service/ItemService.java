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

        if (item.getStatus() == null ||
                item.getStatus().isBlank()) {

            item.setStatus("AVAILABLE");
        }

        return itemRepository.save(item);
    }

    public List<Item> getAllItems() {

        return itemRepository
                .findByStatusIgnoreCaseOrderByCreatedAtDesc(
                        "AVAILABLE"
                );
    }

    public List<Item> getAllItemsIncludingSold() {

        return itemRepository
                .findAllByOrderByCreatedAtDesc();
    }

    public Item getItemById(Long id) {

        return itemRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Item not found."
                        )
                );
    }

    public List<Item> getItemsBySeller(User seller) {

        return itemRepository.findBySeller(seller);
    }

    public List<Item> searchByCategory(String category) {

        return itemRepository.findByCategoryIgnoreCase(
                category
        );
    }

    public List<Item> searchByKeyword(String keyword) {

        return itemRepository.findByTitleContainingIgnoreCase(
                keyword
        );
    }

    public Item updateItem(
            Long id,
            Item updatedItem,
            User currentUser) {

        Item item = getItemById(id);

        checkOwnership(item, currentUser);

        item.setTitle(updatedItem.getTitle());
        item.setDescription(updatedItem.getDescription());
        item.setPrice(updatedItem.getPrice());
        item.setCategory(updatedItem.getCategory());
        item.setItemCondition(updatedItem.getItemCondition());
        item.setImageUrl(updatedItem.getImageUrl());

        /*
         * Keep the existing status.
         */
        if (item.getStatus() == null ||
                item.getStatus().isBlank()) {

            item.setStatus("AVAILABLE");
        }

        return itemRepository.save(item);
    }

    public void markAsSold(
            Long id,
            User currentUser) {

        Item item = getItemById(id);

        checkOwnership(item, currentUser);

        item.setStatus("SOLD");

        itemRepository.save(item);
    }

    public void markAsAvailable(
            Long id,
            User currentUser) {

        Item item = getItemById(id);

        checkOwnership(item, currentUser);

        item.setStatus("AVAILABLE");

        itemRepository.save(item);
    }

    public void deleteItem(
            Long id,
            User currentUser) {

        Item item = getItemById(id);

        checkOwnership(item, currentUser);

        itemRepository.delete(item);
    }

    private void checkOwnership(
            Item item,
            User currentUser) {

        if (item.getSeller() == null ||
                currentUser == null ||
                !item.getSeller()
                        .getId()
                        .equals(currentUser.getId())) {

            throw new IllegalArgumentException(
                    "You can only modify your own items."
            );
        }
    }
}