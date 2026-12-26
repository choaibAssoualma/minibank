package com.minibank.transfer;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import com.minibank.account.AccountResponse;
import com.minibank.account.AccountService;
import com.minibank.account.CreateAccountRequest;
import com.minibank.account.InsufficientFundsException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@Testcontainers
class TransferIT {

    // Un vrai PostgreSQL dans Docker, créé avant les tests et supprimé après
    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:17");

    @Autowired
    private AccountService accountService;

    @Autowired
    private TransferService transferService;

    @Test
    void deplace_l_argent_d_un_compte_a_l_autre() {
        Long alice = createAccount("Alice", "100.00");
        Long bob = createAccount("Bob", "0.00");

        transferService.transfer(new TransferRequest(alice, bob, new BigDecimal("30.00")));

        assertThat(balanceOf(alice)).isEqualByComparingTo("70.00");
        assertThat(balanceOf(bob)).isEqualByComparingTo("30.00");
    }

    @Test
    void ne_change_rien_si_le_solde_est_insuffisant() {
        Long alice = createAccount("Alice", "10.00");
        Long bob = createAccount("Bob", "0.00");
        TransferRequest request = new TransferRequest(alice, bob, new BigDecimal("50.00"));

        assertThatThrownBy(() -> transferService.transfer(request))
                .isInstanceOf(InsufficientFundsException.class);

        assertThat(balanceOf(alice)).isEqualByComparingTo("10.00");
        assertThat(balanceOf(bob)).isEqualByComparingTo("0.00");
    }

    @Test
    void dix_virements_simultanes_ne_creent_pas_d_argent() throws Exception {
        Long alice = createAccount("Alice", "50.00");
        Long bob = createAccount("Bob", "0.00");
        TransferRequest request = new TransferRequest(alice, bob, new BigDecimal("10.00"));

        List<Future<TransferResponse>> results = new ArrayList<>();
        try (ExecutorService executor = Executors.newFixedThreadPool(10)) {
            for (int i = 0; i < 10; i++) {
                results.add(executor.submit(() -> transferService.transfer(request)));
            }
        }

        // 50 € disponibles, 10 demandes de 10 € : exactement 5 doivent passer
        int accepted = 0;
        for (Future<TransferResponse> result : results) {
            try {
                result.get();
                accepted++;
            } catch (ExecutionException e) {
                assertThat(e.getCause()).isInstanceOf(InsufficientFundsException.class);
            }
        }
        assertThat(accepted).isEqualTo(5);
        assertThat(balanceOf(alice)).isEqualByComparingTo("0.00");
        assertThat(balanceOf(bob)).isEqualByComparingTo("50.00");
    }

    private Long createAccount(String owner, String balance) {
        AccountResponse account = accountService.create(
                new CreateAccountRequest(owner, new BigDecimal(balance)));
        return account.id();
    }

    private BigDecimal balanceOf(Long accountId) {
        return accountService.findById(accountId).balance();
    }
}