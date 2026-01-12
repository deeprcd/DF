package com.tangerine.dfs.provisioning.card.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

@Configuration
public class DfsConfig {

    @Bean
    public org.springframework.web.client.RestTemplate restTemplate(
            com.google.cloud.spring.pubsub.core.PubSubTemplate pubSubTemplate,
            com.fasterxml.jackson.databind.ObjectMapper objectMapper) {
        org.springframework.web.client.RestTemplate restTemplate = new org.springframework.web.client.RestTemplate();

        // Enable buffering to read error bodies safely
        restTemplate.setRequestFactory(new org.springframework.http.client.BufferingClientHttpRequestFactory(
                new org.springframework.http.client.SimpleClientHttpRequestFactory()));

        // Register Audit Interceptor
        java.util.List<org.springframework.http.client.ClientHttpRequestInterceptor> interceptors = restTemplate
                .getInterceptors();
        if (interceptors == null) {
            interceptors = new java.util.ArrayList<>();
        }
        interceptors.add(new com.tangerine.dfs.provisioning.card.interceptor.AuditLoggingInterceptor(
                pubSubTemplate, "card-provisioning", objectMapper));
        restTemplate.setInterceptors(interceptors);

        return restTemplate;
    }
}
