package com.tangerine.dfs.provisioning.account.service;

import com.tangerine.dfs.provisioning.account.domain.ChqSavCif;
import com.tangerine.dfs.provisioning.account.domain.DataState;
import com.tangerine.dfs.provisioning.account.repository.ChqSavCifRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.client.RestTemplate;

import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class AccountGeneratorServiceTest {

    @Mock
    private ChqSavCifRepository cifRepository;

    @Mock
    private RestTemplate restTemplate;

    @InjectMocks
    private AccountGeneratorService service;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(service, "generatorUrl", "http://mock-generator");
    }

    @Test
    void generateBatch_ShouldCallGenerateSingleMultipleTimes() {
        // Arrange
        int count = 3;
        ChqSavCif mockCif = new ChqSavCif();
        mockCif.setId(1L);

        when(restTemplate.getForObject(anyString(), eq(ChqSavCif.class))).thenReturn(mockCif);
        when(cifRepository.save(any(ChqSavCif.class))).thenReturn(mockCif);

        // Act
        service.generateBatch(count);

        // Assert
        verify(restTemplate, times(count)).getForObject(anyString(), eq(ChqSavCif.class));
        verify(cifRepository, times(count)).save(any(ChqSavCif.class));
    }

    @Test
    void recycleRecord_ShouldResetStateAndSave_WhenRecordExists() {
        // Arrange
        Long id = 1L;
        ChqSavCif mockCif = new ChqSavCif();
        mockCif.setId(id);
        mockCif.setDataState(DataState.IN_USE);

        when(cifRepository.findById(id)).thenReturn(java.util.Optional.of(mockCif));

        // Act
        service.recycleRecord(id);

        // Assert
        assertEquals(DataState.NEW, mockCif.getDataState());
        verify(cifRepository).save(mockCif);
    }

    @Test
    void recycleRecord_ShouldLogWarning_WhenRecordNotFound() {
        // Arrange
        Long id = 99L;
        when(cifRepository.findById(id)).thenReturn(java.util.Optional.empty());

        // Act
        service.recycleRecord(id);

        // Assert
        verify(cifRepository, never()).save(any(ChqSavCif.class));
    }
}
