package com.tangerine.dfs.audit.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.tangerine.dfs.audit.domain.ApiAuditLog;
import com.tangerine.dfs.audit.repository.AuditLogRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.integration.annotation.ServiceActivator;
import org.springframework.messaging.Message;
import org.springframework.stereotype.Service;

import java.io.IOException;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuditConsumer {

    private final AuditLogRepository repository;
    private final ObjectMapper objectMapper;

    @ServiceActivator(inputChannel = "auditInputChannel")
    public void handleMessage(Message<String> message) {
        String payload = message.getPayload();
        log.debug("Received audit log: {}", payload);
        try {
            ApiAuditLog auditLog = objectMapper.readValue(payload, ApiAuditLog.class);
            // Ensure ID is null for insertion
            auditLog.setId(null); 
            repository.save(auditLog);
        } catch (IOException e) {
            log.error("Failed to parse audit log: {}", payload, e);
        } catch (Exception e) {
            log.error("Failed to save audit log: {}", payload, e);
        }
    }
}
