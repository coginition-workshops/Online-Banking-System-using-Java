package com.onlinebanking.transaction.dto;

import com.onlinebanking.common.dto.TransactionDto;
import java.util.List;

public record TransactionPageResponse(
    List<TransactionDto> transactions,
    int currentPage,
    int totalPages,
    long totalElements,
    int pageSize
) {}
