package com.tdm.tdm2.controller;

import com.tdm.tdm2.dto.DatasetResponse;
import com.tdm.tdm2.dto.GenerateDatasetRequest;
import com.tdm.tdm2.service.DatasetService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/datasets")
public class DatasetController {

    private final DatasetService datasetService;

    public DatasetController(DatasetService datasetService) {
        this.datasetService = datasetService;
    }

    // 1. Generate and store a new synthetic dataset
    @PostMapping
    public ResponseEntity<DatasetResponse> generateDataset(@Valid @RequestBody GenerateDatasetRequest request) {
        DatasetResponse created = datasetService.generateDataset(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    // 2. Retrieve all stored datasets
    @GetMapping
    public ResponseEntity<List<DatasetResponse>> getAllDatasets() {
        return ResponseEntity.ok(datasetService.getAllDatasets());
    }

    // 3. Retrieve a single dataset by UUID
    @GetMapping("/{id}")
    public ResponseEntity<DatasetResponse> getDatasetById(@PathVariable UUID id) {
        return ResponseEntity.ok(datasetService.getDatasetById(id));
    }

    // 4. Create a filtered & optionally masked subset from an existing dataset
    @PostMapping("/{id}/subset")
    public ResponseEntity<DatasetResponse> createSubset(
            @PathVariable UUID id,
            @RequestParam String name,
            @RequestParam String state,
            @RequestParam(defaultValue = "650") int minCreditScore,
            @RequestParam(defaultValue = "true") boolean mask
    ) {
        DatasetResponse subset = datasetService.createSubsetDataset(id, name, state, minCreditScore, mask);
        return ResponseEntity.status(HttpStatus.CREATED).body(subset);
    }
}
