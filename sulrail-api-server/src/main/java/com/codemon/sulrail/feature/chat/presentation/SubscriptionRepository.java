package com.codemon.sulrail.feature.chat.presentation;

import com.codemon.sulrail.feature.chat.domain.Subscription;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SubscriptionRepository extends CrudRepository<Subscription, String> {
}
