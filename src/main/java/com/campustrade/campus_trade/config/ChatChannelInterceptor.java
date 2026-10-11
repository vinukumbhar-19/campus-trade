package com.campustrade.campus_trade.config;

import com.campustrade.campus_trade.service.ChatService;

import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.support.MessageHeaderAccessor;
import org.springframework.stereotype.Component;

import java.security.Principal;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Component
public class ChatChannelInterceptor implements ChannelInterceptor {

    private static final Pattern TOPIC_PATTERN =
            Pattern.compile("^/topic/conversation/(\\d+)$");

    private final ChatService chatService;

    public ChatChannelInterceptor(ChatService chatService) {
        this.chatService = chatService;
    }

    @Override
    public Message<?> preSend(
            Message<?> message,
            MessageChannel channel) {

        StompHeaderAccessor accessor =
                MessageHeaderAccessor.getAccessor(
                        message,
                        StompHeaderAccessor.class);

        if (accessor == null) {
            return message;
        }

        StompCommand command = accessor.getCommand();

        if (command == null) {
            return message;
        }

        Map<String, Object> attributes =
                accessor.getSessionAttributes();

        Object sessionEmail = attributes == null
                ? null
                : attributes.get("loggedInUser");

        if (command == StompCommand.CONNECT) {
            if (sessionEmail == null
                    || sessionEmail.toString().isBlank()) {
                throw new IllegalArgumentException(
                        "Login is required to use chat.");
            }

            return message;
        }

        if (command == StompCommand.SUBSCRIBE) {
            String destination = accessor.getDestination();

            if (destination == null) {
                throw new IllegalArgumentException(
                        "Invalid chat destination.");
            }

            Matcher matcher =
                    TOPIC_PATTERN.matcher(destination);

            if (matcher.matches()) {
                if (sessionEmail == null) {
                    throw new IllegalArgumentException(
                            "Login is required to use chat.");
                }

                Long conversationId =
                        Long.parseLong(matcher.group(1));

                if (!chatService.isParticipant(
                        conversationId,
                        sessionEmail.toString())) {

                    throw new IllegalArgumentException(
                            "You cannot access this conversation.");
                }
            }
        }

        if (command == StompCommand.SEND) {
            String destination = accessor.getDestination();

            if (sessionEmail == null
                    || destination == null
                    || !destination.equals("/app/chat.send")) {

                throw new IllegalArgumentException(
                        "Invalid or unauthenticated chat request.");
            }
        }

        return message;
    }
}
