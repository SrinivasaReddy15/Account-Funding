package com.apex.accountFunding.Servicetestclasses;

import com.apex.accountFunding.entity.Transaction;
import com.apex.accountFunding.enums.TransactionStatus;
import com.apex.accountFunding.enums.TransactionType;
import com.apex.accountFunding.repository.TransactionRepo;
import com.apex.accountFunding.service.TransactionService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.data.domain.*;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class TransactionServiceTest {

    @Mock
    private TransactionRepo transactionRepo;

    @InjectMocks
    private TransactionService transactionService;

    private Transaction transaction1;
    private Transaction transaction2;
    private Pageable pageable;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        transaction1 = new Transaction();
        transaction1.setTransactionId(1L);
        transaction1.setAmount(100.0);
        transaction1.setStatus(TransactionStatus.SUCCESS);
        transaction1.setType(TransactionType.CREDIT); // ✅ updated enum
        transaction1.setTransactionTime(LocalDateTime.now().minusMinutes(10));

        transaction2 = new Transaction();
        transaction2.setTransactionId(2L);
        transaction2.setAmount(200.0);
        transaction2.setStatus(TransactionStatus.PENDING);
        transaction2.setType(TransactionType.WITHDRAWAL); // ✅ updated enum
        transaction2.setTransactionTime(LocalDateTime.now());

        pageable = PageRequest.of(0, 5, Sort.by("transactionTime").descending());
    }

    // 🔹 Test findByWalletIdOrderByTransactionTimeDesc
    @Test
    void testFindByWalletIdOrderByTransactionTimeDesc() {
        Page<Transaction> page = new PageImpl<>(List.of(transaction2, transaction1));

        when(transactionRepo.findByWalletIdOrderByTransactionTimeDesc(pageable, 1L))
                .thenReturn(page);

        Page<Transaction> result = transactionService.findByWalletIdOrderByTransactionTimeDesc(0, 5, 1L);

        assertEquals(2, result.getTotalElements());
        assertEquals(2L, result.getContent().get(0).getTransactionId()); // latest first
        verify(transactionRepo, times(1))
                .findByWalletIdOrderByTransactionTimeDesc(pageable, 1L);
    }

    // 🔹 Test findByWalletIdAndStatusOrderByTransactionTimeDesc
    @Test
    void testFindByWalletIdAndStatusOrderByTransactionTimeDesc() {
        Page<Transaction> page = new PageImpl<>(List.of(transaction1));

        when(transactionRepo.findByWalletIdAndStatusOrderByTransactionTimeDesc(1L, TransactionStatus.SUCCESS, pageable))
                .thenReturn(page);

        Page<Transaction> result = transactionService.findByWalletIdAndStatusOrderByTransactionTimeDesc(0, 5, 1L, TransactionStatus.SUCCESS);

        assertEquals(1, result.getTotalElements());
        assertEquals(TransactionStatus.SUCCESS, result.getContent().get(0).getStatus());
        verify(transactionRepo, times(1))
                .findByWalletIdAndStatusOrderByTransactionTimeDesc(1L, TransactionStatus.SUCCESS, pageable);
    }

    // 🔹 Test findByWalletIdAndTypeOrderByTransactionTimeDesc
    @Test
    void testFindByWalletIdAndTypeOrderByTransactionTimeDesc() {
        Page<Transaction> page = new PageImpl<>(List.of(transaction2));

        when(transactionRepo.findByWalletIdAndTypeOrderByTransactionTimeDesc(1L, TransactionType.WITHDRAWAL, pageable))
                .thenReturn(page);

        Page<Transaction> result = transactionService.findByWalletIdAndTypeOrderByTransactionTimeDesc(0, 5, 1L, TransactionType.WITHDRAWAL);

        assertEquals(1, result.getTotalElements());
        assertEquals(TransactionType.WITHDRAWAL, result.getContent().get(0).getType());
        verify(transactionRepo, times(1))
                .findByWalletIdAndTypeOrderByTransactionTimeDesc(1L, TransactionType.WITHDRAWAL, pageable);
    }
}

