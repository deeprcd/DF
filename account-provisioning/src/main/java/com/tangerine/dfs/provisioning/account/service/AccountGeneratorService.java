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
public class AccountGeneratorService extends BaseProvisioningService<ChqSavCif, Long> {

    private static final String RANDOM_ACCOUNT_PATH = "/random-account";

    @org.springframework.beans.factory.annotation.Value("${data.generator.url}")
    private String generatorUrl;

    private final ChqSavCifRepository cifRepository;
    private final org.springframework.web.client.RestTemplate restTemplate;

    @Override
    @Transactional
    public ChqSavCif generateSingle() {
        log.info("Generating single account on thread: {}", Thread.currentThread().getName());
        try {
            ChqSavCif cif = restTemplate.getForObject(generatorUrl + RANDOM_ACCOUNT_PATH, ChqSavCif.class);
            if (cif != null) {
                // Ensure ID is null so it gets inserted
                cif.setId(null);
                if (cif.getDataState() == null) {
                    cif.setDataState(com.tangerine.dfs.provisioning.account.domain.DataState.NEW);
                }
                return cifRepository.save(cif);
            }
        } catch (Exception e) {
            log.error("Failed to fetch/save account data", e);
            throw new RuntimeException("Failed to generate account", e);
        }
        return null;
    }

    @Override
    @Transactional
    public void recycleRecord(Long id) {
        log.info("Recycling CHQ_SAV_CIF record with ID: {}", id);
        cifRepository.findById(id).ifPresentOrElse(cif -> {
            // Reset to NEW state
            cif.setDataState(com.tangerine.dfs.provisioning.account.domain.DataState.NEW);
            // JPA PreUpdate will update the timestamp automatically
            cifRepository.save(cif);
            log.info("Successfully recycled CHQ_SAV_CIF record: {}", id);
        }, () -> log.warn("Record not found for recycling, ID: {}", id));
    }

    @Override
    @Transactional
    public ChqSavCif consumeSingle() {
        log.info("Attempting to consume single CHQ_SAV_CIF record...");
        return cifRepository.findAndLockNextAvailable()
                .map(cif -> {
                    cif.setDataState(com.tangerine.dfs.provisioning.account.domain.DataState.IN_USE);
                    ChqSavCif saved = cifRepository.save(cif);
                    log.info("Consumed CHQ_SAV_CIF record: {}", saved.getId());
                    return saved;
                })
                .orElseThrow(() -> new RuntimeException("No NEW CHQ_SAV_CIF records available to consume"));
    }
}
