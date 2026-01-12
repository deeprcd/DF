package com.tangerine.dfs.monitor.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.util.Map;

@Data
@Configuration
@ConfigurationProperties(prefix = "monitor")
public class ThresholdMonitorProperties {

    /**
     * Rate at which inventory is scanned in milliseconds.
     */
    private long scanRate = 30000;

    /**
     * Seconds to wait before re-triggering for the same profile.
     */
    private long cooldownSeconds = 10;

    /**
     * Number of items to provision in a single batch event.
     */
    private int batchSize = 10;

    /**
     * Map of Profile Name to Database Table Name.
     * Example: CHQ_SAV_CIF -> dev.chq_sav_cif
     */
    private Map<String, String> profiles;
}
