package com.onlinebanking.banking.client;

import com.onlinebanking.common.dto.ApiResponse;
import com.onlinebanking.common.dto.TransactionDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.math.BigDecimal;

@FeignClient(name = "transaction-service", url = "${services.transaction-service.url}")
public interface TransactionServiceClient {

    @PostMapping("/api/v1/transactions/record")
    ApiResponse<TransactionDto> recordTransaction(@RequestBody RecordTransactionRequest request);

    record RecordTransactionRequest(
        String transactionType,
        BigDecimal amount,
        String fromAccount,
        String toAccount,
        Long userId
    ) {}
}
