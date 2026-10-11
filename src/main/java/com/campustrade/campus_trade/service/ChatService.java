
package com.campustrade.campus_trade.service;

import com.campustrade.campus_trade.dto.ChatMessageResponse;
import com.campustrade.campus_trade.model.ChatConversation;
import com.campustrade.campus_trade.model.ChatMessage;
import com.campustrade.campus_trade.model.User;
import com.campustrade.campus_trade.repository.ChatConversationRepository;
import com.campustrade.campus_trade.repository.ChatMessageRepository;
import com.campustrade.campus_trade.repository.UserRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ChatService {

    private final ChatConversationRepository conversationRepository;
    private final ChatMessageRepository messageRepository;
    private final UserRepository userRepository;

    public ChatService(
            ChatConversationRepository conversationRepository,
            ChatMessageRepository messageRepository,
            UserRepository userRepository) {

        this.conversationRepository = conversationRepository;
        this.messageRepository = messageRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public ChatConversation getOrCreateConversation(
            String currentEmail,
            Long otherUserId) {

        User currentUser = getUserByEmail(currentEmail);

        User otherUser = userRepository.findById(otherUserId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "The selected user does not exist."));

        if (currentUser.getId().equals(otherUser.getId())) {
            throw new IllegalArgumentException(
                    "You cannot start a chat with yourself.");
        }

        return conversationRepository.findBetweenUsers(
                        currentUser.getId(),
                        otherUser.getId())
                .orElseGet(() ->
                        conversationRepository.save(
                                new ChatConversation(
                                        currentUser,
                                        otherUser)));
    }

    @Transactional(readOnly = true)
    public List<ChatConversation> getConversations(String email) {
        return conversationRepository.findAllForUser(
                normalizeEmail(email));
    }

    @Transactional(readOnly = true)
    public List<ChatConversation> getConversationsWithIncomingMessages(
            String email) {

        String currentEmail = normalizeEmail(email);

        return conversationRepository.findAllForUser(currentEmail)
                .stream()
                .filter(conversation ->
                        messageRepository
                                .findByConversationIdOrderBySentAtAsc(
                                        conversation.getId())
                                .stream()
                                .anyMatch(message ->
                                        message.getSender().getEmail() != null
                                                && !message.getSender()
                                                .getEmail()
                                                .equalsIgnoreCase(currentEmail)))
                .toList();
    }

    @Transactional(readOnly = true)
    public ChatConversation getConversationForUser(
            Long conversationId,
            String email) {

        return conversationRepository.findForParticipant(
                        conversationId,
                        normalizeEmail(email))
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Conversation not found or access denied."));
    }

    @Transactional(readOnly = true)
    public List<ChatMessage> getMessages(
            Long conversationId,
            String email) {

        getConversationForUser(conversationId, email);

        return messageRepository
                .findByConversationIdOrderBySentAtAsc(
                        conversationId);
    }

    @Transactional(readOnly = true)
    public boolean isParticipant(
            Long conversationId,
            String email) {

        if (conversationId == null
                || email == null
                || email.isBlank()) {
            return false;
        }

        return conversationRepository.isParticipant(
                conversationId,
                normalizeEmail(email));
    }

    @Transactional
    public ChatMessageResponse sendMessageResponse(
            Long conversationId,
            String senderEmail,
            String content) {

        if (content == null || content.isBlank()) {
            throw new IllegalArgumentException(
                    "Message cannot be empty.");
        }

        String cleanContent = content.trim();

        if (cleanContent.length() > 2000) {
            throw new IllegalArgumentException(
                    "Message cannot exceed 2000 characters.");
        }

        ChatConversation conversation =
                getConversationForUser(
                        conversationId,
                        senderEmail);

        User sender = getUserByEmail(senderEmail);

        ChatMessage message = new ChatMessage(
                conversation,
                sender,
                cleanContent);

        conversation.setUpdatedAt(LocalDateTime.now());
        conversationRepository.save(conversation);

        ChatMessage savedMessage =
                messageRepository.saveAndFlush(message);

        return ChatMessageResponse.from(savedMessage);
    }

    @Transactional(readOnly = true)
    public User getUserByEmail(String email) {

        return userRepository.findByEmail(
                        normalizeEmail(email))
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "User account was not found."));
    }

    private String normalizeEmail(String email) {

        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException(
                    "A logged-in user is required.");
        }

        return email.trim().toLowerCase();
    }
}
