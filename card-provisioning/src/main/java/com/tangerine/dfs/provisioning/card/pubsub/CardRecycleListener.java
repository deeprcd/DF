package com.tangerine.dfs.provisioning.card.pubsub;

import com.tangerine.dfs.monitor.event.DataRecycleEvent;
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
public class CardRecycleListener {

    private final CardGeneratorService cardGeneratorService;
    private final ObjectMapper objectMapper;

    @ServiceActivator(inputChannel = "recycleInputChannel")
    public void handleRecycleMessage(Message<byte[]> message) {
        String payload = new String(message.getPayload(), StandardCharsets.UTF_8);
        log.debug("Received Recycle message: {}", payload);

        try {
            DataRecycleEvent event = objectMapper.readValue(payload, DataRecycleEvent.class);
            if ("CC_CIF".equals(event.category())) {
                log.info("Deleting stale CC_CIF record ID: {}", event.id());
                cardGeneratorService.recycleRecord(event.id());
            } else {
                log.debug("Ignored recycle event for category: {}", event.category());
            }
        } catch (Exception e) {
            log.error("Error processing recycle message: {}", payload, e);
        }
    }
}
