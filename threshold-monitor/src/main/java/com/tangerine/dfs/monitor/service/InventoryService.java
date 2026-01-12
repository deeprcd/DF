package com.tangerine.dfs.monitor.service;

import com.tangerine.dfs.monitor.config.ThresholdMonitorProperties;
import com.tangerine.dfs.monitor.event.LowInventoryEvent;
import com.tangerine.dfs.monitor.pubsub.ProvisioningEventProducer;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
@RequiredArgsConstructor
@Slf4j
public class InventoryService {

    private final org.springframework.jdbc.core.JdbcTemplate jdbcTemplate;
    private final ProvisioningEventProducer eventProducer;
    private final com.tangerine.dfs.monitor.repository.InventoryThresholdRepository thresholdRepository;
    private final ThresholdMonitorProperties properties;

    private final Map<String, LocalDateTime> lastTriggered = new ConcurrentHashMap<>();
    private final Map<String, Integer> previousCounts = new ConcurrentHashMap<>();

    @Scheduled(fixedRateString = "${monitor.scan-rate:30000}")
    public void scanInventory() {
        log.info("Scanning inventory levels...");

        properties.getProfiles().forEach(this::checkInventory);
    }

    private void checkInventory(String profileName, String tableName) {
        try {
            Integer count = getCountForTable(tableName);
            Integer previousCount = previousCounts.getOrDefault(profileName, -1);
            previousCounts.put(profileName, count);

            if (isInventoryIncreasing(count, previousCount, profileName)) {
                return;
            }

            if (isInCooldown(profileName)) {
                return;
            }

            // Fetch threshold from DB, default to 50
            int threshold = thresholdRepository.findByCategory(profileName)
                    .map(com.tangerine.dfs.monitor.domain.InventoryThreshold::getThresholdCount)
                    .orElse(50);

            if (count < threshold) {
                handleLowInventory(profileName, count, threshold);
            } else {
                log.info("Inventory OK for category: {}. Current: {}, Threshold: {}", profileName, count, threshold);
            }

        } catch (Exception e) {
            log.error("Error checking inventory for {}: {}", profileName, e.getMessage());
        }
    }

    private Integer getCountForTable(String tableName) {
        Integer count = jdbcTemplate
                .queryForObject("SELECT count(*) FROM " + tableName + " WHERE data_state = 'NEW'", Integer.class);
        return count != null ? count : 0;
    }

    private boolean isInventoryIncreasing(int count, int previousCount, String profileName) {
        if (count > previousCount && previousCount != -1) {
            log.info(
                    "Velocity Check: Inventory for {} is increasing ({} -> {}). Provisioning active. Skipping trigger.",
                    profileName, previousCount, count);
            return true;
        }
        return false;
    }

    private boolean isInCooldown(String profileName) {
        LocalDateTime lastRun = lastTriggered.get(profileName);
        if (lastRun != null && lastRun.plusSeconds(properties.getCooldownSeconds()).isAfter(LocalDateTime.now())) {
            log.debug("Skipping check for {} due to cooldown. Last triggered: {}", profileName, lastRun);
            return true;
        }
        return false;
    }

    private void handleLowInventory(String profileName, int count, int threshold) {
        int totalDeficit = threshold - count;
        log.info("Low inventory for {}: count={}, threshold={}, totalDeficit={}", profileName, count, threshold,
                totalDeficit);

        int batchSize = properties.getBatchSize();
        int remainingDeficit = totalDeficit;

        while (remainingDeficit > 0) {
            int currentBatch = Math.min(batchSize, remainingDeficit);
            eventProducer.publishLowInventoryEvent(
                    new LowInventoryEvent(profileName, count, threshold, currentBatch));
            remainingDeficit -= currentBatch;
        }
        log.info("published all the events for category: {}", profileName);

        lastTriggered.put(profileName, LocalDateTime.now());
    }

    public java.util.List<com.tangerine.dfs.monitor.domain.InventoryStatus> getInventoryStats() {
        java.util.List<com.tangerine.dfs.monitor.domain.InventoryStatus> stats = new java.util.ArrayList<>();

        properties.getProfiles().forEach((category, tableName) -> {
            try {
                int count = getCountForTable(tableName);

                int threshold = thresholdRepository.findByCategory(category)
                        .map(com.tangerine.dfs.monitor.domain.InventoryThreshold::getThresholdCount)
                        .orElse(50);

                String status = (count < threshold) ? "LOW" : "OK";
                stats.add(new com.tangerine.dfs.monitor.domain.InventoryStatus(category, count, threshold, status));
            } catch (Exception e) {
                log.error("Failed to get stats for {}", category, e);
                stats.add(new com.tangerine.dfs.monitor.domain.InventoryStatus(category, -1, -1, "ERROR"));
            }
        });

        return stats;
    }
}
