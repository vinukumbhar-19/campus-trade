package com.campustrade.campus_trade.dto;

import com.campustrade.campus_trade.model.ChatMessage;

import java.time.LocalDateTime;

public class ChatMessageResponse {

    private Long id;
    private Long conversationId;
    private String senderEmail;
    private String senderName;
    private String content;
    private LocalDateTime sentAt;

    public ChatMessageResponse() {
    }

    public static ChatMessageResponse from(ChatMessage message) {
        ChatMessageResponse response = new ChatMessageResponse();

        response.setId(message.getId());
        response.setConversationId(
                message.getConversation().getId());
        response.setSenderEmail(
                message.getSender().getEmail());
        response.setSenderName(
                message.getSender().getName());
        response.setContent(message.getContent());
        response.setSentAt(message.getSentAt());

        return response;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getConversationId() {
        return conversationId;
    }

    public void setConversationId(Long conversationId) {
        this.conversationId = conversationId;
    }

    public String getSenderEmail() {
        return senderEmail;
    }

    public void setSenderEmail(String senderEmail) {
        this.senderEmail = senderEmail;
    }

    public String getSenderName() {
        return senderName;
    }

    public void setSenderName(String senderName) {
        this.senderName = senderName;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public LocalDateTime getSentAt() {
        return sentAt;
    }

    public void setSentAt(LocalDateTime sentAt) {
        this.sentAt = sentAt;
    }
}
