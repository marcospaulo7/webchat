package com.webchat.demo.listener;

import com.webchat.demo.model.ChatMessage;
import com.webchat.demo.model.MessageType;
import com.webchat.demo.model.PresenceAction;
import com.webchat.demo.model.PresenceUpdate;
import com.webchat.demo.service.ChatService;
import com.webchat.demo.service.OnlineUserRegistry;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.messaging.simp.SimpMessageSendingOperations;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.messaging.SessionConnectedEvent;
import org.springframework.web.socket.messaging.SessionDisconnectEvent;

@Component
@Slf4j
@RequiredArgsConstructor
public class WebSocketEventListener {

    private final SimpMessageSendingOperations messagingTemplate;
    private final OnlineUserRegistry onlineUserRegistry;
    private final ChatService chatService;

    @EventListener
    public void handleWebSocketConnectListener(SessionConnectedEvent event) {
        log.info("Received a new web socket connection");
    }

    @EventListener
    public void handleWebSocketDisconnectListener(SessionDisconnectEvent event) {
        StompHeaderAccessor headerAccessor = StompHeaderAccessor.wrap(event.getMessage());
        String username = (String) headerAccessor.getSessionAttributes().get("username");

        if (username != null) {
            log.info("user disconnected: {}", username);

            onlineUserRegistry.remove(username);

            var chatMessage = ChatMessage.builder()
                    .type(MessageType.LEAVE)
                    .sender(username)
                    .build();

            chatService.saveMessage(chatMessage);

            messagingTemplate.convertAndSend("/topic/public", chatMessage);
            broadcastPresence(PresenceAction.LEAVE, username);
        }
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
