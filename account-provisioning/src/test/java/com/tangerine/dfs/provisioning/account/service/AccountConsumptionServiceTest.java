package com.tangerine.dfs.provisioning.account.service;

import com.tangerine.dfs.provisioning.account.domain.ChqSavCif;
import com.tangerine.dfs.provisioning.account.domain.DataState;
import com.tangerine.dfs.provisioning.account.repository.ChqSavCifRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AccountConsumptionServiceTest {

    @Mock
    private ChqSavCifRepository repository;

    @InjectMocks
    private AccountConsumptionService service;

    @Test
    void consumeNextAvailableAccount_Success() {
        // Arrange
        ChqSavCif cif = new ChqSavCif();
        cif.setId(100L);
        cif.setDataState(DataState.NEW);

        when(repository.findAndLockNextAvailable()).thenReturn(Optional.of(cif));
        when(repository.save(any(ChqSavCif.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        Optional<ChqSavCif> result = service.consumeNextAvailableAccount();

        // Assert
        assertTrue(result.isPresent());
        assertEquals(DataState.IN_USE, result.get().getDataState());
        verify(repository).save(cif);
    }

    @Test
    void consumeNextAvailableAccount_Empty() {
        // Arrange
        when(repository.findAndLockNextAvailable()).thenReturn(Optional.empty());

        // Act
        Optional<ChqSavCif> result = service.consumeNextAvailableAccount();

        // Assert
        assertFalse(result.isPresent());
        verify(repository, never()).save(any());
    }
}
