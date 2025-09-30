package com.apex.accountFunding.repository;

import com.apex.accountFunding.entity.Wallet;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface WalletRepository extends JpaRepository<Wallet, Long> {
    List<Wallet> findByAccount_AccountId(Long accountId);
}