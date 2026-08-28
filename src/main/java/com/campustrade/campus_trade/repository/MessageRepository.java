package com.campustrade.campus_trade.repository;

import com.campustrade.campus_trade.model.Message;
import com.campustrade.campus_trade.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MessageRepository extends JpaRepository<Message, Long> {

    // Get conversation between two users
    List<Message> findBySenderAndReceiverOrReceiverAndSenderOrderBySentAtAsc(
            User sender,
            User receiver,
            User receiver2,
            User sender2
    );

    // Get messages received by a user
    List<Message> findByReceiverOrderBySentAtDesc(User receiver);

    // Get unread messages received by a user
    List<Message> findByReceiverAndIsReadFalseOrderBySentAtDesc(User receiver);

    // Count unread messages
    long countByReceiverAndIsReadFalse(User receiver);
}