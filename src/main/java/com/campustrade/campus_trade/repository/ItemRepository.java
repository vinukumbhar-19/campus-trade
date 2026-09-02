package com.campustrade.campus_trade.repository;

import com.campustrade.campus_trade.model.Item;
import com.campustrade.campus_trade.model.User;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import org.springframework.data.repository.query.Param;

import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ItemRepository
        extends JpaRepository<Item, Long> {

    // =========================================================
    // ALL AVAILABLE ITEMS
    // =========================================================

    List<Item> findByStatusOrderByCreatedAtDesc(
            String status
    );

    // =========================================================
    // ALL ITEMS - NEWEST FIRST
    // =========================================================

    List<Item> findAllByOrderByCreatedAtDesc();

    // =========================================================
    // CATEGORY
    // =========================================================

    List<Item> findByCategoryIgnoreCaseAndStatusOrderByCreatedAtDesc(
            String category,
            String status
    );

    // =========================================================
    // SEARCH BY TITLE
    // =========================================================

    List<Item> findByTitleContainingIgnoreCaseAndStatusOrderByCreatedAtDesc(
            String title,
            String status
    );

    // =========================================================
    // SEARCH TITLE + DESCRIPTION
    // =========================================================

    @Query("""
            SELECT i
            FROM Item i
            WHERE i.status = :status
            AND (
                LOWER(i.title) LIKE LOWER(CONCAT('%', :keyword, '%'))
                OR
                LOWER(i.description) LIKE LOWER(CONCAT('%', :keyword, '%'))
                OR
                LOWER(i.category) LIKE LOWER(CONCAT('%', :keyword, '%'))
            )
            ORDER BY i.createdAt DESC
            """)
    List<Item> searchAvailableItems(
            @Param("keyword")
            String keyword,

            @Param("status")
            String status
    );

    // =========================================================
    // SEARCH + CATEGORY
    // =========================================================

    @Query("""
            SELECT i
            FROM Item i
            WHERE i.status = :status
            AND LOWER(i.category) = LOWER(:category)
            AND (
                LOWER(i.title) LIKE LOWER(CONCAT('%', :keyword, '%'))
                OR
                LOWER(i.description) LIKE LOWER(CONCAT('%', :keyword, '%'))
            )
            ORDER BY i.createdAt DESC
            """)
    List<Item> searchByKeywordAndCategory(
            @Param("keyword")
            String keyword,

            @Param("category")
            String category,

            @Param("status")
            String status
    );

    // =========================================================
    // FIND ONE ITEM
    // =========================================================

    Optional<Item> findById(Long id);

    // =========================================================
    // ITEMS BY SELLER
    // =========================================================

    List<Item> findBySellerOrderByCreatedAtDesc(
            User seller
    );

    // =========================================================
    // ITEMS BY STATUS
    // =========================================================

    List<Item> findByStatus(
            String status
    );
}