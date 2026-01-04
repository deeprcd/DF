package com.tangerine.dfs.provisioning.account.service;

import com.tangerine.dfs.provisioning.account.domain.ChqSavCif;
import com.tangerine.dfs.provisioning.account.repository.ChqSavCifRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class AccountGeneratorService {

    private static final String RANDOM_ACCOUNT_PATH = "/random-account";

    @org.springframework.beans.factory.annotation.Value("${data.generator.url}")
    private String generatorUrl;

    @org.springframework.beans.factory.annotation.Value("${dfs.provisioning.concurrency:10}")
    private int concurrency;

    private final ChqSavCifRepository cifRepository;
    private final org.springframework.web.client.RestTemplate restTemplate;

    private java.util.concurrent.ExecutorService executorService;

    @javax.annotation.PostConstruct
    public void init() {
        this.executorService = java.util.concurrent.Executors.newFixedThreadPool(concurrency);
    }

    public void generateChqSavCif(int count) {
        log.info("Generating {} CHQ_SAV_CIF records from external service with concurrency {}...", count, concurrency);

        java.util.List<java.util.concurrent.CompletableFuture<Void>> futures = new java.util.ArrayList<>();

        for (int i = 0; i < count; i++) {
            futures.add(java.util.concurrent.CompletableFuture.runAsync(this::generateSingleAccount, executorService));
        }

        // Wait for all to complete
        java.util.concurrent.CompletableFuture.allOf(futures.toArray(new java.util.concurrent.CompletableFuture[0]))
                .join();

        log.info("Successfully processed generation request.");
    }

    @Transactional
    public void generateSingleAccount() {
        log.info("Generating single account on thread: {}", Thread.currentThread().getName());
        try {
            ChqSavCif cif = restTemplate.getForObject(generatorUrl + RANDOM_ACCOUNT_PATH, ChqSavCif.class);
            if (cif != null) {
                // Ensure ID is null so it gets inserted
                cif.setId(null);
                if (cif.getDataState() == null) {
                    cif.setDataState(com.tangerine.dfs.provisioning.account.domain.DataState.NEW);
                }
                cifRepository.save(cif);
            }
        } catch (Exception e) {
            log.error("Failed to fetch/save account data", e);
        }
    }

    @Transactional
    public void recycleAccount(Long id) {
        log.info("Recycling CHQ_SAV_CIF record with ID: {}", id);
        cifRepository.findById(id).ifPresentOrElse(cif -> {
            // Reset to NEW state
            cif.setDataState(com.tangerine.dfs.provisioning.account.domain.DataState.NEW);
            // JPA PreUpdate will update the timestamp automatically
            cifRepository.save(cif);
            log.info("Successfully recycled CHQ_SAV_CIF record: {}", id);
        }, () -> log.warn("Record not found for recycling, ID: {}", id));
    }
}
