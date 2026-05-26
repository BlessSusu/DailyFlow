package com.dailyflow.boot.history;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface GenerationHistoryRepository extends JpaRepository<GenerationHistoryEntity, String> {

    List<GenerationHistoryEntity> findBySessionIdOrderByCreatedAtDesc(String sessionId, Pageable pageable);

    Optional<GenerationHistoryEntity> findByIdAndSessionId(String id, String sessionId);
}
