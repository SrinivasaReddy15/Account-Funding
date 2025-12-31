package com.apex.accountFunding.fundingIssue.repo;

import com.apex.accountFunding.fundingIssue.entity.FundingIssue;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface FundingIssueRepo extends JpaRepository<FundingIssue, Long> {

    Optional<FundingIssue> findByTransactionTransactionId(Long transactionId);

    Optional<FundingIssue> findByAgentAgentId(Long agenId);

    @Transactional
    void deleteByTransaction_Wallet_Id(Long walletId);
}
