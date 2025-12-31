package com.apex.accountFunding.wallet.controller;

import com.apex.accountFunding.wallet.dto.WalletDto;
import com.apex.accountFunding.wallet.entity.WalletOrder;
import com.apex.accountFunding.wallet.service.WalletService;
import com.razorpay.RazorpayException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import java.util.List;

@RestController
@RequestMapping("/wallets")
public class WalletController {
    private final WalletService walletService;

    public WalletController(WalletService walletService) {
        this.walletService = walletService;
    }


    @GetMapping("/{id}")
    public ResponseEntity<WalletDto> getWalletById(@PathVariable("id") Long walletId) {
        return walletService.getWalletById(walletId).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
    public ResponseEntity<WalletDto> updateWallet(@PathVariable("id") Long walletId, @RequestBody WalletDto walletDto) {
        return walletService.getWalletById(walletId).map(existing -> {
            walletDto.setWalletId(walletId);
            WalletDto updatedWallet = walletService.updateWallet(walletDto);
            return ResponseEntity.ok(updatedWallet);
        }).orElse(ResponseEntity.notFound().build());
    }


    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteWallet(@PathVariable("id") Long walletId) {
        if (walletService.getWalletById(walletId).isPresent()) {
            walletService.deleteWallet(walletId);
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }


    @GetMapping
    public ResponseEntity<List<WalletDto>> getAllWallets() {
        return ResponseEntity.ok(walletService.getAllWallets());
    }


    @GetMapping("/account/{accountId}")
    public ResponseEntity<List<WalletDto>> getWalletByAccountId(@PathVariable Long accountId) {
        System.out.println("Correct wallet controller is called man by the way.........");
        return ResponseEntity.ok(walletService.getWalletByAccountId(accountId));
    }

    @GetMapping("/{walletId}/fund")
    public ModelAndView fundWallet(@PathVariable Long walletId, @RequestParam Double amount, @RequestParam Long accountId) throws RazorpayException {
        WalletOrder order = walletService.createRazorpayOrder(walletId, amount, accountId);

        ModelAndView mav = new ModelAndView("razorpay");
        mav.addObject("orderId", order.getRazorpayOrderId());
        mav.addObject("amount", amount);
        mav.addObject("walletId", walletId);
        return mav;
    }

    @PostMapping("/{walletId}/deduct")
    public WalletDto deductFromWallet(@PathVariable Long walletId, @RequestParam Double amount) {
        return walletService.deductFromWallet(walletId, amount);
    }

    @PostMapping("/{walletId}/freeze")
    public WalletDto freezeWallet(@PathVariable Long walletId) {
        return walletService.freezeWallet(walletId);
    }

    @PostMapping("/{walletId}/unfreeze")
    public WalletDto unfreezeWallet(@PathVariable Long walletId) {
        return walletService.unfreezeWallet(walletId);
    }

    @GetMapping("/{walletId}/balance")
    public Double checkBalance(@PathVariable Long walletId) {
        return walletService.checkBalance(walletId);
    }

    @PostMapping
    public ResponseEntity<WalletDto> createWallet(@RequestParam Long accountId) {
        WalletDto createdWallet = walletService.createWallet(accountId);
        return ResponseEntity.ok(createdWallet);
    }
}
