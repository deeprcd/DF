package com.tangerine.dfs.provisioning.account.service;

import com.tangerine.dfs.provisioning.account.domain.ChqSavCif;
import com.tangerine.dfs.provisioning.account.domain.DataState;
import com.tangerine.dfs.provisioning.account.repository.ChqSavCifRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class AccountConsumptionService {

    private final ChqSavCifRepository repository;

    @Transactional
    public Optional<ChqSavCif> consumeNextAvailableAccount() {
        Optional<ChqSavCif> optionalRecord = repository.findAndLockNextAvailable();

        if (optionalRecord.isPresent()) {
            ChqSavCif record = optionalRecord.get();
            record.setDataState(DataState.IN_USE);
            return Optional.of(repository.save(record));
        } else {
            return Optional.empty();
        }
    }
}
