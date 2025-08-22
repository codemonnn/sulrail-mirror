package com.codemon.sulrail.feature.chat.persistence;

import com.codemon.sulrail.feature.chat.domain.ChatRoom;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ChatRoomRepository extends CrudRepository<ChatRoom, Long> {
}
