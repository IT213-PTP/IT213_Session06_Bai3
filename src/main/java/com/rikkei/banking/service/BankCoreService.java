package com.rikkei.banking.service;

import com.rikkei.banking.dto.TransferRequest;
import com.rikkei.banking.dto.TransferResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class BankCoreService {

    private static final Logger log = LoggerFactory.getLogger(BankCoreService.class);
    private final Map<String, BigDecimal> accountBalances = new ConcurrentHashMap<>();

    public BankCoreService() {
        accountBalances.put("ACC_123456", new BigDecimal("50000000.00"));
        accountBalances.put("ACC-123", new BigDecimal("50000000.00"));
        accountBalances.put("ACC_DEFAULT", new BigDecimal("100000000.00"));
    }

    public TransferResponse executeTransfer(TransferRequest request) {
        log.info("[CORE BANKING] Nhận yêu cầu giao dịch: sender={}, receiver={}, bank={}, amount={}",
                request.senderAccountId(), request.receiverAccountNumber(), request.bankCode(), request.amount());

        BigDecimal currentBalance = accountBalances.getOrDefault(request.senderAccountId(), new BigDecimal("50000000.00"));

        if (currentBalance.compareTo(request.amount()) < 0) {
            String errorMsg = String.format("Giao dịch thất bại: Số dư tài khoản (%s VND) không đủ để thực hiện chuyển khoản %s VND",
                    currentBalance.toPlainString(), request.amount().toPlainString());
            log.warn("[CORE BANKING FAILED] {}", errorMsg);
            return TransferResponse.failed(UUID.randomUUID().toString(), errorMsg);
        }

        BigDecimal newBalance = currentBalance.subtract(request.amount());
        accountBalances.put(request.senderAccountId(), newBalance);

        String txId = "TXN_" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        String successMsg = String.format("Chuyển khoản thành công %s VND tới STK %s (%s). Số dư còn lại: %s VND",
                request.amount().toPlainString(), request.receiverAccountNumber(), request.bankCode(), newBalance.toPlainString());

        log.info("[CORE BANKING SUCCESS] TxID: {} | {}", txId, successMsg);
        return TransferResponse.success(txId, successMsg);
    }
}
