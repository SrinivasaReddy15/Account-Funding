package com.apex.accountFunding.fundingIssue.entity;

import com.apex.accountFunding.clientService.entity.ClientServiceAgent;
import com.apex.accountFunding.fundingIssue.enums.FundingIssueStatus;
import com.apex.accountFunding.transaction.entity.Transaction;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Getter
@Setter
public class FundingIssue {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long issueId;
    @OneToOne
    private Transaction transaction;
    @ManyToOne
    private ClientServiceAgent agent;
    private String issueDescription;
    private FundingIssueStatus issueStatus;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
