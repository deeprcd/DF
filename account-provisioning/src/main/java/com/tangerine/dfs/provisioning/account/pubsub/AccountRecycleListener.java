package com.tangerine.dfs.provisioning.account.pubsub;

import com.tangerine.dfs.monitor.event.DataRecycleEvent;
import com.tangerine.dfs.provisioning.account.service.AccountGeneratorService;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.integration.annotation.ServiceActivator;
import org.springframework.messaging.Message;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;

@Service
@RequiredArgsConstructor
@Slf4j
public class AccountRecycleListener {

    private final AccountGeneratorService accountGeneratorService;
    private final ObjectMapper objectMapper;

    @ServiceActivator(inputChannel = "recycleInputChannel")
    public void handleRecycleMessage(Message<byte[]> message) {
        String payload = new String(message.getPayload(), StandardCharsets.UTF_8);
        log.debug("Received Recycle message: {}", payload);

        try {
            DataRecycleEvent event = objectMapper.readValue(payload, DataRecycleEvent.class);
            if ("CHQ_SAV_CIF".equals(event.category())) {
                log.info("Recycling CHQ_SAV_CIF record ID: {}", event.id());
                accountGeneratorService.recycleAccount(event.id());
            } else {
                log.debug("Ignored recycle event for category: {}", event.category());
            }
        } catch (Exception e) {
            log.error("Error processing recycle message: {}", payload, e);
        }
    }
}
