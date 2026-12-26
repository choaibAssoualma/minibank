package com.minibank.transfer;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.time.Instant;

import java.math.BigDecimal;

public record TransferResponse(Long id, Long fromAccountId,Long toAccountId, BigDecimal amount, Instant createdAt) {

public  static TransferResponse from(Transfer transfer){
    return new TransferResponse(transfer.getId(), transfer.getFromAccountId(), transfer.getToAccountId(),transfer.getAmount(), transfer.getCreatedAt());
}
}
