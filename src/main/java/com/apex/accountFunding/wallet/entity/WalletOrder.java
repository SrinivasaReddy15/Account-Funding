package com.apex.accountFunding.wallet.entity;

import com.apex.accountFunding.account.entity.Account;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

@Entity
@Getter
@Setter
public class WalletOrder {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String razorpayOrderId;

    @ManyToOne
    @JoinColumn(name = "wallet_id")
    @JsonIgnore
    private Wallet wallet;
    @ManyToOne
    @JoinColumn(name = "account_id")
    private Account account;

    private Double amount;
    private String currency;
    private String status; // CREATED, PAID, FAILED
    private Date createdAt;
}
