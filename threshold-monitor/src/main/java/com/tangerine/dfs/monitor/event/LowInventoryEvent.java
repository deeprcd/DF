package com.tangerine.dfs.monitor.event;

public record LowInventoryEvent(String category, int currentCount, int threshold, int deficit) {
}
