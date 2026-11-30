package io.github.sh1iba.financemanager.utils;

import io.github.sh1iba.financemanager.model.Wallet;

import java.nio.file.Path;

public interface WalletSnapshotStorage {

    void exportWallet(Wallet wallet, Path path);

    Wallet importWallet(Path path);
}
