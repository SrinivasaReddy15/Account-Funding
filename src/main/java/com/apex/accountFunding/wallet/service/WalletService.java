package com.apex.accountFunding.wallet.service;


import com.apex.accountFunding.account.entity.Account;
import com.apex.accountFunding.account.exception.AccountDetailsNotFoundException;
import com.apex.accountFunding.account.repo.AccountRepository;
import com.apex.accountFunding.fundingIssue.enums.FundingMethod;
import com.apex.accountFunding.fundingIssue.repo.FundingIssueRepo;
import com.apex.accountFunding.fundingIssue.service.FundingIssueService;
import com.apex.accountFunding.transaction.repo.TransactionRepo;
import com.apex.accountFunding.util.ResponseStructure;
import com.apex.accountFunding.wallet.dto.WalletDto;
import com.apex.accountFunding.wallet.dto.WalletOrderDto;
import com.apex.accountFunding.wallet.entity.Wallet;
import com.apex.accountFunding.wallet.entity.WalletOrder;
import com.apex.accountFunding.wallet.enums.WalletStatus;
import com.apex.accountFunding.wallet.repository.WalletOrderRepository;
import com.apex.accountFunding.wallet.repository.WalletRepository;
import com.razorpay.Order;
import com.razorpay.RazorpayClient;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import org.json.JSONObject;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@AllArgsConstructor
public class WalletService {

    private final WalletRepository walletRepository;

    private final TransactionRepo transactionRepository;

    private final FundingIssueRepo fundingIssueRepository;

    private final FundingIssueService fundingIssueService;

    private final AccountRepository accountRepository;

    private final WalletOrderRepository walletOrderRepository;

    // ------------------ DTO MAPPERS ------------------



    private WalletDto mapToDto(Wallet wallet) {

        WalletDto dto = new WalletDto();
        dto.setWalletId(wallet.getWalletId());
        dto.setAccountId(wallet.getAccount().getAccountId());
        dto.setBalance(wallet.getBalance());
        dto.setStatus(wallet.getStatus().name());
        dto.setCreatedAt(wallet.getCreatedAt());
        dto.setUpdatedAt(wallet.getUpdatedAt());
        return dto;
    }

    private Wallet mapToEntity(WalletDto dto) {
        Wallet wallet = new Wallet();
        wallet.setWalletId(dto.getWalletId());
        wallet.setBalance(dto.getBalance());
        wallet.setStatus(WalletStatus.valueOf(dto.getStatus()));
        wallet.setCreatedAt(dto.getCreatedAt());
        wallet.setUpdatedAt(dto.getUpdatedAt());
        return wallet;
    }

    public WalletDto createWallet(Long accountId) {
        Optional<Account> account = accountRepository.findById(accountId);
        if (account.isPresent()) {

            // Create Entity (not DTO)
            Wallet wallet = new Wallet();
            wallet.setAccount(account.get());
            wallet.setCreatedAt(LocalDateTime.now());
            wallet.setUpdatedAt(LocalDateTime.now());
            wallet.setStatus(WalletStatus.ACTIVE);
            wallet.setBalance(0.0);

            Wallet savedWallet = walletRepository.save(wallet);

            // Convert Entity -> DTO
            WalletDto dto = new WalletDto();
            dto.setWalletId(savedWallet.getWalletId());
            dto.setAccountId(savedWallet.getAccount().getAccountId());
            dto.setBalance(savedWallet.getBalance());
            dto.setStatus(savedWallet.getStatus().name());
            dto.setCreatedAt(savedWallet.getCreatedAt());
            dto.setUpdatedAt(savedWallet.getUpdatedAt());

            return dto;
        } else {
            throw new AccountDetailsNotFoundException("Account Not Found");
        }
    }

    public Optional<WalletDto> getWalletById(Long walletId) {
        Wallet wallet = walletRepository.findById(walletId)
                .orElseThrow(() -> new RuntimeException("Wallet not found"));

        WalletDto dto = new WalletDto();
        dto.setWalletId(wallet.getWalletId());
        dto.setAccountId(wallet.getAccount().getAccountId());
        dto.setBalance(wallet.getBalance());
        dto.setStatus(wallet.getStatus().name());
        dto.setCreatedAt(wallet.getCreatedAt());
        dto.setUpdatedAt(wallet.getUpdatedAt());

        List<WalletOrderDto> orderDtos = wallet.getOrders().stream()
                .map(order -> {
                    WalletOrderDto o = new WalletOrderDto();
                    o.setId(order.getId());
                    o.setRazorpayOrderId(order.getRazorpayOrderId());
                    o.setAmount(order.getAmount());
                    o.setCurrency(order.getCurrency());
                    o.setStatus(order.getStatus());
                    o.setCreatedAt(order.getCreatedAt());
                    return o;
                })
                .toList();

        dto.setOrders(orderDtos);

        return Optional.of(dto);
    }

