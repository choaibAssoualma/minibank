package com.minibank.account;

public class InsufficientFundsException  extends  RuntimeException{
    public InsufficientFundsException(long accountId) {
        super("Solde insuffisant sur le compte "+accountId);
    }
}
