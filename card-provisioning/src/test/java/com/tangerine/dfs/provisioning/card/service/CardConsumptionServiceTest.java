package com.tangerine.dfs.provisioning.card.service;

import com.tangerine.dfs.provisioning.card.domain.CcCif;
import com.tangerine.dfs.provisioning.card.domain.DataState;
import com.tangerine.dfs.provisioning.card.repository.CcCifRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CardConsumptionServiceTest {

    @Mock
    private CcCifRepository repository;

    @InjectMocks
    private CardConsumptionService service;

    @Test
    void consumeNextAvailableCard_Success() {
        // Arrange
        CcCif cif = new CcCif();
        cif.setId(200L);
        cif.setDataState(DataState.NEW);

        when(repository.findAndLockNextAvailable()).thenReturn(Optional.of(cif));
        when(repository.save(any(CcCif.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act
        Optional<CcCif> result = service.consumeNextAvailableCard();

        // Assert
        assertTrue(result.isPresent());
        assertEquals(DataState.IN_USE, result.get().getDataState());
        verify(repository).save(cif);
    }

    @Test
    void consumeNextAvailableCard_Empty() {
        // Arrange
        when(repository.findAndLockNextAvailable()).thenReturn(Optional.empty());

        // Act
        Optional<CcCif> result = service.consumeNextAvailableCard();

        // Assert
        assertFalse(result.isPresent());
    }
}
