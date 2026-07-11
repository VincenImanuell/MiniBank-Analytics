package com.minibank.bankinganalytics;

import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Service
public class AccountService {
    
    private final AccountRepository accountRepository;
    private final UserRepository userRepository;

    public AccountService(AccountRepository accountRepository, UserRepository userRepository) {
    this.accountRepository = accountRepository;
    this.userRepository = userRepository;
}

    public Account createAccount(String username, String accountNumber) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User tidak ditemukan"));

        Account account = new Account();
        account.setUser(user);
        account.setAccountNumber(accountNumber);
        account.setBalance(BigDecimal.ZERO);
        account.setCreatedAt(LocalDateTime.now());

        return accountRepository.save(account);
    }

    public Account getAccount(String accountNumber) {
    return accountRepository.findByAccountNumber(accountNumber)
            .orElseThrow(() -> new RuntimeException("Akun tidak ditemukan"));
    }

}