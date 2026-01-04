package com.tangerine.dfs.provisioning.account.pubsub;

import com.tangerine.dfs.monitor.event.LowInventoryEvent;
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
public class AccountProvisioningEventListener {

    private final AccountGeneratorService accountGeneratorService;
    private final ObjectMapper objectMapper;

    @ServiceActivator(inputChannel = "provisioningInputChannel")
    public void handleMessage(Message<byte[]> message) {
        String payload = new String(message.getPayload(), StandardCharsets.UTF_8);
        log.info("Received Pub/Sub message: {}", payload);

        try {
            LowInventoryEvent event = objectMapper.readValue(payload, LowInventoryEvent.class);
            if ("CHQ_SAV_CIF".equals(event.category())) {
                int amountToCreate = Math.max(1, event.deficit());
                log.info("Processing CHQ_SAV_CIF provisioning request: {}, creating {} records", event, amountToCreate);
                accountGeneratorService.generateChqSavCif(amountToCreate);
            } else {
                log.debug("Ignored event for category: {}", event.category());
            }
        } catch (Exception e) {
            log.error("Error processing message: {}", payload, e);
        }
    }
}
