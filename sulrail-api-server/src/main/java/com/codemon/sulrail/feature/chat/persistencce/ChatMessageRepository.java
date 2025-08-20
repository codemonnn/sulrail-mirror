package com.codemon.sulrail.feature.chat.persistencce;

import com.codemon.sulrail.feature.chat.domain.ChatMessage;
import com.codemon.sulrail.feature.chat.domain.ChatRoom;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;

@Repository
public interface ChatMessageRepository extends JpaRepository<ChatMessage, Long> {
    @Query("""
        SELECT m
        FROM ChatMessage m
        JOIN FETCH m.sender
        WHERE m.chatRoom = :room AND m.sentAt < :cursor AND m.sentAt >= :joinedAt
        ORDER BY m.sentAt DESC""")
    Slice<ChatMessage> findAllBySentAtBeforeOrderBySentAtDesc(ChatRoom room, LocalDateTime cursor, LocalDateTime joinedAt, Pageable pageable);
}
