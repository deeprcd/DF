package com.tangerine.dfs.provisioning.account.domain;

import java.time.LocalDateTime;

public record ApiAuditLog(
        String traceId,
        String serviceName,
        String targetUrl,
        String method,
        int statusCode,
        long durationMs,
        String errorBody,
        LocalDateTime createdAt) {
}
