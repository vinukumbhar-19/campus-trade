package com.campustrade.campus_trade.controller;

import com.campustrade.campus_trade.model.Message;
import com.campustrade.campus_trade.model.User;
import com.campustrade.campus_trade.repository.MessageRepository;
import com.campustrade.campus_trade.repository.UserRepository;

import jakarta.servlet.http.HttpSession;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
public class ChatController {

    private final UserRepository userRepository;
    private final MessageRepository messageRepository;

    public ChatController(
            UserRepository userRepository,
            MessageRepository messageRepository) {

        this.userRepository = userRepository;
        this.messageRepository = messageRepository;
    }

    // =========================================================
    // OPEN CHAT
    // URL: /chat/{userId}
    // =========================================================

    @GetMapping("/chat/{userId}")
    public String openChat(
            @PathVariable Long userId,
            HttpSession session,
            Model model) {

        // Check login
        String loggedInEmail =
                (String) session.getAttribute("loggedInUser");

        if (loggedInEmail == null) {
            return "redirect:/login";
        }

        // Current logged-in user
        User currentUser =
                userRepository.findByEmail(loggedInEmail)
                        .orElse(null);

        if (currentUser == null) {
            session.invalidate();
            return "redirect:/login";
        }

        // Person we are chatting with
        User otherUser =
                userRepository.findById(userId)
                        .orElse(null);

        if (otherUser == null) {
            return "redirect:/browse";
        }

        // Get conversation
        List<Message> messages =
                messageRepository
                        .findBySenderAndReceiverOrReceiverAndSenderOrderBySentAtAsc(
                                currentUser,
                                otherUser,
                                currentUser,
                                otherUser
                        );

        // Mark received messages as read
        for (Message message : messages) {

            if (message.getReceiver().getId()
                    .equals(currentUser.getId())) {

                message.setRead(true);
            }
        }

        messageRepository.saveAll(messages);

        // Send data to Thymeleaf
        model.addAttribute("currentUser", currentUser);
        model.addAttribute("otherUser", otherUser);
        model.addAttribute("messages", messages);

        return "chat";
    }


    // =========================================================
    // SEND MESSAGE
    // URL: POST /chat/{userId}/send
    // =========================================================

    @PostMapping("/chat/{userId}/send")
    public String sendMessage(
            @PathVariable Long userId,
            @RequestParam String message,
            HttpSession session) {

        // Check login
        String loggedInEmail =
                (String) session.getAttribute("loggedInUser");

        if (loggedInEmail == null) {
            return "redirect:/login";
        }

        // Ignore empty message
        if (message == null ||
                message.trim().isEmpty()) {

            return "redirect:/chat/" + userId;
        }

        // Current user
        User sender =
                userRepository.findByEmail(loggedInEmail)
                        .orElse(null);

        if (sender == null) {
            return "redirect:/login";
        }

        // Receiver
        User receiver =
                userRepository.findById(userId)
                        .orElse(null);

        if (receiver == null) {
            return "redirect:/browse";
        }

        // Prevent messaging yourself
        if (sender.getId().equals(receiver.getId())) {
            return "redirect:/chat/" + userId;
        }

        // Create message
        Message newMessage =
                new Message(
                        sender,
                        receiver,
                        message.trim()
                );

        // Save to database
        messageRepository.save(newMessage);

        // Return to conversation
        return "redirect:/chat/" + userId;
    }


    // =========================================================
    // CHAT LIST
    // URL: /messages
    // =========================================================

    @GetMapping("/messages")
    public String messages(
            HttpSession session,
            Model model) {

        String loggedInEmail =
                (String) session.getAttribute("loggedInUser");

        if (loggedInEmail == null) {
            return "redirect:/login";
        }

        User currentUser =
                userRepository.findByEmail(loggedInEmail)
                        .orElse(null);

        if (currentUser == null) {
            return "redirect:/login";
        }

        List<Message> receivedMessages =
                messageRepository
                        .findByReceiverOrderBySentAtDesc(
                                currentUser
                        );

        long unreadCount =
                messageRepository
                        .countByReceiverAndIsReadFalse(
                                currentUser
                        );

        model.addAttribute(
                "messages",
                receivedMessages
        );

        model.addAttribute(
                "unreadCount",
                unreadCount
        );

        model.addAttribute(
                "currentUser",
                currentUser
        );

        return "messages";
    }
}