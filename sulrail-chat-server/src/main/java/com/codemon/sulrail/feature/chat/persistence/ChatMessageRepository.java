package com.codemon.sulrail.feature.chat.persistence;

import com.codemon.sulrail.feature.chat.domain.ChatMessage;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface ChatMessageRepository extends MongoRepository<ChatMessage, Long> {

}
