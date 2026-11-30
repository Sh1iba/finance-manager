package io.github.sh1iba.financemanager.infrastructure;

import io.github.sh1iba.financemanager.model.Wallet;
import io.github.sh1iba.financemanager.utils.WalletSnapshotStorage;

import java.nio.file.Path;

public class JsonWalletSnapshotStorage implements WalletSnapshotStorage {
    public void exportWallet(Wallet wallet, Path path) {
        throw new UnsupportedOperationException();
    }

    public Wallet importWallet(Path path) {
        throw new UnsupportedOperationException();
    }
}
