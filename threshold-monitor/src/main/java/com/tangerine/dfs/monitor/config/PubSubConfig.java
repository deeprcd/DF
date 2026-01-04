package com.tangerine.dfs.monitor.config;

import com.google.cloud.spring.pubsub.PubSubAdmin;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

@Configuration
@RequiredArgsConstructor
@Slf4j
public class PubSubConfig implements InitializingBean {

    private final PubSubAdmin pubSubAdmin;

    @Value("${dfs.pubsub.topic:provisioning-requests}")
    private String topicName;

    @Override
    public void afterPropertiesSet() {
        try {
            if (pubSubAdmin.getTopic(topicName) == null) {
                log.info("Creating Pub/Sub topic: {}", topicName);
                pubSubAdmin.createTopic(topicName);
            } else {
                log.info("Pub/Sub topic {} already exists.", topicName);
            }
        } catch (Exception e) {
            log.error("Error creating Pub/Sub topic {}: {}", topicName, e.getMessage());
        }

        try {
            String recycleTopic = "recycle-requests";
            if (pubSubAdmin.getTopic(recycleTopic) == null) {
                log.info("Creating Pub/Sub topic: {}", recycleTopic);
                pubSubAdmin.createTopic(recycleTopic);
            } else {
                log.info("Pub/Sub topic {} already exists.", recycleTopic);
            }
        } catch (Exception e) {
            log.error("Error creating Pub/Sub topic recycle-requests: {}", e.getMessage());
        }
    }
}
