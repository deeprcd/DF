package com.tangerine.dfs.provisioning.account.repository;

import com.tangerine.dfs.provisioning.account.domain.ChqSavCif;
import com.tangerine.dfs.provisioning.account.domain.DataState;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ChqSavCifRepository extends JpaRepository<ChqSavCif, Long> {
    java.util.Optional<ChqSavCif> findFirstByDataState(
            com.tangerine.dfs.provisioning.account.domain.DataState dataState);

    @org.springframework.data.jpa.repository.Query(value = "SELECT * FROM chq_sav_cif WHERE data_state = 'NEW' LIMIT 1 FOR UPDATE SKIP LOCKED", nativeQuery = true)
    Optional<ChqSavCif> findAndLockNextAvailable();
}
