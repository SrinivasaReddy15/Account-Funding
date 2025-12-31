package com.apex.accountFunding.Controllertestclasses;

import com.apex.accountFunding.controller.TransactionController;
import com.apex.accountFunding.entity.Transaction;
import com.apex.accountFunding.enums.TransactionStatus;
import com.apex.accountFunding.enums.TransactionType;
import com.apex.accountFunding.service.TransactionService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.ResponseEntity;

import java.time.LocalDateTime;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;

class TransactionControllerUnitTest {

    @Mock
    private TransactionService transactionService;

    @InjectMocks
    private TransactionController transactionController;

    private Transaction transaction;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this); // Initialize mocks

        transaction = new Transaction();
        transaction.setTransactionId(1L);
        transaction.setAmount(100.0);
        transaction.setReferenceId("REF123");
        transaction.setType(TransactionType.CREDIT);
        transaction.setStatus(TransactionStatus.SUCCESS);
        transaction.setTransactionTime(LocalDateTime.now());
    }

    @Test
    void testGetWalletTransactions_NoFilters() {
        Page<Transaction> page = new PageImpl<>(Collections.singletonList(transaction));
        when(transactionService.findByWalletIdOrderByTransactionTimeDesc(anyInt(), anyInt(), anyLong()))
                .thenReturn(page);

        ResponseEntity<Page<Transaction>> response = transactionController.getWalletTransactionsByType(1L, 0, 10, null, null);

        assertEquals(1, response.getBody().getContent().size());
        assertEquals(transaction.getTransactionId(), response.getBody().getContent().get(0).getTransactionId());
    }

    @Test
    void testGetWalletTransactions_StatusFilter() {
        Page<Transaction> page = new PageImpl<>(Collections.singletonList(transaction));
        when(transactionService.findByWalletIdAndStatusOrderByTransactionTimeDesc(anyInt(), anyInt(), anyLong(), any(TransactionStatus.class)))
                .thenReturn(page);

        ResponseEntity<Page<Transaction>> response = transactionController.getWalletTransactionsByType(1L, 0, 10, null, TransactionStatus.SUCCESS);

        assertEquals(1, response.getBody().getContent().size());
        assertEquals(TransactionStatus.SUCCESS, response.getBody().getContent().get(0).getStatus());
    }

    @Test
    void testGetWalletTransactions_TypeFilter() {
        Page<Transaction> page = new PageImpl<>(Collections.singletonList(transaction));
        when(transactionService.findByWalletIdAndTypeOrderByTransactionTimeDesc(anyInt(), anyInt(), anyLong(), any(TransactionType.class)))
                .thenReturn(page);

        ResponseEntity<Page<Transaction>> response = transactionController.getWalletTransactionsByType(1L, 0, 10, TransactionType.CREDIT, null);

        assertEquals(1, response.getBody().getContent().size());
        assertEquals(TransactionType.CREDIT, response.getBody().getContent().get(0).getType());
    }

    @Test
    void testGetWalletTransactions_NoResults() {
        Page<Transaction> page = new PageImpl<>(Collections.emptyList());
        when(transactionService.findByWalletIdOrderByTransactionTimeDesc(anyInt(), anyInt(), anyLong()))
                .thenReturn(page);

        ResponseEntity<Page<Transaction>> response = transactionController.getWalletTransactionsByType(1L, 0, 10, null, null);

        assertEquals(0, response.getBody().getContent().size());
    }
}
