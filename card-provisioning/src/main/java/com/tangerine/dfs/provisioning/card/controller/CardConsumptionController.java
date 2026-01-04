package com.tangerine.dfs.provisioning.card.controller;

import com.tangerine.dfs.provisioning.card.domain.CcCif;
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
public class CardConsumptionController {

    private final com.tangerine.dfs.provisioning.card.service.CardConsumptionService consumptionService;

    @PostMapping("/cc")
    public ResponseEntity<CcCif> consumeCard() {
        log.info("Received request to consume CC_CIF record");

        Optional<CcCif> consumedRecord = consumptionService.consumeNextAvailableCard();

        if (consumedRecord.isPresent()) {
            log.info("Consumed CC_CIF record: {}", consumedRecord.get().getId());
            return ResponseEntity.ok(consumedRecord.get());
        } else {
            log.warn("No NEW CC_CIF records found");
            return ResponseEntity.notFound().build();
        }
    }
}
