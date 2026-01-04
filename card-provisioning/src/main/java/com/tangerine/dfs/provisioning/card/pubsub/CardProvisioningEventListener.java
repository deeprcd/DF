package com.tangerine.dfs.provisioning.card.pubsub;

import com.tangerine.dfs.monitor.event.LowInventoryEvent;
import com.tangerine.dfs.provisioning.card.service.CardGeneratorService;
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
public class CardProvisioningEventListener {

    private final CardGeneratorService cardGeneratorService;
    private final ObjectMapper objectMapper;

    @ServiceActivator(inputChannel = "provisioningInputChannel")
    public void handleMessage(Message<byte[]> message) {
        String payload = new String(message.getPayload(), StandardCharsets.UTF_8);
        log.info("Received Pub/Sub message: {}", payload);

        try {
            LowInventoryEvent event = objectMapper.readValue(payload, LowInventoryEvent.class);
            if ("CC_CIF".equals(event.category())) {
                log.info("Processing CC_CIF provisioning request: {}", event);
                int countToGenerate = event.deficit() > 0 ? event.deficit() : 1;
                cardGeneratorService.generateCcCif(countToGenerate);
            } else {
                log.debug("Ignored event for category: {}", event.category());
            }
        } catch (Exception e) {
            log.error("Error processing message: {}", payload, e);
        }
    }
}
