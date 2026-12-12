package com.tdm.tdm2.service;

import com.tdm.tdm2.dto.DatasetResponse;
import com.tdm.tdm2.dto.GenerateDatasetRequest;
import com.tdm.tdm2.entity.Account;
import com.tdm.tdm2.entity.Customer;
import com.tdm.tdm2.entity.Dataset;
import com.tdm.tdm2.event.DatasetEvent;
import com.tdm.tdm2.repository.CustomerRepository;
import com.tdm.tdm2.repository.DatasetRepository;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DatasetServiceTest {

    @Mock
    private DatasetRepository datasetRepository;

    @Mock
    private CustomerRepository customerRepository;

    @Mock
    private ApplicationEventPublisher eventPublisher;

    @Spy
    private MeterRegistry meterRegistry = new SimpleMeterRegistry();

    @Spy
    private DataMaskingService maskingService = new DataMaskingService();

    @Spy
    private SyntheticDataGeneratorService generatorService = new SyntheticDataGeneratorService(maskingService);

    @InjectMocks
    private DatasetService datasetService;

    @Test
    void generateDataset_shouldCreateCustomersAccountsAndSave() {
        // Arrange
        GenerateDatasetRequest request = new GenerateDatasetRequest(
                "Unit_Test_Dataset",
                "Testing generation",
                3,
                2,
                true
        );

        when(datasetRepository.save(any(Dataset.class))).thenAnswer(invocation -> {
            Dataset ds = invocation.getArgument(0);
            ds.setId(UUID.randomUUID());
            return ds;
        });

        // Act
        DatasetResponse response = datasetService.generateDataset(request);

        // Assert
        assertNotNull(response.id());
        assertEquals("Unit_Test_Dataset", response.name());
        assertTrue(response.masked());
        assertEquals(3, response.totalCustomers());
        assertEquals(2, response.customers().get(0).accounts().size());
        assertTrue(response.customers().get(0).ssn().startsWith("***-**-"));
        verify(datasetRepository, times(1)).save(any(Dataset.class));
        verify(eventPublisher, times(1)).publishEvent(any(DatasetEvent.class));
        assertEquals(1.0, meterRegistry.counter("tdm.datasets.generated.total").count());
    }

    @Test
    void createSubsetDataset_shouldFilterAndMaskMatchingCustomers() {
        // Arrange
        UUID sourceId = UUID.randomUUID();
        Dataset sourceDataset = new Dataset("Source_Unmasked", "Desc", false);
        sourceDataset.setId(sourceId);

        Customer ohioCustomer = new Customer("William", "Rodriguez", "william@example.test", "912-34-8909", "OH", 720);
        ohioCustomer.addAccount(new Account("809603957129", "SAVINGS", new BigDecimal("5000.00"), "ACTIVE"));

        when(datasetRepository.findById(sourceId)).thenReturn(Optional.of(sourceDataset));
        when(customerRepository.findByDatasetIdAndStateAndCreditScoreGreaterThanEqual(sourceId, "OH", 700))
                .thenReturn(List.of(ohioCustomer));
        when(datasetRepository.save(any(Dataset.class))).thenAnswer(invocation -> {
            Dataset ds = invocation.getArgument(0);
            ds.setId(UUID.randomUUID());
            return ds;
        });

        // Act
        DatasetResponse subset = datasetService.createSubsetDataset(sourceId, "Masked_OH_Subset", "oh", 700, true);

        // Assert
        assertEquals(1, subset.totalCustomers());
        assertTrue(subset.masked());
        assertEquals("***-**-8909", subset.customers().get(0).ssn());
        assertEquals("********7129", subset.customers().get(0).accounts().get(0).accountNumber());
        verify(eventPublisher, times(1)).publishEvent(any(DatasetEvent.class));
    }

    @Test
    void getDatasetById_whenNotFound_shouldThrowException() {
        // Arrange
        UUID missingId = UUID.randomUUID();
        when(datasetRepository.findById(missingId)).thenReturn(Optional.empty());

        // Act & Assert
        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> datasetService.getDatasetById(missingId)
        );
        assertTrue(ex.getMessage().contains(missingId.toString()));
    }
}
