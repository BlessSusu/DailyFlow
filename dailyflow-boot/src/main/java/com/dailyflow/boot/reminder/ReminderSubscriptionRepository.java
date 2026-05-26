package com.dailyflow.boot.reminder;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ReminderSubscriptionRepository extends JpaRepository<ReminderSubscriptionEntity, String> {

    List<ReminderSubscriptionEntity> findByEnabledTrue();
}
