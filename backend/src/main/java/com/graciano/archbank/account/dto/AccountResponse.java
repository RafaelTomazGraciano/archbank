package com.graciano.archbank.account.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record AccountResponse(
        UUID id,
        String accountNumber,
        String branch,
        BigDecimal balance
) {
}
