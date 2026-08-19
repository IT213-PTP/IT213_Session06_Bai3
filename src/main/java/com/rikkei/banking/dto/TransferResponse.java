package com.rikkei.banking.dto;

import java.time.LocalDateTime;

public record TransferResponse(
    String transactionId,
    TransactionStatus status,
    String message,
    LocalDateTime timestamp
) {
    public static TransferResponse success(String transactionId, String message) {
        return new TransferResponse(transactionId, TransactionStatus.SUCCESS, message, LocalDateTime.now());
    }

    public static TransferResponse failed(String transactionId, String message) {
        return new TransferResponse(transactionId, TransactionStatus.FAILED, message, LocalDateTime.now());
    }
}
