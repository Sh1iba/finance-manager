package io.github.sh1iba.financemanager.repository;

import io.github.sh1iba.financemanager.model.User;

import java.util.Optional;

public interface UserRepository {
    void save(User user);

    Optional<User> findByLogin(String login);

    boolean existsByLogin(String login);
}
