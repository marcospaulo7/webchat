package com.webchat.demo.repository;

import com.webchat.demo.model.ChatMessageDocument;
import com.webchat.demo.model.MessageType;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface ChatMessageRepository extends MongoRepository<ChatMessageDocument, String> {

    List<ChatMessageDocument> findByTypeOrderByCreatedAtDesc(MessageType type, Pageable pageable);
}
