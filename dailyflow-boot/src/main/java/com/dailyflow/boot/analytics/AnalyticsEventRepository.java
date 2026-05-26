package com.dailyflow.boot.analytics;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AnalyticsEventRepository extends JpaRepository<AnalyticsEventEntity, String> {

    List<AnalyticsEventEntity> findByEventOrderByCreatedAtDesc(String event, Pageable pageable);
}
