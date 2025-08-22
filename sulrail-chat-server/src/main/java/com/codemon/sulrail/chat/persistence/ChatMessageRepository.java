package com.codemon.sulrail.chat.persistence;

import com.codemon.sulrail.chat.domain.ChatMessage;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface ChatMessageRepository extends MongoRepository<ChatMessage, Long> {

}
