package com.apex.accountFunding.service;


import com.apex.accountFunding.entity.*;
import com.apex.accountFunding.enums.*;
import com.apex.accountFunding.exception.AccountDetailsNotFoundException;
import com.apex.accountFunding.exception.InsufficientBalanceInAccount;
import com.apex.accountFunding.repository.*;
import com.apex.accountFunding.util.ReferenceIdGenerator;
import com.apex.accountFunding.util.ResponseStructure;
import com.razorpay.Order;
import com.razorpay.RazorpayClient;
import com.razorpay.Utils;
import lombok.AllArgsConstructor;
import org.json.JSONObject;
import org.springframework.http.HttpStatus;
import org.springframework.http.ReactiveHttpInputMessage;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import javax.security.auth.login.AccountNotFoundException;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;
import java.util.Optional;

@Service
@AllArgsConstructor
public class WalletService {

    private final WalletRepository walletRepository;

    private final TransactionRepo transactionRepo;

    private final FundingIssueRepo fundingIssueRepo;

    private final FundingIssueService fundingIssueService;

    private final AccountRepository accountRepository;

    private final WalletOrderRepository walletOrderRepository;

    public Wallet createWallet(Long accountId) {
       Optional<Account> account = accountRepository.findById(accountId);
        if(account.isPresent()) {
            Wallet wallet = new Wallet();
            wallet.setAccount(account.get());
            wallet.setCreatedAt(LocalDateTime.now());
            wallet.setUpdatedAt(LocalDateTime.now());
            wallet.setStatus(WalletStatus.ACTIVE);
            wallet.setBalance(0.0);
            return walletRepository.save(wallet);
        }else{
            throw  new AccountDetailsNotFoundException("Account Not Found");
        }
    }

    public Optional<Wallet> getWalletById(Long walletId) {
        return walletRepository.findById(walletId);
    }

    public Wallet updateWallet(Wallet wallet) {
        wallet.setUpdatedAt(LocalDateTime.now());
        return walletRepository.save(wallet);
    }

    public void deleteWallet(Long walletId) {
        walletRepository.deleteById(walletId);
    }

    public List<Wallet> getAllWallets() {
        return walletRepository.findAll();
    }

    public List<Wallet> getWalletsByAccountId(Long accountId) {
        return walletRepository.findByAccount_AccountId(accountId);
    }

    public ResponseEntity<ResponseStructure<WalletOrder>> fundWallet(Long walletId, Double amount, FundingMethod method) {
        Wallet wallet = walletRepository.findById(walletId)
                .orElseThrow(() -> new RuntimeException("Wallet not found"));

        try {
            RazorpayClient razorpayClient = new RazorpayClient("rzp_test_RLNlHgXlyIkihn", "e5OEkJqzY5a4UMsEVcntpDq8");
            JSONObject orderRequest = new JSONObject();
            orderRequest.put("amount", amount * 100);
            orderRequest.put("currency", "INR");
            orderRequest.put("receipt", "wallet_" + walletId + "_" + System.currentTimeMillis());
            orderRequest.put("payment_capture", 1);

            Order razorpayOrder = razorpayClient.Orders.create(orderRequest);

            WalletOrder walletOrder = new WalletOrder();
            walletOrder.setRazorpayOrderId(razorpayOrder.get("id"));
            walletOrder.setWallet(wallet);
            walletOrder.setAmount(amount);
            walletOrder.setCurrency("INR");
            walletOrder.setStatus("CREATED");
            walletOrder.setCreatedAt(new Date());

            walletOrderRepository.save(walletOrder);

            ResponseStructure<WalletOrder> responseStructure = new ResponseStructure<>();
            responseStructure.setMessage("Order created successfully");
            responseStructure.setData(walletOrder);
            responseStructure.setStatusCode(HttpStatus.OK.value());

            return new ResponseEntity<>(responseStructure, HttpStatus.OK);

        } catch (Exception e) {
            ResponseStructure<WalletOrder> responseStructure = new ResponseStructure<>();
            responseStructure.setMessage("Failed to create order: " + e.getMessage());
            responseStructure.setStatusCode(HttpStatus.INTERNAL_SERVER_ERROR.value());
            return new ResponseEntity<>(responseStructure, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    public Wallet deductFromWallet(Long walletId, Double amount) {
        Wallet wallet = walletRepository.findById(walletId)
                .orElseThrow(() -> new RuntimeException("Wallet not found"));

        if (wallet.getBalance() < amount) {
            throw new RuntimeException("Insufficient balance");
        }
        wallet.setBalance(wallet.getBalance() - amount);
        // optionally log Transaction
        return walletRepository.save(wallet);
    }

    public Wallet freezeWallet(Long walletId) {
        Wallet wallet = walletRepository.findById(walletId)
                .orElseThrow(() -> new RuntimeException("Wallet not found"));

        wallet.setStatus(WalletStatus.FROZEN);
        return walletRepository.save(wallet);
    }

    public Wallet unfreezeWallet(Long walletId) {
        Wallet wallet = walletRepository.findById(walletId)
                .orElseThrow(() -> new RuntimeException("Wallet not found"));

        wallet.setStatus(WalletStatus.ACTIVE);
        return walletRepository.save(wallet);
    }

    public Double checkBalance(Long walletId) {
        Wallet wallet = walletRepository.findById(walletId)
                .orElseThrow(() -> new RuntimeException("Wallet not found"));
        return wallet.getBalance();
    }


}
