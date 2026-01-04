package com.tangerine.dfs.monitor.repository;

import com.tangerine.dfs.monitor.domain.InventoryThreshold;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface InventoryThresholdRepository extends JpaRepository<InventoryThreshold, Long> {
    Optional<InventoryThreshold> findByCategory(String category);
}
