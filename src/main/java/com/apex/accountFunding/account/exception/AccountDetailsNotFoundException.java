package com.apex.accountFunding.account.exception;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class AccountDetailsNotFoundException extends RuntimeException {
    private String message;
}
