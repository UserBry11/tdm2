package com.tdm.tdm2.dto;

import java.util.List;
import java.util.UUID;

public record CustomerDto(
        UUID id,
        String firstName,
        String lastName,
        String email,
        String ssn,
        String state,
        int creditScore,
        List<AccountDto> accounts
) {
}
