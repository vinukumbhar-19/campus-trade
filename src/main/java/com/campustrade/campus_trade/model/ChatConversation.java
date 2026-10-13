
package com.campustrade.campus_trade.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.time.ZoneId;

@Entity
@Table(
    name = "chat_conversations",
    indexes = {
        @Index(name = "idx_chat_user_one", columnList = "user_one_id"),
        @Index(name = "idx_chat_user_two", columnList = "user_two_id")
    }
)
public class ChatConversation {

    private static final ZoneId INDIA_ZONE =
            ZoneId.of("Asia/Kolkata");

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_one_id", nullable = false)
    private User userOne;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_two_id", nullable = false)
    private User userTwo;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    public ChatConversation() {
    }

    public ChatConversation(User userOne, User userTwo) {
        this.userOne = userOne;
        this.userTwo = userTwo;

        LocalDateTime now = LocalDateTime.now(INDIA_ZONE);
        this.createdAt = now;
        this.updatedAt = now;
    }

    @PrePersist
    protected void onCreate() {
        LocalDateTime now = LocalDateTime.now(INDIA_ZONE);

        if (createdAt == null) {
            createdAt = now;
        }

        if (updatedAt == null) {
            updatedAt = now;
        }
    }

    public Long getId() {
        return id;
    }

    public User getUserOne() {
        return userOne;
    }

    public void setUserOne(User userOne) {
        this.userOne = userOne;
    }

    public User getUserTwo() {
        return userTwo;
    }

    public void setUserTwo(User userTwo) {
        this.userTwo = userTwo;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public User getOtherUser(String email) {
        if (email == null) {
            return userOne;
        }

        if (userOne.getEmail().equalsIgnoreCase(email)) {
            return userTwo;
        }

        return userOne;
    }
}
