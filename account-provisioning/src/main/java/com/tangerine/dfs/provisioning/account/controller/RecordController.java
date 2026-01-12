package com.tangerine.dfs.provisioning.account.controller;

import com.tangerine.dfs.provisioning.account.domain.ChqSavCif;
import com.tangerine.dfs.provisioning.account.service.AccountGeneratorService;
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

    private final AccountGeneratorService generatorService;

    @GetMapping("/chq-sav")
    public ChqSavCif getRecord() {
        return generatorService.consumeSingle();
    }
}
