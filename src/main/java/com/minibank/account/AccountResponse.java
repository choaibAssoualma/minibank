package com.minibank.account;

import java.math.BigDecimal;

public record AccountResponse(Long id, String owner, BigDecimal balance) {

    static AccountResponse from(Account account) {
        return new AccountResponse(account.getId(), account.getOwner(), account.getBalance());
    }
}