package com.santander.cqrs.application.service.query;

import com.santander.cqrs.application.dto.query.BalanceQueryResult;
import com.santander.cqrs.domain.model.Account;
import com.santander.cqrs.domain.model.Transaction;
import com.santander.cqrs.infrastructure.cache.BalanceCacheService;
import com.santander.cqrs.infrastructure.repository.AccountRepository;
import com.santander.cqrs.infrastructure.repository.TransactionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Service
public class BalanceQueryService {

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private TransactionRepository transactionRepository;

    @Autowired
    private BalanceCacheService balanceCacheService;

    @Transactional(readOnly = true)
    public BalanceQueryResult getBalance(Long userId) {
        Optional<BalanceQueryResult> cachedBalance = balanceCacheService.getCachedBalance(userId);
        if (cachedBalance.isPresent()) {
            return cachedBalance.get();
        }

        Account account = accountRepository.findByUserId(userId)
                .orElseThrow(() -> new IllegalArgumentException("Conta não encontrada"));

        List<Transaction> transactions = transactionRepository.findByUserIdOrderByCreatedAtDesc(userId);

        List<BalanceQueryResult.TransactionHistoryItem> historyItems = transactions.stream()
                .map(this::mapToHistoryItem)
                .toList();

        BalanceQueryResult result = new BalanceQueryResult(account.getBalance(), historyItems);

        balanceCacheService.cacheBalance(userId, result);

        return result;
    }

    private BalanceQueryResult.TransactionHistoryItem mapToHistoryItem(Transaction transaction) {
        return new BalanceQueryResult.TransactionHistoryItem(
                transaction.getType().getDisplayName(),
                transaction.getAmount(),
                transaction.getDescription(),
                transaction.getCreatedAt(),
                transaction.getBalanceAfter()
        );
    }
}
