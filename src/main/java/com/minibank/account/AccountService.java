package com.minibank.account;

import org.springframework.stereotype.Service;

import jakarta.transaction.Transactional;

@Service
public class AccountService {
    private final AccountRepository accountRepository;
    public AccountService(AccountRepository accountRepository){
        this.accountRepository = accountRepository;
    }

    @Transactional
    public AccountResponse create(CreateAccountRequest request){
        Account account = new Account(request.owner(), request.initialBalance());
        return AccountResponse.from(accountRepository.save(account));
    }

    @Transactional
    public AccountResponse findById(Long id) {
        return accountRepository.findById(id)
                .map(AccountResponse::from)
                .orElseThrow(() -> new AccountNotFoundException(id));
    }

}
