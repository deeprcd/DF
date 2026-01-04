package com.tangerine.dfs.provisioning.card.service;

import com.tangerine.dfs.provisioning.card.domain.CcCif;
import com.tangerine.dfs.provisioning.card.domain.DataState;
import com.tangerine.dfs.provisioning.card.repository.CcCifRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class CardConsumptionService {

    private final CcCifRepository repository;

    @Transactional
    public Optional<CcCif> consumeNextAvailableCard() {
        Optional<CcCif> optionalRecord = repository.findAndLockNextAvailable();

        if (optionalRecord.isPresent()) {
            CcCif record = optionalRecord.get();
            record.setDataState(DataState.IN_USE);
            return Optional.of(repository.save(record));
        } else {
            return Optional.empty();
        }
    }
}
