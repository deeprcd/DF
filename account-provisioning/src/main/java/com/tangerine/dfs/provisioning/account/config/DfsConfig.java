package com.tangerine.dfs.provisioning.account.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

@Configuration
public class DfsConfig {

    @Bean
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }
}
