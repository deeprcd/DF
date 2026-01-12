package com.tangerine.dfs.provisioning.card.controller;

import com.tangerine.dfs.provisioning.card.domain.CcCif;
import com.tangerine.dfs.provisioning.card.service.CardGeneratorService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/records")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class RecordController {

    private final CardGeneratorService generatorService;

    @GetMapping("/cc")
    public CcCif getRecord() {
        return generatorService.consumeSingle();
    }
}
