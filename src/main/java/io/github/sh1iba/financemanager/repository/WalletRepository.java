package io.github.sh1iba.financemanager.repository;

import io.github.sh1iba.financemanager.model.Wallet;

import java.util.Optional;

public interface WalletRepository {
    void save(Wallet wallet);

    void saveTransfer(Wallet sender, Wallet recipient);

    Optional<Wallet> findByLogin(String login);
}
