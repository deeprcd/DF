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
    private CardGeneratorService cardGeneratorService;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(cardGeneratorService, "generatorUrl", "http://mock-generator");
        ReflectionTestUtils.setField(cardGeneratorService, "concurrency", 2);
        cardGeneratorService.init();
    }

    @Test
    void testGenerateCcCif() {
        // Arrange
        int count = 3;
        CcCif mockCif = new CcCif();
        mockCif.setCreditCardNumber("4555666677778888");

        when(restTemplate.getForObject(anyString(), eq(CcCif.class))).thenReturn(mockCif);

        // Act
        cardGeneratorService.generateCcCif(count);

        // Assert
        verify(restTemplate, times(count)).getForObject(anyString(), eq(CcCif.class));
        verify(cifRepository, times(count)).save(any(CcCif.class));
    }

    @Test
    void testRecycleCard_Found() {
        // Arrange
        Long id = 1L;
        CcCif mockCif = new CcCif();
        mockCif.setId(id);
        mockCif.setDataState(DataState.IN_USE);

        when(cifRepository.findById(id)).thenReturn(Optional.of(mockCif));

        // Act
        cardGeneratorService.recycleCard(id);

        // Assert
        verify(cifRepository, times(1)).save(argThat(cif -> cif.getDataState() == DataState.NEW));
    }
}
