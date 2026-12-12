package com.tdm.tdm2.dto;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public record DatasetResponse(
        UUID id,
        String name,
        String description,
        boolean masked,
        LocalDateTime createdAt,
        int totalCustomers,
        List<CustomerDto> customers
) {
}
