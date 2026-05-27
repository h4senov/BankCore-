package com.bankcore.bankcore.service;

import com.bankcore.bankcore.entity.Account;
import com.bankcore.bankcore.entity.Transaction;
import com.bankcore.bankcore.repository.AccountRepository;
import com.bankcore.bankcore.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class AccountService {

    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;


    public Account getAccount(Long id) {
        return accountRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Hesab tapılmadı"));
    }


    @Transactional
    public void transfer(Long fromId, Long toId, BigDecimal amount) {

        Account from = getAccount(fromId);
        Account to = getAccount(toId);


        if (from.getBalance().compareTo(amount) < 0) {
            throw new RuntimeException("Balans kifayət deyil");
        }


        from.setBalance(from.getBalance().subtract(amount));
        to.setBalance(to.getBalance().add(amount));


        accountRepository.save(from);
        accountRepository.save(to);


        Transaction transaction = new Transaction();
        transaction.setFromAccount(from);
        transaction.setToAccount(to);
        transaction.setAmount(amount);
        transaction.setType("TRANSFER");
        transaction.setStatus("SUCCESS");
        transactionRepository.save(transaction);
    }
}