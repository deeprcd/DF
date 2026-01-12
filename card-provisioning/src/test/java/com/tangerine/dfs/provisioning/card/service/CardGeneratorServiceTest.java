package com.tangerine.dfs.provisioning.card.service;

import com.tangerine.dfs.provisioning.card.domain.CcCif;
import com.tangerine.dfs.provisioning.card.domain.DataState;
import com.tangerine.dfs.provisioning.card.repository.CcCifRepository;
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
class CardGeneratorServiceTest {

    @Mock
    private CcCifRepository cifRepository;

    @Mock
    private RestTemplate restTemplate;

    @InjectMocks
    private CardGeneratorService service;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(service, "generatorUrl", "http://mock-generator");
    }

    @Test
    void generateBatch_ShouldCallGenerateSingleMultipleTimes() {
        // Arrange
        int count = 3;
        CcCif mockCif = new CcCif();
        mockCif.setCreditCardNumber("4555666677778888");

        when(restTemplate.getForObject(anyString(), eq(CcCif.class))).thenReturn(mockCif);

        // Act
        service.generateBatch(count);

        // Assert
        verify(restTemplate, times(count)).getForObject(anyString(), eq(CcCif.class));
        verify(cifRepository, times(count)).save(any(CcCif.class));
    }

    @Test
    void recycleRecord_ShouldDeleteRecord_WhenRecordExists() {
        // Arrange
        Long id = 123L;
        when(cifRepository.existsById(id)).thenReturn(true);

        // Act
        service.recycleRecord(id);

        // Assert
        verify(cifRepository, times(1)).deleteById(id);
    }

    @Test
    void recycleRecord_ShouldLogWarning_WhenRecordDoesNotExist() {
        // Arrange
        Long id = 456L;
        when(cifRepository.existsById(id)).thenReturn(false);

        // Act
        service.recycleRecord(id);

        // Assert
        verify(cifRepository, never()).deleteById(anyLong());
    }
}
