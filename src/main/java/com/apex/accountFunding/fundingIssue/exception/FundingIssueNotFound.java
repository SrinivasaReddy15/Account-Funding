package com.apex.accountFunding.fundingIssue.exception;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@AllArgsConstructor
@Getter
@Setter
public class FundingIssueNotFound extends RuntimeException {
    private String message;
}
