package com.dailyflow.boot.integration;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface IntegrationCredentialRepository extends JpaRepository<IntegrationCredentialEntity, String> {

    Optional<IntegrationCredentialEntity> findBySessionIdAndProvider(String sessionId, String provider);
}
