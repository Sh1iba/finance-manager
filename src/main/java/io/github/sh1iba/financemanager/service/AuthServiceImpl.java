package io.github.sh1iba.financemanager.service;

import io.github.sh1iba.financemanager.exception.FinanceException;
import io.github.sh1iba.financemanager.model.User;
import io.github.sh1iba.financemanager.repository.UserRepository;
import io.github.sh1iba.financemanager.utils.PasswordHasher;
import io.github.sh1iba.financemanager.validation.InputValidator;

public class AuthServiceImpl implements AuthService {
    private final UserRepository users;
    private final PasswordHasher hasher;

    public AuthServiceImpl(UserRepository users, PasswordHasher hasher) {
        this.users = users;
        this.hasher = hasher;
    }

    @Override
    public synchronized User register(String login, String password) {
        InputValidator.validateLogin(login);
        InputValidator.validatePassword(password);
        String username = login.strip();
        if (users.existsByLogin(username)) {
            throw new FinanceException("Этот логин уже занят.");
        }
        User user = new User(username, hasher.hash(password));
        users.save(user);
        return user;
    }

    @Override
    public User login(String login, String password) {
        InputValidator.validateLogin(login);
        InputValidator.validatePassword(password);
        return users.findByLogin(login.strip())
                .filter(user -> hasher.verify(password, user.getPasswordHash()))
                .orElseThrow(() -> new FinanceException("Неверный логин или пароль."));
    }
}
