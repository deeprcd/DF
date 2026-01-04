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

@ExtendWith(MockitoExtension.class)
class AccountGeneratorServiceTest {

    @Mock
    private ChqSavCifRepository cifRepository;

    @Mock
    private RestTemplate restTemplate;

    @InjectMocks
    private AccountGeneratorService accountGeneratorService;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(accountGeneratorService, "generatorUrl", "http://mock-generator");
        ReflectionTestUtils.setField(accountGeneratorService, "concurrency", 2);
        accountGeneratorService.init();
    }

    @Test
    void testGenerateChqSavCif() {
        // Arrange
        int count = 5;
        ChqSavCif mockCif = new ChqSavCif();
        mockCif.setCheckingAccountNumber("1234567890");

        when(restTemplate.getForObject(anyString(), eq(ChqSavCif.class))).thenReturn(mockCif);

        // Act
        accountGeneratorService.generateChqSavCif(count);

        // Assert
        // Since it's async, we just want to verify interactions happened 'count' times
        // eventually.
        // However, the method joins on futures, so it should be complete by the time it
        // returns.
        verify(restTemplate, times(count)).getForObject(anyString(), eq(ChqSavCif.class));
        verify(cifRepository, times(count)).save(any(ChqSavCif.class));
    }

    @Test
    void testRecycleAccount_Found() {
        // Arrange
        Long id = 1L;
        ChqSavCif mockCif = new ChqSavCif();
        mockCif.setId(id);
        mockCif.setDataState(DataState.IN_USE);

        when(cifRepository.findById(id)).thenReturn(Optional.of(mockCif));

        // Act
        accountGeneratorService.recycleAccount(id);

        // Assert
        verify(cifRepository, times(1)).save(argThat(cif -> cif.getDataState() == DataState.NEW));
    }

    @Test
    void testRecycleAccount_NotFound() {
        // Arrange
        Long id = 1L;
        when(cifRepository.findById(id)).thenReturn(Optional.empty());

        // Act
        accountGeneratorService.recycleAccount(id);

        // Assert
        verify(cifRepository, never()).save(any());
    }
}
