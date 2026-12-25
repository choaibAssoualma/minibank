package com.minibank.account;

public class AccountNotFoundException  extends RuntimeException{
    public AccountNotFoundException(Long accountId) {
        super("Compte introuvable : " + accountId);
    }
}
