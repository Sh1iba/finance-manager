package io.github.sh1iba.financemanager.infrastructure;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.github.sh1iba.financemanager.model.User;
import io.github.sh1iba.financemanager.repository.UserRepository;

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
    }

    public void save(User user) {
        throw new UnsupportedOperationException();
    }

    public Optional<User> findByLogin(String login) {
        throw new UnsupportedOperationException();
    }

    public boolean existsByLogin(String login) {
        throw new UnsupportedOperationException();
    }

    private void loadFromFile() {
        throw new UnsupportedOperationException();
    }

    private void saveToFile() {
        throw new UnsupportedOperationException();
    }

}
