package io.github.sh1iba.financemanager.validation;

import io.github.sh1iba.financemanager.exception.FinanceException;

import java.math.BigDecimal;
import java.time.LocalDate;

public final class InputValidator {
    private InputValidator() {
    }

    public static void validateAmount(BigDecimal amount) {
        if (amount == null || amount.signum() <= 0) {
            throw new FinanceException("Сумма операции должна быть больше нуля.");
        }
    }

    public static void validateBudget(BigDecimal limit) {
        if (limit == null || limit.signum() < 0) {
            throw new FinanceException("Бюджет должен быть задан и не может быть отрицательным.");
        }
    }

    public static void validateLogin(String login) {
        if (login == null || login.isBlank()) {
            throw new FinanceException("Введите логин.");
        }
    }

    public static void validatePassword(String password) {
        if (password == null || password.isBlank()) {
            throw new FinanceException("Введите пароль.");
        }
    }

    public static void validateCategoryName(String name) {
        if (name == null || name.isBlank()) {
            throw new FinanceException("Введите название категории.");
        }
    }

    public static void validatePeriod(LocalDate from, LocalDate to) {
        if (from != null && to != null && from.isAfter(to)) {
            throw new FinanceException("Дата начала периода должна быть раньше даты окончания или совпадать с ней.");
        }
    }
}