    public WalletDto updateWallet(WalletDto walletDto) {
        Wallet wallet = walletRepository.findById(walletDto.getWalletId())
                .orElseThrow(() -> new RuntimeException("Wallet not found"));

        wallet.setBalance(walletDto.getBalance());
        wallet.setStatus(WalletStatus.valueOf(walletDto.getStatus()));
        wallet.setUpdatedAt(LocalDateTime.now());

        Wallet updated = walletRepository.save(wallet);
        return mapToDto(updated);
    }

    //        walletRepository.deleteById(walletId);
    @Transactional
    public void deleteWallet(Long walletId) {
        fundingIssueRepository.deleteByTransaction_Wallet_Id(walletId);
        transactionRepository.deleteByWallet_Id(walletId);
        walletRepository.deleteById(walletId);
    }


    public List<WalletDto> getAllWallets() {
        return walletRepository.findAll()
                .stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    public List<WalletDto> getWalletByAccountId(Long accountId) {
        return walletRepository.findByAccount_AccountId(accountId)
                .stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    public ResponseEntity<ResponseStructure<WalletOrder>> fundWallet(Long walletId, Double amount, FundingMethod method) {
        Wallet wallet = walletRepository.findById(walletId)
                .orElseThrow(() -> new RuntimeException("Wallet not found"));

        try {
            RazorpayClient razorpayClient = new RazorpayClient("rzp_test_RxtfJsvLKV4k0H", "EGYgZ2s1z9N5uY9lQD6JkHk9");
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
            walletOrder.setStatus("FAILED");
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

    public WalletDto deductFromWallet(Long walletId, Double amount) {
        Wallet wallet = walletRepository.findById(walletId)
                .orElseThrow(() -> new RuntimeException("Wallet not found"));

        if (wallet.getBalance() < amount) {
            throw new RuntimeException("Insufficient balance");
        }
        wallet.setBalance(wallet.getBalance() - amount);
        // optionally log Transaction
        return mapToDto(walletRepository.save(wallet));
    }

    public WalletDto freezeWallet(Long walletId) {
        Wallet wallet = walletRepository.findById(walletId)
                .orElseThrow(() -> new RuntimeException("Wallet not found"));

        wallet.setStatus(WalletStatus.FROZEN);
        return mapToDto(walletRepository.save(wallet));
    }

    public WalletDto unfreezeWallet(Long walletId) {
        Wallet wallet = walletRepository.findById(walletId)
                .orElseThrow(() -> new RuntimeException("Wallet not found"));

        wallet.setStatus(WalletStatus.ACTIVE);
        wallet.setUpdatedAt(LocalDateTime.now());

        return mapToDto(walletRepository.save(wallet));
    }

    public Double checkBalance(Long walletId) {
        Wallet wallet = walletRepository.findById(walletId)
                .orElseThrow(() -> new RuntimeException("Wallet not found"));
        return wallet.getBalance();
    }

    public WalletOrder createRazorpayOrder(Long walletId, Double amount, Long accountId) {

        System.out.println("Wallet " + walletId);
        System.out.println("Account " + accountId);
        // 1. Fetch Wallet
        Wallet wallet = walletRepository.findById(walletId)
                .orElseThrow(() -> new RuntimeException("Wallet not found"));

        // 2. Fetch Account
        Account acc = accountRepository.findById(accountId)
                .orElseThrow(() -> new RuntimeException("Account not found"));

        // 3. Check available balance
        if (acc.getBalance() < amount) {
            throw new RuntimeException("Insufficient balance in account");
        }

        try {
            RazorpayClient client = new RazorpayClient("rzp_test_RtPw7CJK67hBw7", "olAj6NzITSIDEvZaj3TZ6TN9");

            // 5. Prepare Razorpay Order Request
            JSONObject req = new JSONObject();
            req.put("amount", amount * 100);   // Razorpay uses paise
            req.put("currency", "INR");
            req.put("receipt", "wallet_txn_" + walletId + "_" + System.currentTimeMillis());

            // 6. Create order in Razorpay
            Order razorOrder = client.Orders.create(req);

            // 7. Save WalletOrder in DB
            WalletOrder walletOrder = new WalletOrder();
            walletOrder.setRazorpayOrderId(razorOrder.get("id"));
            walletOrder.setWallet(wallet);
            walletOrder.setAccount(acc);
            walletOrder.setAmount(amount);
            walletOrder.setCurrency("INR");
            walletOrder.setStatus("FAILED");
            walletOrder.setCreatedAt(new Date());

            walletOrderRepository.save(walletOrder);

            return walletOrder;

        } catch (Exception e) {
            throw new RuntimeException("Failed to create Razorpay Order: " + e.getMessage(), e);
        }
    }


}
