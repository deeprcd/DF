package com.tangerine.dfs.provisioning.account.config;

import com.google.cloud.spring.pubsub.PubSubAdmin;
import com.google.cloud.spring.pubsub.core.PubSubTemplate;
import com.google.cloud.spring.pubsub.integration.inbound.PubSubInboundChannelAdapter;
import com.google.pubsub.v1.SubscriptionName;
import com.google.pubsub.v1.TopicName;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.integration.annotation.ServiceActivator;
import org.springframework.integration.channel.DirectChannel;
import org.springframework.messaging.MessageChannel;

@Configuration
@RequiredArgsConstructor
@Slf4j
public class PubSubConfig implements InitializingBean {

    private final PubSubAdmin pubSubAdmin;
    private final PubSubTemplate pubSubTemplate;

    @Value("${dfs.pubsub.topic:provisioning-requests}")
    private String topicName;

    @Value("${dfs.pubsub.subscription:account-provisioning-sub}")
    private String subscriptionName;

    @Override
    public void afterPropertiesSet() {
        try {
            if (pubSubAdmin.getSubscription(subscriptionName) == null) {
                log.info("Creating Pub/Sub subscription: {} for topic: {}", subscriptionName, topicName);
                // Create topic if not exists (handled by Producer, but safe to check)
                if (pubSubAdmin.getTopic(topicName) == null) {
                    pubSubAdmin.createTopic(topicName);
                }
                pubSubAdmin.createSubscription(subscriptionName, topicName);
            } else {
                log.info("Pub/Sub subscription {} already exists.", subscriptionName);
            }
        } catch (Exception e) {
            log.error("Error creating subscription {}: {}", subscriptionName, e.getMessage());
        }

        try {
            String recycleSub = "account-recycle-sub";
            String recycleTopic = "recycle-requests";
            if (pubSubAdmin.getSubscription(recycleSub) == null) {
                log.info("Creating Pub/Sub subscription: {} for topic: {}", recycleSub, recycleTopic);
                // Ensure topic exists (Producer creates it, but resilience is good)
                if (pubSubAdmin.getTopic(recycleTopic) == null) {
                    pubSubAdmin.createTopic(recycleTopic);
                }
                pubSubAdmin.createSubscription(recycleSub, recycleTopic);
            }
        } catch (Exception e) {
            log.error("Error creating recycle subscription: {}", e.getMessage());
        }
    }

    @Bean
    public MessageChannel provisioningInputChannel() {
        return new DirectChannel();
    }

    @Bean
    public PubSubInboundChannelAdapter messageChannelAdapter(
            @Qualifier("provisioningInputChannel") MessageChannel inputChannel) {
        PubSubInboundChannelAdapter adapter = new PubSubInboundChannelAdapter(pubSubTemplate, subscriptionName);
        adapter.setOutputChannel(inputChannel);
        return adapter;
    }

    @Bean
    public MessageChannel recycleInputChannel() {
        return new DirectChannel();
    }

    @Bean
    public PubSubInboundChannelAdapter recycleChannelAdapter(
            @Qualifier("recycleInputChannel") MessageChannel inputChannel) {
        PubSubInboundChannelAdapter adapter = new PubSubInboundChannelAdapter(pubSubTemplate, "account-recycle-sub");
        adapter.setOutputChannel(inputChannel);
        return adapter;
    }
}
