package com.apex.accountFunding.wallet.repository;

import com.apex.accountFunding.wallet.entity.WalletOrder;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface WalletOrderRepository extends JpaRepository<WalletOrder, Long> {
    Optional<WalletOrder> findByRazorpayOrderId(String razorpayOrderId);
}
