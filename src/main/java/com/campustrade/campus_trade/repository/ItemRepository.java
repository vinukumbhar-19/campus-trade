package com.campustrade.campus_trade.repository;

import com.campustrade.campus_trade.model.Item;
import com.campustrade.campus_trade.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ItemRepository extends JpaRepository<Item, Long> {

    List<Item> findBySeller(User seller);

    List<Item> findByCategoryIgnoreCase(String category);

    List<Item> findByTitleContainingIgnoreCase(String keyword);

    List<Item> findByStatusIgnoreCase(String status);

    List<Item> findByStatusIgnoreCaseOrderByCreatedAtDesc(
            String status
    );

    List<Item> findAllByOrderByCreatedAtDesc();
}