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
    // OPEN CHAT WITH USER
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

        // Seller / other user
        User otherUser =
                userRepository.findById(userId)
                        .orElse(null);

        if (otherUser == null) {
            return "redirect:/browse";
        }

        // Prevent chatting with yourself
        if (currentUser.getId().equals(otherUser.getId())) {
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

            if (message.getReceiver()
                    .getId()
                    .equals(currentUser.getId())) {

                if (!message.isRead()) {

                    message.setRead(true);

                    messageRepository.save(message);
                }
            }
        }

        model.addAttribute("currentUser", currentUser);
        model.addAttribute("otherUser", otherUser);
        model.addAttribute("messages", messages);

        return "chat";
    }


    // =========================================================
    // SEND MESSAGE
    // =========================================================

    @PostMapping("/chat/send")
    public String sendMessage(
            @RequestParam Long receiverId,
            @RequestParam String message,
            HttpSession session) {

        // Check login
        String loggedInEmail =
                (String) session.getAttribute("loggedInUser");

        if (loggedInEmail == null) {
            return "redirect:/login";
        }

        // Current user
        User sender =
                userRepository.findByEmail(loggedInEmail)
                        .orElse(null);

        if (sender == null) {
            session.invalidate();
            return "redirect:/login";
        }

        // Receiver
        User receiver =
                userRepository.findById(receiverId)
                        .orElse(null);

        if (receiver == null) {
            return "redirect:/browse";
        }

        // Don't allow empty messages
        if (message == null || message.trim().isEmpty()) {

            return "redirect:/chat/" + receiverId;
        }

        // Don't allow sending message to yourself
        if (sender.getId().equals(receiver.getId())) {

            return "redirect:/browse";
        }

        // Create message
        Message newMessage =
                new Message(
                        sender,
                        receiver,
                        message.trim()
                );

        // Save message
        messageRepository.save(newMessage);

        // Return to conversation
        return "redirect:/chat/" + receiverId;
    }


    // =========================================================
    // CHAT LIST
    // =========================================================

    @GetMapping("/chats")
    public String chats(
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
            session.invalidate();
            return "redirect:/login";
        }

        List<Message> receivedMessages =
                messageRepository
                        .findByReceiverOrderBySentAtDesc(currentUser);

        model.addAttribute(
                "currentUser",
                currentUser
        );

        model.addAttribute(
                "messages",
                receivedMessages
        );

        return "chats";
    }
}