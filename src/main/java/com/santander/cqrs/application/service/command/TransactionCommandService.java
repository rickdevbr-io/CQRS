package com.santander.cqrs.application.service.command;

import com.santander.cqrs.application.dto.command.DepositCommand;
import com.santander.cqrs.application.dto.command.PaymentCommand;
import com.santander.cqrs.domain.model.Account;
import com.santander.cqrs.domain.model.Transaction;
import com.santander.cqrs.infrastructure.cache.BalanceCacheService;
import com.santander.cqrs.infrastructure.repository.AccountRepository;
import com.santander.cqrs.infrastructure.repository.TransactionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
public class TransactionCommandService {

    private static final BigDecimal INTEREST_RATE = new BigDecimal("1.02");

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private TransactionRepository transactionRepository;

    @Autowired
    private BalanceCacheService balanceCacheService;

    @Transactional
    public Transaction deposit(Long userId, DepositCommand command) {
        Account account = getOrCreateAccount(userId);
        
        BigDecimal depositAmount = command.amount();
        if (account.hasNegativeBalance()) {
            BigDecimal negativeAmount = account.getNegativeAmount();
            BigDecimal interestCharge = negativeAmount.multiply(INTEREST_RATE).subtract(negativeAmount);
            
            if (interestCharge.compareTo(BigDecimal.ZERO) > 0) {
                Transaction interestTransaction = new Transaction(
                    userId,
                    Transaction.TransactionType.INTEREST_CHARGE,
                    interestCharge,
                    "Cobrança de juros sobre saldo negativo (2%)",
                    account.getBalance().subtract(interestCharge)
                );
                
                account.debit(interestCharge);
                transactionRepository.save(interestTransaction);
            }
        }
        
        account.deposit(depositAmount);
        accountRepository.save(account);

        Transaction transaction = new Transaction(
            userId,
            Transaction.TransactionType.DEPOSIT,
            depositAmount,
            command.description() != null ? command.description() : "Depósito",
            account.getBalance()
        );
        
        transaction = transactionRepository.save(transaction);
        
        balanceCacheService.invalidateBalance(userId);
        
        return transaction;
    }

    @Transactional
    public Transaction payment(Long userId, PaymentCommand command) {
        Account account = getOrCreateAccount(userId);
        
        account.debit(command.amount());
        accountRepository.save(account);

        Transaction transaction = new Transaction(
            userId,
            Transaction.TransactionType.PAYMENT,
            command.amount(),
            command.description(),
            account.getBalance()
        );
        
        transaction = transactionRepository.save(transaction);
        
        balanceCacheService.invalidateBalance(userId);
        
        return transaction;
    }

    private Account getOrCreateAccount(Long userId) {
        return accountRepository.findByUserId(userId)
                .orElseGet(() -> {
                    Account newAccount = new Account(userId);
                    return accountRepository.save(newAccount);
                });
    }
}
