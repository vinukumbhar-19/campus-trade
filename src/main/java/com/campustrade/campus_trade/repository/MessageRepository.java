package com.campustrade.campus_trade.repository;

import com.campustrade.campus_trade.model.Message;
import com.campustrade.campus_trade.model.User;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MessageRepository
        extends JpaRepository<Message, Long> {

    List<Message>
    findBySenderAndReceiverOrReceiverAndSenderOrderBySentAtAsc(
            User sender,
            User receiver,
            User receiver2,
            User sender2
    );

    List<Message>
    findByReceiverOrderBySentAtDesc(
            User receiver
    );

    List<Message>
    findByReceiverAndIsReadFalseOrderBySentAtDesc(
            User receiver
    );

    long countByReceiverAndIsReadFalse(
            User receiver
    );
}