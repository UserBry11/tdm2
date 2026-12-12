package com.tdm.tdm2.service;

import com.tdm.tdm2.dto.AccountDto;
import com.tdm.tdm2.dto.CustomerDto;
import com.tdm.tdm2.dto.DatasetResponse;
import com.tdm.tdm2.dto.GenerateDatasetRequest;
import com.tdm.tdm2.entity.Account;
import com.tdm.tdm2.entity.Customer;
import com.tdm.tdm2.entity.Dataset;
import com.tdm.tdm2.event.DatasetEvent;
import com.tdm.tdm2.repository.CustomerRepository;
import com.tdm.tdm2.repository.DatasetRepository;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class DatasetService {

    private final DatasetRepository datasetRepository;
    private final CustomerRepository customerRepository;
    private final SyntheticDataGeneratorService generatorService;
    private final DataMaskingService maskingService;
    private final ApplicationEventPublisher eventPublisher;
    private final Counter datasetsGeneratedCounter;

    public DatasetService(
            DatasetRepository datasetRepository,
            CustomerRepository customerRepository,
            SyntheticDataGeneratorService generatorService,
            DataMaskingService maskingService,
            ApplicationEventPublisher eventPublisher,
            MeterRegistry meterRegistry
    ) {
        this.datasetRepository = datasetRepository;
        this.customerRepository = customerRepository;
        this.generatorService = generatorService;
        this.maskingService = maskingService;
        this.eventPublisher = eventPublisher;
        this.datasetsGeneratedCounter = Counter.builder("tdm.datasets.generated.total")
                .description("Total number of synthetic datasets generated")
                .register(meterRegistry);
    }

    @Transactional
    public DatasetResponse generateDataset(GenerateDatasetRequest request) {
        Dataset dataset = new Dataset(
                request.name(),
                request.description(),
                request.maskSensitiveData()
        );

        for (int i = 0; i < request.customerCount(); i++) {
            Customer customer = generatorService.generateCustomer(
                    request.accountsPerCustomer(),
                    request.maskSensitiveData()
            );
            dataset.addCustomer(customer);
        }

        Dataset savedDataset = datasetRepository.save(dataset);
        datasetsGeneratedCounter.increment();

        eventPublisher.publishEvent(new DatasetEvent(
                UUID.randomUUID(),
                "DATASET_GENERATED",
                savedDataset.getId(),
                savedDataset.getName(),
                savedDataset.getCustomers().size(),
                savedDataset.isMasked(),
                LocalDateTime.now()
        ));

        return mapToResponse(savedDataset);
    }

    @Transactional(readOnly = true)
    public List<DatasetResponse> getAllDatasets() {
        return datasetRepository.findAllByOrderByCreatedAtDesc()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    @Cacheable(value = "datasets", key = "#datasetId")
    public DatasetResponse getDatasetById(UUID datasetId) {
        Dataset dataset = datasetRepository.findById(datasetId)
                .orElseThrow(() -> new IllegalArgumentException("Dataset not found with ID: " + datasetId));
        return mapToResponse(dataset);
    }

    @Transactional
    public DatasetResponse createSubsetDataset(
            UUID sourceDatasetId,
            String newDatasetName,
            String state,
            int minCreditScore,
            boolean applyMasking
    ) {
        Dataset sourceDataset = datasetRepository.findById(sourceDatasetId)
                .orElseThrow(() -> new IllegalArgumentException("Source dataset not found with ID: " + sourceDatasetId));

        List<Customer> matchingCustomers = customerRepository
                .findByDatasetIdAndStateAndCreditScoreGreaterThanEqual(sourceDatasetId, state.toUpperCase(), minCreditScore);

        Dataset subsetDataset = new Dataset(
                newDatasetName,
                "Subset of '" + sourceDataset.getName() + "' (State=" + state.toUpperCase() + ", MinScore=" + minCreditScore + ")",
                applyMasking || sourceDataset.isMasked()
        );

        for (Customer sourceCustomer : matchingCustomers) {
            String ssn = applyMasking ? maskingService.maskSsn(sourceCustomer.getSsn()) : sourceCustomer.getSsn();

            Customer clonedCustomer = new Customer(
                    sourceCustomer.getFirstName(),
                    sourceCustomer.getLastName(),
                    sourceCustomer.getEmail(),
                    ssn,
                    sourceCustomer.getState(),
                    sourceCustomer.getCreditScore()
            );

            for (Account sourceAccount : sourceCustomer.getAccounts()) {
                String accNum = applyMasking
                        ? maskingService.maskAccountNumber(sourceAccount.getAccountNumber())
                        : sourceAccount.getAccountNumber();

                Account clonedAccount = new Account(
                        accNum,
                        sourceAccount.getAccountType(),
                        sourceAccount.getBalance(),
                        sourceAccount.getStatus()
                );
                clonedCustomer.addAccount(clonedAccount);
            }

            subsetDataset.addCustomer(clonedCustomer);
        }

        Dataset savedSubset = datasetRepository.save(subsetDataset);

        eventPublisher.publishEvent(new DatasetEvent(
                UUID.randomUUID(),
                "SUBSET_CREATED",
                savedSubset.getId(),
                savedSubset.getName(),
                savedSubset.getCustomers().size(),
                savedSubset.isMasked(),
                LocalDateTime.now()
        ));

        return mapToResponse(savedSubset);
    }

    private DatasetResponse mapToResponse(Dataset dataset) {
        List<CustomerDto> customerDtos = dataset.getCustomers()
                .stream()
                .map(this::mapCustomerToDto)
                .toList();

        return new DatasetResponse(
                dataset.getId(),
                dataset.getName(),
                dataset.getDescription(),
                dataset.isMasked(),
                dataset.getCreatedAt(),
                customerDtos.size(),
                customerDtos
        );
    }

    private CustomerDto mapCustomerToDto(Customer customer) {
        List<AccountDto> accountDtos = customer.getAccounts()
                .stream()
                .map(acc -> new AccountDto(
                        acc.getId(),
                        acc.getAccountNumber(),
                        acc.getAccountType(),
                        acc.getBalance(),
                        acc.getStatus()
                ))
                .toList();

        return new CustomerDto(
                customer.getId(),
                customer.getFirstName(),
                customer.getLastName(),
                customer.getEmail(),
                customer.getSsn(),
                customer.getState(),
                customer.getCreditScore(),
                accountDtos
        );
    }
}
