package com.tangerine.dfs.monitor.service;

import com.tangerine.dfs.monitor.event.LowInventoryEvent;
import com.tangerine.dfs.monitor.pubsub.ProvisioningEventProducer;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class InventoryService {

    private final org.springframework.jdbc.core.JdbcTemplate jdbcTemplate;
    private final ProvisioningEventProducer eventProducer;
    private final com.tangerine.dfs.monitor.repository.InventoryThresholdRepository thresholdRepository;

    @Scheduled(fixedRateString = "${monitor.inventory.scan-rate:30000}")
    public void scanInventory() {
        log.info("Scanning inventory levels...");

        checkInventory("CHQ_SAV_CIF", "chq_sav_cif");
        checkInventory("CC_CIF", "cc_cif");
    }

    private void checkInventory(String profileName, String tableName) {
        try {
            Integer count = jdbcTemplate
                    .queryForObject("SELECT count(*) FROM " + tableName + " WHERE data_state = 'NEW'", Integer.class);

            // Fetch threshold from DB, default to 50
            int threshold = thresholdRepository.findByCategory(profileName)
                    .map(com.tangerine.dfs.monitor.domain.InventoryThreshold::getThresholdCount)
                    .orElse(50);

            if (count != null && count < threshold) {
                int deficit = threshold - count;
                log.info("Low inventory for {}: count={}, threshold={}, deficit={}", profileName, count, threshold,
                        deficit);
                eventProducer.publishLowInventoryEvent(new LowInventoryEvent(profileName, count, threshold, deficit));
            } else {
                log.info("Inventory OK for category: {}. Current: {}, Threshold: {}", profileName, count, threshold);
            }
        } catch (Exception e) {
            log.error("Error checking inventory for {}: {}", profileName, e.getMessage());
        }
    }
}
