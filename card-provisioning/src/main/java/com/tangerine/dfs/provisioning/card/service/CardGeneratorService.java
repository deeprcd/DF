package com.tangerine.dfs.provisioning.card.service;

import com.tangerine.dfs.provisioning.card.domain.CcCif;
import com.tangerine.dfs.provisioning.card.repository.CcCifRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class CardGeneratorService {

    private static final String RANDOM_CARD_PATH = "/random-card";

    @org.springframework.beans.factory.annotation.Value("${data.generator.url}")
    private String generatorUrl;

    @org.springframework.beans.factory.annotation.Value("${dfs.provisioning.concurrency:10}")
    private int concurrency;

    private final CcCifRepository cifRepository;
    private final org.springframework.web.client.RestTemplate restTemplate;

    private java.util.concurrent.ExecutorService executorService;

    @javax.annotation.PostConstruct
    public void init() {
        this.executorService = java.util.concurrent.Executors.newFixedThreadPool(concurrency);
    }

    public void generateCcCif(int count) {
        log.info("Generating {} CC_CIF records from external service with concurrency {}...", count, concurrency);

        java.util.List<java.util.concurrent.CompletableFuture<Void>> futures = new java.util.ArrayList<>();

        for (int i = 0; i < count; i++) {
            futures.add(java.util.concurrent.CompletableFuture.runAsync(this::generateSingleCard, executorService));
        }

        // Wait for all to complete
        java.util.concurrent.CompletableFuture.allOf(futures.toArray(new java.util.concurrent.CompletableFuture[0]))
                .join();

        log.info("Successfully processed generation request.");
    }

    @Transactional
    public void generateSingleCard() {
        log.info("Generating single card on thread: {}", Thread.currentThread().getName());
        try {
            CcCif cif = restTemplate.getForObject(generatorUrl + RANDOM_CARD_PATH, CcCif.class);
            if (cif != null) {
                if (cif.getDataState() == null) {
                    cif.setDataState(com.tangerine.dfs.provisioning.card.domain.DataState.NEW);
                }
                cifRepository.save(cif);
                log.info("Saved CC_CIF record from external service: {}", cif);
            }
        } catch (Exception e) {
            log.error("Failed to fetch/save card data", e);
        }
    }

    @Transactional
    public void recycleCard(Long id) {
        log.info("Recycling CC_CIF record with ID: {}", id);
        cifRepository.findById(id).ifPresentOrElse(cif -> {
            // Reset to NEW state
            cif.setDataState(com.tangerine.dfs.provisioning.card.domain.DataState.NEW);
            // JPA PreUpdate will update the timestamp automatically
            cifRepository.save(cif);
            log.info("Successfully recycled CC_CIF record: {}", id);
        }, () -> log.warn("Record not found for recycling, ID: {}", id));
    }
}
