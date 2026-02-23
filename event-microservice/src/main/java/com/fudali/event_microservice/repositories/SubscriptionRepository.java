package com.fudali.event_microservice.repositories;

import com.fudali.event_microservice.entities.Subscription;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SubscriptionRepository extends JpaRepository<Subscription, Long> {
}
