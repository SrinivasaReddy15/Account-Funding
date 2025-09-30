package com.apex.accountFunding.controller;

import com.apex.accountFunding.entity.Wallet;
import com.apex.accountFunding.entity.WalletOrder;
import com.apex.accountFunding.repository.WalletOrderRepository;
import com.apex.accountFunding.repository.WalletRepository;
import com.apex.accountFunding.util.ResponseStructure;
import com.razorpay.Utils;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;


@RestController
@RequestMapping("/api/webhook")
public class RazorpayWebhookController {

    @Autowired
    private WalletOrderRepository walletOrderRepository;

    @Autowired
    private WalletRepository walletRepository;

    @PostMapping
    public ResponseEntity<ResponseStructure<String>> handleWebhook(
            @RequestBody String payload,
            @RequestHeader("X-Razorpay-Signature") String razorpaySignature) {

        ResponseStructure<String> response = new ResponseStructure<>();

        try {
            String secret = "my_webhook_secret";


            boolean isValid = Utils.verifyWebhookSignature(payload, razorpaySignature, secret);
            if (!isValid) {
                response.setMessage("Invalid signature");
                response.setStatusCode(HttpStatus.BAD_REQUEST.value());
                return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
            }

            JSONObject event = new JSONObject(payload);
            String eventType = event.getString("event");

            if ("payment.captured".equals(eventType)) {
                JSONObject payment = event.getJSONObject("payload")
                        .getJSONObject("payment")
                        .getJSONObject("entity");
                String razorpayOrderId = payment.getString("order_id");
                double amount = payment.getDouble("amount") / 100.0;


                Optional<WalletOrder> optionalWalletOrder = walletOrderRepository.findByRazorpayOrderId(razorpayOrderId);
                if (optionalWalletOrder.isPresent()) {
                    optionalWalletOrder.get().setStatus("SUCCESS");
                    // ✅ Update Wallet balance
                    Wallet wallet = optionalWalletOrder.get().getWallet();
                    wallet.setBalance(wallet.getBalance() + amount);
                    walletRepository.save(wallet);
                }
            }

            response.setMessage("Webhook processed successfully");
            response.setStatusCode(HttpStatus.OK.value());
            response.setData("success");
            return new ResponseEntity<>(response, HttpStatus.OK);

        } catch (Exception e) {
            response.setMessage("Error processing webhook: " + e.getMessage());
            response.setStatusCode(HttpStatus.INTERNAL_SERVER_ERROR.value());
            response.setData("failure");
            return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}

