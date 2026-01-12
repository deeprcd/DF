package com.tangerine.dfs.audit.controller;

import com.tangerine.dfs.audit.domain.ApiAuditLog;
import com.tangerine.dfs.audit.repository.AuditLogRepository;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/audit-logs")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class AuditController {

    private final AuditLogRepository repository;

    @GetMapping
    public List<ApiAuditLog> getRecentLogs(@RequestParam(defaultValue = "30") int limit) {
        return repository.findAll(
                PageRequest.of(0, limit, Sort.by(Sort.Direction.DESC, "createdAt"))).getContent();
    }

    private final ObjectMapper objectMapper;

    @GetMapping("/dashboard")
    public List<Map<String, Object>> getDashboardStats() {
        return repository.findUrlHealthStats().stream()
                .map(row -> {
                    String url = (String) row[0];
                    String statsJson = (String) row[1];

                    List<Map<String, Object>> requests = new ArrayList<>();
                    try {
                        requests = objectMapper.readValue(statsJson, new TypeReference<List<Map<String, Object>>>() {
                        });
                    } catch (Exception e) {
                        // Log error and return empty list or handle gracefully
                        e.printStackTrace();
                    }

                    Map<String, Object> map = new HashMap<>();
                    map.put("targetUrl", url);
                    map.put("requests", requests);
                    return map;
                })
                .collect(Collectors.toList());
    }
}
