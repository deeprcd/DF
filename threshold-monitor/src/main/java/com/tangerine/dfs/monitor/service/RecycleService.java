package com.tangerine.dfs.monitor.service;

import com.tangerine.dfs.monitor.event.DataRecycleEvent;
import com.tangerine.dfs.monitor.pubsub.ProvisioningEventProducer;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class RecycleService {

    private final JdbcTemplate jdbcTemplate;
    private final ProvisioningEventProducer eventProducer;

    @Scheduled(fixedRate = 5000)
    public void scanForStaleData() {
        log.debug("Scanning for stale data to recycle...");

        checkStaleData("CHQ_SAV_CIF", "chq_sav_cif");
        checkStaleData("CC_CIF", "cc_cif");
    }

    private void checkStaleData(String profileName, String tableName) {
        try {
            // Find IDs of records that are IN_USE and older than 10 minutes
            // Updated Logic: We want updated_date_time < (NOW - 10 mins)
            String sql = "SELECT id FROM " + tableName
                    + " WHERE data_state = 'IN_USE' AND updated_date_time < NOW() - INTERVAL '10 minutes' LIMIT 1000";

            List<Long> staleIds = jdbcTemplate.query(sql, (rs, rowNum) -> rs.getLong("id"));

            for (Long id : staleIds) {
                log.info("Found stale record in {}: ID={}, triggering recycle.", tableName, id);
                eventProducer.publishDataRecycleEvent(new DataRecycleEvent(profileName, id));
            }
        } catch (Exception e) {
            log.error("Error checking stale data for {}: {}", profileName, e.getMessage());
        }
    }
}
