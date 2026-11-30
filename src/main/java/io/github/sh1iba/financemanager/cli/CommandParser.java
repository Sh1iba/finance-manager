package io.github.sh1iba.financemanager.cli;

import io.github.sh1iba.financemanager.exception.FinanceException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class CommandParser {
    public List<String> parse(String input) {
        throw new UnsupportedOperationException();
    }

    public BigDecimal parseAmount(String input) {
        try {
            return new BigDecimal(input.strip().replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new FinanceException("Введите сумму числом, например 250.50 или 250,50.", e);
        }
    }

    public LocalDate parseDate(String input) {
        throw new UnsupportedOperationException();
    }
}
