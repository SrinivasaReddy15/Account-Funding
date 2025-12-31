package com.apex.accountFunding.util;

import com.apex.accountFunding.transaction.entity.Transaction;
import com.apex.accountFunding.transaction.entity.TransactionStatus;
import com.apex.accountFunding.wallet.entity.WalletOrder;

import java.time.LocalDateTime;

public class TransactionUtil {

    public static Transaction getTransaction(String paymentType, WalletOrder walletOrder, TransactionStatus status) {

        Transaction transaction = new Transaction();
        transaction.setWallet(walletOrder.getWallet());
        transaction.setAmount(walletOrder.getAmount());
        transaction.setReferenceId("TXN" + System.currentTimeMillis());
        transaction.setType("TRANSFER");
        transaction.setMethodType(paymentType);
        transaction.setStatus(status);
        transaction.setTransactionTime(LocalDateTime.now());

        return transaction;
    }
}
