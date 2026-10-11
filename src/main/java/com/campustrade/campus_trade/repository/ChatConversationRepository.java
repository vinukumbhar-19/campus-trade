package com.campustrade.campus_trade.repository;

import com.campustrade.campus_trade.model.ChatConversation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ChatConversationRepository
        extends JpaRepository<ChatConversation, Long> {

    @Query("""
        SELECT c
        FROM ChatConversation c
        WHERE
            (LOWER(c.userOne.email) = LOWER(:email)
             OR LOWER(c.userTwo.email) = LOWER(:email))
        ORDER BY c.updatedAt DESC
        """)
    List<ChatConversation> findAllForUser(
            @Param("email") String email);

    @Query("""
        SELECT c
        FROM ChatConversation c
        WHERE
            (c.userOne.id = :firstId AND c.userTwo.id = :secondId)
            OR
            (c.userOne.id = :secondId AND c.userTwo.id = :firstId)
        """)
    Optional<ChatConversation> findBetweenUsers(
            @Param("firstId") Long firstId,
            @Param("secondId") Long secondId);

    @Query("""
        SELECT c
        FROM ChatConversation c
        WHERE c.id = :conversationId
          AND (
              LOWER(c.userOne.email) = LOWER(:email)
              OR LOWER(c.userTwo.email) = LOWER(:email)
          )
        """)
    Optional<ChatConversation> findForParticipant(
            @Param("conversationId") Long conversationId,
            @Param("email") String email);

    @Query("""
        SELECT COUNT(c) > 0
        FROM ChatConversation c
        WHERE c.id = :conversationId
          AND (
              LOWER(c.userOne.email) = LOWER(:email)
              OR LOWER(c.userTwo.email) = LOWER(:email)
          )
        """)
    boolean isParticipant(
            @Param("conversationId") Long conversationId,
            @Param("email") String email);
}
