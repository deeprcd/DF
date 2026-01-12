package com.tangerine.dfs.monitor.domain;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class InventoryStatus {
    private String category;
    private int currentCount;
    private int threshold;
    private String status; // "OK" or "LOW"
}
