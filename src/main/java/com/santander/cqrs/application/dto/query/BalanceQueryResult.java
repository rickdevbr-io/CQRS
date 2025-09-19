package com.santander.cqrs.application.dto.query;

import com.fasterxml.jackson.annotation.JsonFormat;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record BalanceQueryResult(
    @JsonFormat(shape = JsonFormat.Shape.STRING)
    BigDecimal totalBalance,
    
    List<TransactionHistoryItem> transactions
) {
    
    public record TransactionHistoryItem(
        String type,
        
        @JsonFormat(shape = JsonFormat.Shape.STRING)
        BigDecimal amount,
        
        String description,
        
        @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
        LocalDateTime dateTime,
        
        @JsonFormat(shape = JsonFormat.Shape.STRING)
        BigDecimal balanceAfter
    ) {}
}
