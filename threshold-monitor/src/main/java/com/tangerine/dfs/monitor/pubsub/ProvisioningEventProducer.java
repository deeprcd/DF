package com.tangerine.dfs.monitor.pubsub;

import com.tangerine.dfs.monitor.event.LowInventoryEvent;
import com.google.cloud.spring.pubsub.core.PubSubTemplate;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProvisioningEventProducer {

    private final PubSubTemplate pubSubTemplate;

    private final com.fasterxml.jackson.databind.ObjectMapper objectMapper;

    @Value("${dfs.pubsub.topic:provisioning-requests}")
    private String topicName;

    public void publishLowInventoryEvent(LowInventoryEvent event) {
        log.info("Publishing LowInventoryEvent to Pub/Sub: {}", event);
        try {
            String payload = objectMapper.writeValueAsString(event);
            pubSubTemplate.publish(topicName, payload);
        } catch (Exception e) {
            log.error("Error serializing event: {}", event, e);
        }
    }

    public void publishDataRecycleEvent(com.tangerine.dfs.monitor.event.DataRecycleEvent event) {
        log.info("Publishing DataRecycleEvent to Pub/Sub: {}", event);
        try {
            String payload = objectMapper.writeValueAsString(event);
            pubSubTemplate.publish("recycle-requests", payload);
        } catch (Exception e) {
            log.error("Error serializing recycle event: {}", event, e);
        }
    }
}
