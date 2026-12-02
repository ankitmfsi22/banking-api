package com.mindfire.bankingapi.dto;

import java.math.BigDecimal;

public record TransferResponse(String fromAccount, String toAccount, BigDecimal amount, String status) {
}