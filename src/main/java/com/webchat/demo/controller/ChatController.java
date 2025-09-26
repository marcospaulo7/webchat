package com.webchat.demo.controller;

import com.webchat.demo.dto.ChatHistoryRequest;
import com.webchat.demo.dto.ChatHistoryResponse;
import com.webchat.demo.model.ChatMessage;
import com.webchat.demo.model.PresenceAction;
import com.webchat.demo.model.PresenceUpdate;
import com.webchat.demo.service.ChatService;
import com.webchat.demo.service.OnlineUserRegistry;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.MessageHeaders;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessageHeaderAccessor;
import org.springframework.messaging.simp.SimpMessageSendingOperations;
import org.springframework.messaging.simp.SimpMessageType;
import org.springframework.stereotype.Controller;

import java.util.Objects;

@Controller
@RequiredArgsConstructor
public class ChatController {

    private final ChatService chatService;
    private final OnlineUserRegistry onlineUserRegistry;
    private final SimpMessageSendingOperations messagingTemplate;

    @MessageMapping("/chat.send")
    public void sendMessage(@Payload ChatMessage chatMessage) {
        chatService.saveMessage(chatMessage);
        messagingTemplate.convertAndSend("/topic/public", chatMessage);
    }

    @MessageMapping("/chat.register")
    public void addUser(@Payload ChatMessage chatMessage, SimpMessageHeaderAccessor headerAccessor) {
        Objects.requireNonNull(headerAccessor.getSessionAttributes()).put("username", chatMessage.getSender());
        onlineUserRegistry.add(chatMessage.getSender());
        chatService.saveMessage(chatMessage);

        messagingTemplate.convertAndSend("/topic/public", chatMessage);
        broadcastPresence(PresenceAction.JOIN, chatMessage.getSender());
    }

    @MessageMapping("/chat.history")
    public void handlerMessages(@Payload ChatHistoryRequest request, SimpMessageHeaderAccessor headerAccessor) {
        int limit = request != null ? request.getLimit() : 0;
        var history = chatService.getRecentChatMessages(limit);
        var response = new ChatHistoryResponse(history);

        var sessionId = headerAccessor.getSessionId();
        messagingTemplate.convertAndSendToUser(sessionId, "/queue/history", response, createHeaders(sessionId));
    }

    private MessageHeaders createHeaders(String sessionId) {
        var accessor = SimpMessageHeaderAccessor.create(SimpMessageType.MESSAGE);
        accessor.setSessionId(sessionId);
        accessor.setLeaveMutable(true);
        return accessor.getMessageHeaders();
    }

    private void broadcastPresence(PresenceAction action, String username) {
        var update = PresenceUpdate.builder()
                .action(action)
                .username(username)
                .onlineUsers(onlineUserRegistry.snapshot())
                .build();

        messagingTemplate.convertAndSend("/topic/presence", update);
    }
}
