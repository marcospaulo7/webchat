package com.webchat.demo.service;

import com.webchat.demo.model.ChatMessage;
import com.webchat.demo.model.ChatMessageDocument;
import com.webchat.demo.model.MessageType;
import com.webchat.demo.repository.ChatMessageRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ChatService {

    private static final int DEFAULT_HISTORY_LIMIT = 20;

    private final ChatMessageRepository chatMessageRepository;

    public void saveMessage(ChatMessage chatMessage) {
        if (chatMessage == null) {
            return;
        }

        var messageType = chatMessage.getType() != null ? chatMessage.getType() : MessageType.CHAT;

        var document = ChatMessageDocument.builder()
                .type(messageType)
                .content(chatMessage.getContent())
                .sender(chatMessage.getSender())
                .createdAt(Instant.now())
                .build();

        chatMessageRepository.save(document);
    }

    public List<ChatMessage> getRecentChatMessages(int limit) {
        int effectiveLimit = limit > 0 ? limit : DEFAULT_HISTORY_LIMIT;
        Pageable pageable = PageRequest.of(0, effectiveLimit, Sort.by(Sort.Direction.DESC, "createdAt"));

        List<ChatMessage> messages = chatMessageRepository
                .findByTypeOrderByCreatedAtDesc(MessageType.CHAT, pageable)
                .stream()
                .map(this::toChatMessage)
                .collect(Collectors.toList());

        Collections.reverse(messages);
        return messages;
    }

    private ChatMessage toChatMessage(ChatMessageDocument document) {
        Objects.requireNonNull(document, "document must not be null");
        return ChatMessage.builder()
                .type(document.getType())
                .content(document.getContent())
                .sender(document.getSender())
                .build();
    }
}
