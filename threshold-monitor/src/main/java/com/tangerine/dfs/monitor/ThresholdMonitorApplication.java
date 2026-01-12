package com.tangerine.dfs.monitor;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
@EnableConfigurationProperties(com.tangerine.dfs.monitor.config.ThresholdMonitorProperties.class)
public class ThresholdMonitorApplication {

    public static void main(String[] args) {
        SpringApplication.run(ThresholdMonitorApplication.class, args);
    }

}
