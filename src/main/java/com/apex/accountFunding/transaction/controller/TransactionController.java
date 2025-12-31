package com.apex.accountFunding.transaction.controller;

import com.apex.accountFunding.transaction.dto.TransactionDto;
import com.apex.accountFunding.transaction.entity.TransactionStatus;
import com.apex.accountFunding.transaction.entity.TransactionType;
import com.apex.accountFunding.transaction.service.TransactionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping

public class TransactionController {
    @Autowired
    private TransactionService transactionService;


    @GetMapping("/wallet/{walletId}")
    public ResponseEntity<Page<TransactionDto>> getWalletTransactionsByType(
            @PathVariable Long walletId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) TransactionType type, @RequestParam(required = false) TransactionStatus status) {
        if (type == null && status == null) {
            Page<TransactionDto> transactions = transactionService.findByWalletIdOrderByTransactionTimeDesc(page, size, walletId);
            return ResponseEntity.ok(transactions);
        } else if (type == null) {
            Page<TransactionDto> transactions = transactionService.findByWalletIdAndStatusOrderByTransactionTimeDesc(page, size, walletId, status);
            return ResponseEntity.ok(transactions);
        } else {
            Page<TransactionDto> transactions = transactionService.findByWalletIdAndTypeOrderByTransactionTimeDesc(page, size, walletId, type);
            return ResponseEntity.ok(transactions);
        }
    }

}

