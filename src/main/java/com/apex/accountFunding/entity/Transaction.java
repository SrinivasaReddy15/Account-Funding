package com.apex.accountFunding.entity;

import com.apex.accountFunding.enums.FundingMethod;
import com.apex.accountFunding.enums.TransactionStatus;
import com.apex.accountFunding.enums.TransactionType;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
@Entity
@Getter
@Setter
public class Transaction {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long transactionId;
    @ManyToOne
    private Wallet walletId;
    private Double amount;
    private TransactionType type;
    private FundingMethod methodType;
    private TransactionStatus status;
    private LocalDateTime transactionTime;

}
