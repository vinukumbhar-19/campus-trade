package com.campustrade.campus_trade.controller;

import com.campustrade.campus_trade.dto.ChatMessageResponse;
import com.campustrade.campus_trade.dto.ChatSendRequest;
import com.campustrade.campus_trade.service.ChatService;

import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

import java.util.Map;

@Controller
public class ChatWebSocketController {

    private final ChatService chatService;
    private final SimpMessagingTemplate messagingTemplate;

    public ChatWebSocketController(
            ChatService chatService,
            SimpMessagingTemplate messagingTemplate) {

        this.chatService = chatService;
        this.messagingTemplate = messagingTemplate;
    }

    @MessageMapping("/chat.send")
    public void sendMessage(
            ChatSendRequest request,
            @Header("simpSessionAttributes")
            Map<String, Object> sessionAttributes) {

        if (sessionAttributes == null) {
            throw new IllegalArgumentException(
                    "Login session not found.");
        }

        Object emailAttribute =
                sessionAttributes.get("loggedInUser");

        if (emailAttribute == null) {
            throw new IllegalArgumentException(
                    "Please log in to send messages.");
        }

        if (request == null
                || request.getConversationId() == null) {

            throw new IllegalArgumentException(
                    "A valid conversation is required.");
        }

        ChatMessageResponse response =
                chatService.sendMessageResponse(
                        request.getConversationId(),
                        emailAttribute.toString().trim(),
                        request.getContent());

        messagingTemplate.convertAndSend(
                "/topic/conversation/"
                        + request.getConversationId(),
                response);
    }
}
