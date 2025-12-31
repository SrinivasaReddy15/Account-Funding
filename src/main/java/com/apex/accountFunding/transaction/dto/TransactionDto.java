package com.apex.accountFunding.transaction.dto;

import com.apex.accountFunding.transaction.entity.TransactionStatus;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class TransactionDto {
    private Long transactionId;
    private Long walletId;
    private Double amount;
    private String referenceId;
    private String type;
    private String methodType;
    private TransactionStatus status;
    private LocalDateTime transactionTime;

}
