package com.mindfire.bankingapi.dto;

import java.math.BigDecimal;

public record TransferResponse(String transactionId, String fromAccount, String toAccount, BigDecimal amount, String status) {
}