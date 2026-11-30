package io.github.sh1iba.financemanager.infrastructure;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.github.sh1iba.financemanager.model.Wallet;
import io.github.sh1iba.financemanager.repository.WalletRepository;

import java.nio.file.Path;
import java.util.Optional;

public class JsonWalletRepository implements WalletRepository {
    private final Path dataDirectory;
    private final ObjectMapper objectMapper;

    public JsonWalletRepository(Path dataDirectory, ObjectMapper objectMapper) {
        this.dataDirectory = dataDirectory;
        this.objectMapper = objectMapper;
    }

    public void save(Wallet wallet) {
        throw new UnsupportedOperationException();
    }

    public Optional<Wallet> findByLogin(String login) {
        throw new UnsupportedOperationException();
    }

    private Path resolveWalletPath(String login) {
        throw new UnsupportedOperationException();
    }
}
