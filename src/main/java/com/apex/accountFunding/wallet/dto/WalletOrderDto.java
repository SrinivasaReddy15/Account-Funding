package com.apex.accountFunding.wallet.dto;

import lombok.Getter;
import lombok.Setter;

import java.util.Date;


@Getter
@Setter
public class WalletOrderDto {
    private Long id;
    private String razorpayOrderId;
    private Double amount;
    private String currency;
    private String status;
    private Date createdAt;
}
