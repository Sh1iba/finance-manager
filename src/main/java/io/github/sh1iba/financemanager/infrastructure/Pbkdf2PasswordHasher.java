package io.github.sh1iba.financemanager.infrastructure;

import io.github.sh1iba.financemanager.utils.PasswordHasher;

public class Pbkdf2PasswordHasher implements PasswordHasher {

    public String hash(String password) {
        throw new UnsupportedOperationException();
    }

    public boolean verify(String password, String hash) {
        throw new UnsupportedOperationException();
    }
}
