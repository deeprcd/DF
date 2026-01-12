package com.tangerine.dfs.audit.domain;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Entity
@Table(name = "api_audit_logs", schema = "dev")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ApiAuditLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String traceId;
    private String serviceName;
    private String targetUrl;
    private String method;
    private Integer statusCode;
    private Long durationMs;

    @Column(columnDefinition = "TEXT")
    private String errorBody;

    private LocalDateTime createdAt;
}
