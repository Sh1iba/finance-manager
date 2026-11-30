package io.github.sh1iba.financemanager.infrastructure;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.github.sh1iba.financemanager.exception.FinanceException;
import io.github.sh1iba.financemanager.model.Wallet;
import io.github.sh1iba.financemanager.repository.WalletRepository;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.Optional;

public class JsonWalletRepository implements WalletRepository {
    private final Path dataDirectory;
    private final ObjectMapper objectMapper;

    public JsonWalletRepository(Path dataDirectory, ObjectMapper objectMapper) {
        this.dataDirectory = dataDirectory;
        this.objectMapper = objectMapper;
    }

    @Override
    public void save(Wallet wallet) {
        try {
            JsonFiles.write(objectMapper, resolveWalletPath(wallet.getOwnerLogin()), wallet);
        } catch (IOException e) {
            throw new FinanceException("Не удалось сохранить кошелёк.", e);
        }
    }

    @Override
    public Optional<Wallet> findByLogin(String login) {
        Path path = resolveWalletPath(login);
        if (Files.notExists(path)) {
            return Optional.empty();
        }
        try {
            Wallet wallet = objectMapper.readValue(path.toFile(), Wallet.class);
            if (wallet == null || !login.equals(wallet.getOwnerLogin())) {
                throw new FinanceException("Данные кошелька не соответствуют пользователю.");
            }
            return Optional.of(wallet);
        } catch (IOException e) {
            throw new FinanceException("Не удалось загрузить кошелёк.", e);
        }
    }

    private Path resolveWalletPath(String login) {
        try {
            byte[] hash = MessageDigest.getInstance("SHA-256").digest(login.getBytes(StandardCharsets.UTF_8));
            return dataDirectory.resolve(HexFormat.of().formatHex(hash) + ".json");
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 недоступен.", e);
        }
    }
}
