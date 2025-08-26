package com.codemon.sulrail.chat.persistence;

import com.codemon.sulrail.chat.domain.StompSubscription;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface StompSubscriptionRepository extends CrudRepository<StompSubscription, String> {
    boolean existsByServerInstanceIdAndChatRoomId(String serverInstanceId, Long chatRoomId);
}
