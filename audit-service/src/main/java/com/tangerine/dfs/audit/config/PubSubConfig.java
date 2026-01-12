package com.tangerine.dfs.audit.config;

import com.google.cloud.spring.pubsub.PubSubAdmin;
import com.google.cloud.spring.pubsub.core.PubSubTemplate;
import com.google.cloud.spring.pubsub.integration.inbound.PubSubInboundChannelAdapter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.integration.channel.DirectChannel;
import org.springframework.messaging.MessageChannel;

@Configuration
@RequiredArgsConstructor
@Slf4j
public class PubSubConfig implements InitializingBean {

    private final PubSubAdmin pubSubAdmin;

    @Value("${dfs.pubsub.topic:system-audit-logs}")
    private String topicName;

    @Value("${dfs.pubsub.subscription:audit-service-sub}")
    private String subscriptionName;

    @Override
    public void afterPropertiesSet() {
        try {
            if (pubSubAdmin.getTopic(topicName) == null) {
                log.info("Creating Pub/Sub topic: {}", topicName);
                pubSubAdmin.createTopic(topicName);
            }

            if (pubSubAdmin.getSubscription(subscriptionName) == null) {
                log.info("Creating Pub/Sub subscription: {} for topic: {}", subscriptionName, topicName);
                pubSubAdmin.createSubscription(subscriptionName, topicName);
            }
        } catch (Exception e) {
            log.error("Error initializing Pub/Sub resources: {}", e.getMessage());
        }
    }

    @Bean
    public MessageChannel auditInputChannel() {
        return new DirectChannel();
    }

    @Bean
    public PubSubInboundChannelAdapter auditChannelAdapter(
            @Qualifier("auditInputChannel") MessageChannel inputChannel,
            PubSubTemplate pubSubTemplate) {
        PubSubInboundChannelAdapter adapter = new PubSubInboundChannelAdapter(pubSubTemplate, subscriptionName);
        adapter.setOutputChannel(inputChannel);
        return adapter;
    }
}
