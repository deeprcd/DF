package com.tangerine.dfs.provisioning.card.repository;

import com.tangerine.dfs.provisioning.card.domain.CcCif;
import com.tangerine.dfs.provisioning.card.domain.DataState;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CcCifRepository extends JpaRepository<CcCif, Long> {
    java.util.Optional<CcCif> findFirstByDataState(com.tangerine.dfs.provisioning.card.domain.DataState dataState);

    @org.springframework.data.jpa.repository.Query(value = "SELECT * FROM cc_cif WHERE data_state = 'NEW' LIMIT 1 FOR UPDATE SKIP LOCKED", nativeQuery = true)
    java.util.Optional<CcCif> findAndLockNextAvailable();
}
