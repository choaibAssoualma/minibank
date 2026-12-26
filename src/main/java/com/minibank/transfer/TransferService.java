package com.minibank.transfer;


import com.minibank.account.Account;
import com.minibank.account.AccountNotFoundException;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RestController;
import com.minibank.account.AccountRepository;

@Service
public class TransferService {
    private final AccountRepository accountRepository;
    private final TransferRepository transferRepository;
    public TransferService(AccountRepository accountRepository,TransferRepository transferRepository){
        this.accountRepository=accountRepository;
        this.transferRepository=transferRepository;

    }

    @Transactional
    public TransferResponse transfer(TransferRequest request){
        if(request.fromAccountId().equals(request.toAccountId())){
            throw new SameAccountTransferException();}
        Long fromId = request.fromAccountId();
        Long toId = request.toAccountId();
        Account first = lock(Math.min(fromId, toId));
        Account second = lock(Math.max(fromId, toId));
        Account from = fromId < toId ? first : second;
        Account to = fromId < toId ? second : first;
        from.debit(request.amount());
        to.credit(request.amount());
        Transfer saved = transferRepository.save(new Transfer(fromId, toId, request.amount()));
        return TransferResponse.from(saved);
    }
    private Account lock(Long id) {
        return accountRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new AccountNotFoundException(id));
    }
}
