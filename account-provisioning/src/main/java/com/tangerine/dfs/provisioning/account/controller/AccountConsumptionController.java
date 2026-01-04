package com.tangerine.dfs.provisioning.account.controller;

import com.tangerine.dfs.provisioning.account.domain.ChqSavCif;
import com.tangerine.dfs.provisioning.account.domain.DataState;
import com.tangerine.dfs.provisioning.account.repository.ChqSavCifRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Optional;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
@Slf4j
public class AccountConsumptionController {

    private final com.tangerine.dfs.provisioning.account.service.AccountConsumptionService consumptionService;

    @PostMapping("/chq-sav")
    public ResponseEntity<ChqSavCif> consumeAccount() {
        log.info("Received request to consume CHQ_SAV_CIF record");

        Optional<ChqSavCif> consumedRecord = consumptionService.consumeNextAvailableAccount();

        if (consumedRecord.isPresent()) {
            log.info("Consumed CHQ_SAV_CIF record: {}", consumedRecord.get().getId());
            return ResponseEntity.ok(consumedRecord.get());
        } else {
            log.warn("No NEW CHQ_SAV_CIF records found");
            return ResponseEntity.notFound().build();
        }
    }
}
