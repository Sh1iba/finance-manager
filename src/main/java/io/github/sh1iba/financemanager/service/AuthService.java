package io.github.sh1iba.financemanager.service;

import io.github.sh1iba.financemanager.model.User;

public interface AuthService {
    User register(String login, String password);

    User login(String login, String password);
}
