package io.github.sh1iba.financemanager.infrastructure;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.github.sh1iba.financemanager.exception.FinanceException;
import io.github.sh1iba.financemanager.model.User;
import io.github.sh1iba.financemanager.repository.UserRepository;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public class JsonUserRepository implements UserRepository {
    private final Map<String, User> users;
    private final Path filePath;
    private final ObjectMapper objectMapper;

    public JsonUserRepository(Path filePath, ObjectMapper objectMapper) {
        this.filePath = filePath;
        this.objectMapper = objectMapper;
        this.users = new HashMap<>();
        loadFromFile();
    }

    @Override
    public synchronized void save(User user) {
        Map<String, User> updated = new HashMap<>(users);
        updated.put(user.getLogin(), user);
        try {
            JsonFiles.write(objectMapper, filePath, updated);
        } catch (IOException e) {
            throw new FinanceException("Не удалось сохранить пользователей.", e);
        }
        users.put(user.getLogin(), user);
    }

    @Override
    public synchronized Optional<User> findByLogin(String login) {
        return Optional.ofNullable(users.get(login));
    }

    @Override
    public synchronized boolean existsByLogin(String login) {
        return users.containsKey(login);
    }

    private void loadFromFile() {
        if (Files.notExists(filePath)) {
            return;
        }
        try {
            Map<String, User> stored = objectMapper.readValue(filePath.toFile(), new TypeReference<>() {});
            if (stored == null) {
                throw new FinanceException("Файл пользователей не содержит данных.");
            }
            users.putAll(stored);
        } catch (IOException e) {
            throw new FinanceException("Не удалось загрузить пользователей.", e);
        }
    }

}
