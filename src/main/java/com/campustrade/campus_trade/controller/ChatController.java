
package com.campustrade.campus_trade.controller;

import com.campustrade.campus_trade.model.ChatConversation;
import com.campustrade.campus_trade.model.ChatMessage;
import com.campustrade.campus_trade.model.User;
import com.campustrade.campus_trade.repository.UserRepository;
import com.campustrade.campus_trade.service.ChatService;

import jakarta.servlet.http.HttpSession;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@Controller
public class ChatController {

    private final ChatService chatService;
    private final UserRepository userRepository;

    public ChatController(
            ChatService chatService,
            UserRepository userRepository) {
        this.chatService = chatService;
        this.userRepository = userRepository;
    }

    @GetMapping("/chat")
    public String inbox(HttpSession session, Model model) {

        User currentUser = getCurrentUser(session);

        if (currentUser == null) {
            return "redirect:/login";
        }

        List<ChatConversation> conversations =
                chatService.getConversationsWithIncomingMessages(
                        currentUser.getEmail());

        model.addAttribute("currentUser", currentUser);
        model.addAttribute("conversations", conversations);

        return "chat";
    }

    @GetMapping("/chat/new/{userId}")
    public String startConversation(
            @PathVariable Long userId,
            HttpSession session) {

        User currentUser = getCurrentUser(session);

        if (currentUser == null) {
            return "redirect:/login";
        }

        try {
            ChatConversation conversation =
                    chatService.getOrCreateConversation(
                            currentUser.getEmail(),
                            userId);

            return "redirect:/chat/" + conversation.getId();

        } catch (IllegalArgumentException exception) {
            return "redirect:/chat";
        }
    }

    @GetMapping("/chat/{conversationId}")
    public String openConversation(
            @PathVariable Long conversationId,
            @RequestParam(required = false) String error,
            HttpSession session,
            Model model) {

        User currentUser = getCurrentUser(session);

        if (currentUser == null) {
            return "redirect:/login";
        }

        try {
            ChatConversation conversation =
                    chatService.getConversationForUser(
                            conversationId,
                            currentUser.getEmail());

            List<ChatMessage> messages =
                    chatService.getMessages(
                            conversationId,
                            currentUser.getEmail());

            User otherUser =
                    conversation.getOtherUser(
                            currentUser.getEmail());

            model.addAttribute("currentUser", currentUser);
            model.addAttribute("conversation", conversation);
            model.addAttribute("otherUser", otherUser);
            model.addAttribute("messages", messages);
            model.addAttribute("chatError", error);

            return "chat-conversation";

        } catch (IllegalArgumentException exception) {
            return "redirect:/chat";
        }
    }

    private User getCurrentUser(HttpSession session) {

        if (session == null) {
            return null;
        }

        Object emailAttribute =
                session.getAttribute("loggedInUser");

        if (emailAttribute == null) {
            return null;
        }

        return userRepository.findByEmail(
                        emailAttribute.toString()
                                .trim()
                                .toLowerCase())
                .orElse(null);
    }
}
