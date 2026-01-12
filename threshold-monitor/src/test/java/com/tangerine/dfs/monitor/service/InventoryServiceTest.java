package com.tangerine.dfs.monitor.service;

import com.tangerine.dfs.monitor.domain.InventoryThreshold;
import com.tangerine.dfs.monitor.pubsub.ProvisioningEventProducer;
import com.tangerine.dfs.monitor.repository.InventoryThresholdRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.Optional;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class InventoryServiceTest {

        @Mock
        private JdbcTemplate jdbcTemplate;

        @Mock
        private ProvisioningEventProducer eventProducer;

        @Mock
        private InventoryThresholdRepository thresholdRepository;

        @InjectMocks
        private InventoryService inventoryService;

        @Test
        void testScanInventory_LowInventory() {
                // Arrange
                String category = "CHQ_SAV_CIF";
                int currentCount = 10;
                int threshold = 50;

                when(jdbcTemplate.queryForObject(contains("SELECT count(*)"), eq(Integer.class)))
                                .thenReturn(currentCount);

                InventoryThreshold t = new InventoryThreshold();
                t.setCategory(category);
                t.setThresholdCount(threshold);
                when(thresholdRepository.findByCategory(category)).thenReturn(Optional.of(t));
                when(thresholdRepository.findByCategory("CC_CIF")).thenReturn(Optional.empty());

                // Act
                inventoryService.scanInventory();

                // Assert
                // Expect event for CHQ_SAV_CIF
                // Expect event for CHQ_SAV_CIF - 4 batches of 10 (Deficit 40 / 10 = 4)
                verify(eventProducer, times(4))
                                .publishLowInventoryEvent(argThat(event -> event.category().equals(category)
                                                && event.currentCount() == currentCount
                                                && event.threshold() == threshold));
        }

        @Test
        void testScanInventory_InventoryOK() {
                // Arrange
                String category = "CHQ_SAV_CIF";
                int currentCount = 60;
                int threshold = 50;

                when(jdbcTemplate.queryForObject(contains("SELECT count(*)"), eq(Integer.class)))
                                .thenReturn(currentCount);

                InventoryThreshold t = new InventoryThreshold();
                t.setCategory(category);
                t.setThresholdCount(threshold);
                when(thresholdRepository.findByCategory(anyString())).thenReturn(Optional.of(t));

                // Act
                inventoryService.scanInventory();

                // Assert
                verify(eventProducer, never()).publishLowInventoryEvent(any());
        }
}
