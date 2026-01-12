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
public class CardGeneratorService extends BaseProvisioningService<CcCif, Long> {

    private static final String RANDOM_CARD_PATH = "/random-card";

    @org.springframework.beans.factory.annotation.Value("${data.generator.url}")
    private String generatorUrl;

    private final CcCifRepository cifRepository;
    private final org.springframework.web.client.RestTemplate restTemplate;

    @Override
    @Transactional
    public CcCif generateSingle() {
        log.info("Generating single card on thread: {}", Thread.currentThread().getName());
        try {
            CcCif cif = restTemplate.getForObject(generatorUrl + RANDOM_CARD_PATH, CcCif.class);
            if (cif != null) {
                if (cif.getDataState() == null) {
                    cif.setDataState(com.tangerine.dfs.provisioning.card.domain.DataState.NEW);
                }
                CcCif saved = cifRepository.save(cif);
                log.info("Saved CC_CIF record from external service: {}", saved);
                return saved;
            }
        } catch (Exception e) {
            log.error("Failed to fetch/save card data", e);
            throw new RuntimeException("Failed to generate card", e);
        }
        return null;
    }

    @Override
    @Transactional
    public void recycleRecord(Long id) {
        log.info("Deleting stale CC_CIF record with ID: {}", id);
        if (cifRepository.existsById(id)) {
            cifRepository.deleteById(id);
            log.info("Successfully deleted CC_CIF record: {}", id);
        } else {
            log.warn("Record not found for deletion, ID: {}", id);
        }
    }

    @Override
    @Transactional
    public CcCif consumeSingle() {
        log.info("Attempting to consume single CC_CIF record...");
        return cifRepository.findAndLockNextAvailable()
                .map(cif -> {
                    cif.setDataState(com.tangerine.dfs.provisioning.card.domain.DataState.IN_USE);
                    CcCif saved = cifRepository.save(cif);
                    log.info("Consumed CC_CIF record: {}", saved.getId());
                    return saved;
                })
                .orElseThrow(() -> new RuntimeException("No NEW CC_CIF records available to consume"));
    }
}
