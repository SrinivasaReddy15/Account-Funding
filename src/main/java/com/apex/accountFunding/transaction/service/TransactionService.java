package com.apex.accountFunding.transaction.service;

import com.apex.accountFunding.transaction.dto.TransactionDto;
import com.apex.accountFunding.transaction.entity.Transaction;
import com.apex.accountFunding.transaction.entity.TransactionStatus;
import com.apex.accountFunding.transaction.entity.TransactionType;
import com.apex.accountFunding.transaction.repo.TransactionRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;


@Service
public class TransactionService {
    @Autowired
    TransactionRepo transactionRepository;
    private TransactionDto mapToDto(Transaction t) {
        TransactionDto dto = new TransactionDto();
        dto.setTransactionId(t.getTransactionId());
        dto.setWalletId(t.getWallet().getWalletId());
        dto.setAmount(t.getAmount());
        dto.setReferenceId(t.getReferenceId());
        dto.setType(t.getType());
        dto.setMethodType(t.getMethodType());
        dto.setStatus(t.getStatus());
        dto.setTransactionTime(t.getTransactionTime());
        return dto;
    }

    private Page<TransactionDto> mapToDtoPage(Page<Transaction> page) {
        return page.map(this::mapToDto);
    }

    public Page<TransactionDto> findByWalletIdOrderByTransactionTimeDesc(int page, int size, Long walletId) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("transactionTime").descending());
        Page<Transaction> transactions = transactionRepository.findByWalletIdOrderByTransactionTimeDesc(pageable, walletId);
        return mapToDtoPage(transactions);
    }

    public Page<TransactionDto> findByWalletIdAndStatusOrderByTransactionTimeDesc(int page, int size, Long walletId, TransactionStatus status) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("transactionTime").descending());
        Page<Transaction> transactions = transactionRepository.findByWalletIdAndStatusOrderByTransactionTimeDesc(walletId, status, pageable);
        return mapToDtoPage(transactions);
    }

    public Page<TransactionDto> findByWalletIdAndTypeOrderByTransactionTimeDesc(int page, int size, Long walletId, TransactionType type) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("transactionTime").descending());
        Page<Transaction> transactions = transactionRepository.findByWalletIdAndTypeOrderByTransactionTimeDesc(walletId, type, pageable);
        return mapToDtoPage(transactions);
    }

}
