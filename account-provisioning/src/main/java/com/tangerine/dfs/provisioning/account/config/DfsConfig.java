package com.tangerine.dfs.provisioning.account.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;
import com.google.cloud.spring.pubsub.core.PubSubTemplate;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.http.client.BufferingClientHttpRequestFactory;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.http.client.ClientHttpRequestInterceptor;
import java.util.List;
import java.util.ArrayList;
import com.tangerine.dfs.provisioning.account.interceptor.AuditLoggingInterceptor;

@Configuration
public class DfsConfig {

    @Bean
    public RestTemplate restTemplate(
            PubSubTemplate pubSubTemplate,
            ObjectMapper objectMapper) {
        RestTemplate restTemplate = new RestTemplate();

        // Enable buffering to read error bodies safely
        restTemplate.setRequestFactory(new BufferingClientHttpRequestFactory(
                new SimpleClientHttpRequestFactory()));

        // Register Audit Interceptor
        List<ClientHttpRequestInterceptor> interceptors = restTemplate.getInterceptors();
        if (interceptors == null) {
            interceptors = new ArrayList<>();
        }
        interceptors.add(new AuditLoggingInterceptor(
                pubSubTemplate, "account-provisioning", objectMapper));
        restTemplate.setInterceptors(interceptors);

        return restTemplate;
    }
}
