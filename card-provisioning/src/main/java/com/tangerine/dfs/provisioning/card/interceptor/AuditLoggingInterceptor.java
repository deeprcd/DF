package com.tangerine.dfs.provisioning.card.interceptor;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.tangerine.dfs.provisioning.card.domain.ApiAuditLog;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.google.cloud.spring.pubsub.core.PubSubTemplate;
import org.springframework.http.HttpRequest;
import org.springframework.http.client.ClientHttpRequestExecution;
import org.springframework.http.client.ClientHttpRequestInterceptor;
import org.springframework.http.client.ClientHttpResponse;
import org.springframework.util.StreamUtils;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.UUID;

public class AuditLoggingInterceptor implements ClientHttpRequestInterceptor {

    private static final Logger log = LoggerFactory.getLogger(AuditLoggingInterceptor.class);
    private final PubSubTemplate pubSubTemplate;
    private final String serviceName;
    private final ObjectMapper objectMapper;

    public AuditLoggingInterceptor(PubSubTemplate pubSubTemplate, String serviceName, ObjectMapper objectMapper) {
        this.pubSubTemplate = pubSubTemplate;
        this.serviceName = serviceName;
        this.objectMapper = objectMapper;
    }

    @Override
    public ClientHttpResponse intercept(HttpRequest request, byte[] body, ClientHttpRequestExecution execution)
            throws IOException {
        String traceId = UUID.randomUUID().toString();
        long startTime = System.currentTimeMillis();
        String targetUrl = request.getURI().toString();
        String method = request.getMethod().name();

        ClientHttpResponse response = null;
        String errorBody = null;
        int statusCode = 0;

        try {
            response = execution.execute(request, body);
            statusCode = response.getRawStatusCode();

            if (response.getStatusCode().is4xxClientError() || response.getStatusCode().is5xxServerError()) {
                // Now using BufferingClientHttpRequestFactory, so reading body is safe-ish
                try {
                    errorBody = StreamUtils.copyToString(response.getBody(), StandardCharsets.UTF_8);
                } catch (Exception e) {
                    log.warn("Failed to read error body", e);
                }
            }
        } catch (IOException ex) {
            statusCode = 500;
            errorBody = ex.getMessage();
            throw ex;
        } finally {
            long duration = System.currentTimeMillis() - startTime;

            try {
                ApiAuditLog auditLog = new ApiAuditLog(
                        traceId,
                        serviceName,
                        targetUrl,
                        method,
                        statusCode,
                        duration,
                        errorBody,
                        LocalDateTime.now());
                String jsonLog = objectMapper.writeValueAsString(auditLog);
                pubSubTemplate.publish("system-audit-logs", jsonLog);
            } catch (Exception e) {
                log.error("Failed to publish audit log", e);
            }
        }
        return response;
    }
}
