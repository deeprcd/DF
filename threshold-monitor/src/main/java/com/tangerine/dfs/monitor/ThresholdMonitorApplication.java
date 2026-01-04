package com.tangerine.dfs.monitor;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class ThresholdMonitorApplication {

    public static void main(String[] args) {
        SpringApplication.run(ThresholdMonitorApplication.class, args);
    }

}
