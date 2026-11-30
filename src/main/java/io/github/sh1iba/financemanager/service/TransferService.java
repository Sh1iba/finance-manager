package io.github.sh1iba.financemanager.service;

import io.github.sh1iba.financemanager.model.Wallet;
import io.github.sh1iba.financemanager.repository.UserRepository;
import io.github.sh1iba.financemanager.repository.WalletRepository;

import java.math.BigDecimal;

public class TransferService {
    private final UserRepository userRepository;

    private final WalletRepository walletRepository;

    private final WalletService walletService;

    public TransferService(
            UserRepository userRepository,
            WalletRepository walletRepository,
            WalletService walletService
    ) {
        this.userRepository = userRepository;
        this.walletRepository = walletRepository;
        this.walletService = walletService;
    }

    public void transfer(
            Wallet sender,
            String recipientLogin,
            BigDecimal amount
    ) {
        throw new UnsupportedOperationException();
    }

}
