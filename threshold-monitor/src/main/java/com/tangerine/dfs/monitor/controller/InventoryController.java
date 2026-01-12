package com.tangerine.dfs.monitor.controller;

import com.tangerine.dfs.monitor.domain.InventoryStatus;
import com.tangerine.dfs.monitor.service.InventoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/inventory")
@RequiredArgsConstructor
@CrossOrigin(origins = "*") // Allow access from UI
public class InventoryController {

    private final InventoryService inventoryService;

    @GetMapping
    public List<InventoryStatus> getInventoryStats() {
        return inventoryService.getInventoryStats();
    }
}
