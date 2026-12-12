package com.tdm.tdm2.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public record GenerateDatasetRequest(
    @NotBlank(message="Dataset name is required")
    String name,
    String description,
    @Min(value=1, message="Must generate at least 1 customer")
    @Max(value=500, message="Cannot generate more than 500 customers at once") int customerCount,

    @Min(value=1, message="Each customer must have at least 1 account")
    @Max(value=5, message="Max 5 accounts per customer")
    int accountsPerCustomer,
    boolean maskSensitiveData
    ){
}
