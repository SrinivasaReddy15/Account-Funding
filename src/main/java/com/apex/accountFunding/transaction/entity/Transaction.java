package com.apex.accountFunding.transaction.entity;

import com.apex.accountFunding.wallet.entity.Wallet;
import com.fasterxml.jackson.annotation.JsonBackReference;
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
    @JoinColumn(name = "walletId")
    @JsonBackReference
    private Wallet wallet;
    private Double amount;
    private String referenceId;
    private String type;
    private String methodType;
    private TransactionStatus status;
    private LocalDateTime transactionTime;

}

