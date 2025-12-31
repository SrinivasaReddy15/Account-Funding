package com.apex.accountFunding.razorpay;

import com.apex.accountFunding.account.entity.Account;
import com.apex.accountFunding.account.repo.AccountRepository;
import com.apex.accountFunding.clientService.entity.ClientServiceAgent;
import com.apex.accountFunding.clientService.repository.ClientServiceAgentRepo;
import com.apex.accountFunding.fundingIssue.entity.FundingIssue;
import com.apex.accountFunding.fundingIssue.enums.FundingIssueStatus;
import com.apex.accountFunding.fundingIssue.repo.FundingIssueRepo;
import com.apex.accountFunding.transaction.entity.Transaction;
import com.apex.accountFunding.transaction.entity.TransactionStatus;
import com.apex.accountFunding.transaction.repo.TransactionRepo;
import com.apex.accountFunding.util.ResponseStructure;
import com.apex.accountFunding.util.TransactionUtil;
import com.apex.accountFunding.wallet.entity.Wallet;
import com.apex.accountFunding.wallet.entity.WalletOrder;
import com.apex.accountFunding.wallet.repository.WalletOrderRepository;
import com.apex.accountFunding.wallet.repository.WalletRepository;
import com.razorpay.Utils;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.concurrent.ThreadLocalRandom;


@RestController
@RequestMapping("/api/webhook")
public class RazorpayWebhookController {

    @Autowired
    private WalletOrderRepository walletOrderRepository;

    @Autowired
    private WalletRepository walletRepository;

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private TransactionRepo transactionRepo;

    @Autowired
    private FundingIssueRepo fundingIssueRepo;


    @Autowired
    private ClientServiceAgentRepo clientServiceAgentRepo;


    @Value("${razorpay.webhook.secret}")
    private String secret;


    @PostMapping("/handleWebhook")
    public ResponseEntity<ResponseStructure<String>> handleWebhook(
            @RequestBody String payload,
            @RequestHeader("X-Razorpay-Signature") String razorpaySignature) {

        ResponseStructure<String> response = new ResponseStructure<>();

        System.out.println("I am in razorpay webhook controller");
        try {


            boolean isValid = Utils.verifyWebhookSignature(payload, razorpaySignature, secret);

            if (!isValid) {
                response.setMessage("Invalid signature");
                response.setStatusCode(HttpStatus.BAD_REQUEST.value());
                return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
            }

            System.out.println("Webhook called in try ");

            JSONObject event = new JSONObject(payload);
            String eventType = event.getString("event");

            JSONObject payment = event.getJSONObject("payload")
                    .getJSONObject("payment")
                    .getJSONObject("entity");

            String razorpayOrderId = payment.getString("order_id");
            Optional<WalletOrder> optionalWalletOrder =
                    walletOrderRepository.findByRazorpayOrderId(razorpayOrderId);
            String paymentType = payment.getString("method");


            if ("payment.captured".equals(eventType)) {
                if (optionalWalletOrder.isPresent()) {
                    WalletOrder order = optionalWalletOrder.get();

                    if ("SUCCESS".equals(order.getStatus())) {
                        response.setMessage("Order already processed");
                        response.setStatusCode(HttpStatus.OK.value());
                        response.setData("duplicate");
                        return new ResponseEntity<>(response, HttpStatus.OK);
                    }

                    order.setStatus("SUCCESS");

                    Wallet wallet = order.getWallet();
                    Account acc = order.getAccount();
                    double amount = order.getAmount();


                    if (acc.getBalance() < amount) {
                        throw new RuntimeException("Insufficient balance in linked account");
                    }
                    System.out.println("amount before deduct" + acc.getBalance());
                    acc.setBalance(acc.getBalance() - amount);
                    accountRepository.save(acc);
                    System.out.println("amount after deduct" + acc.getBalance());

                    wallet.setBalance(wallet.getBalance() + amount);
                    walletRepository.save(wallet);
                    walletOrderRepository.save(order);


                    Transaction transaction = TransactionUtil.getTransaction(paymentType, optionalWalletOrder.get(), TransactionStatus.SUCCESS);
                    transactionRepo.save(transaction);
                }
            } else if ("payment.failed".equals(eventType)) {
                Transaction transaction = TransactionUtil.getTransaction(paymentType, optionalWalletOrder.get(), TransactionStatus.FAILED);
                transactionRepo.save(transaction);

                int randomAgentId = ThreadLocalRandom.current().nextInt(1, 11);
                ClientServiceAgent agent = clientServiceAgentRepo
                        .findById((long) randomAgentId)
                        .orElseThrow(() -> new RuntimeException("Agent not found"));

                FundingIssue issue = new FundingIssue();
                issue.setTransaction(transaction);
                issue.setAgent(agent);
                issue.setIssueDescription("Payment failed");
                issue.setIssueStatus(FundingIssueStatus.OPEN);
                issue.setCreatedAt(LocalDateTime.now());
                fundingIssueRepo.save(issue);
            }

            response.setMessage("Webhook processed successfully");
            response.setStatusCode(HttpStatus.OK.value());
            response.setData("success");
            return new ResponseEntity<>(response, HttpStatus.OK);

        } catch (Exception e) {
            response.setMessage("Error processing webhook: " + e.getMessage());
            response.setStatusCode(HttpStatus.INTERNAL_SERVER_ERROR.value());
            response.setData("failure");
            System.out.println("Payment failed i am in catch block man by the way");
            return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
        }


    }
}