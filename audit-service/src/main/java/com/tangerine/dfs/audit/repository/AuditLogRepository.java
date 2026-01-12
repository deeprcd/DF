package com.tangerine.dfs.audit.repository;

import com.tangerine.dfs.audit.domain.ApiAuditLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AuditLogRepository extends JpaRepository<ApiAuditLog, Long> {

    @org.springframework.data.jpa.repository.Query(value = """
            SELECT target_url,
                   CAST(json_agg(json_build_object(
                       'statusCode', status_code,
                       'timestamp', created_at,
                       'errorBody', error_body
                   ) ORDER BY created_at DESC) AS TEXT) as stats
            FROM (
                SELECT target_url, status_code, created_at, error_body
                FROM (
                    SELECT target_url, status_code, created_at, error_body,
                           ROW_NUMBER() OVER (PARTITION BY target_url ORDER BY created_at DESC) as rn
                    FROM dev.api_audit_logs
                    WHERE created_at > NOW() - INTERVAL '24 HOURS'
                ) t
                WHERE rn <= 16
            ) t2
            GROUP BY target_url
            """, nativeQuery = true)
    java.util.List<Object[]> findUrlHealthStats();
}
