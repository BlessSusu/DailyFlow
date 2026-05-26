package com.dailyflow.boot.integration;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@Service
public class CredentialStore {

    private final IntegrationCredentialRepository repository;
    private final ObjectMapper objectMapper;

    public CredentialStore(IntegrationCredentialRepository repository, ObjectMapper objectMapper) {
        this.repository = repository;
        this.objectMapper = objectMapper;
    }

    public void save(String sessionId, String provider, Map<String, String> credentials) {
        IntegrationCredentialEntity entity = repository.findBySessionIdAndProvider(sessionId, provider)
                .orElseGet(IntegrationCredentialEntity::new);
        if (entity.getId() == null) {
            entity.setId(UUID.randomUUID().toString());
            entity.setCreatedAt(Instant.now());
        }
        entity.setSessionId(sessionId);
        entity.setProvider(provider);
        try {
            entity.setCredentialJson(objectMapper.writeValueAsString(credentials));
        } catch (JsonProcessingException e) {
            throw new IllegalStateException(e);
        }
        repository.save(entity);
    }

    @SuppressWarnings("unchecked")
    public Optional<Map<String, String>> get(String sessionId, String provider) {
        return repository.findBySessionIdAndProvider(sessionId, provider)
                .map(entity -> {
                    try {
                        return objectMapper.readValue(entity.getCredentialJson(), Map.class);
                    } catch (JsonProcessingException e) {
                        return Map.<String, String>of();
                    }
                });
    }
}
