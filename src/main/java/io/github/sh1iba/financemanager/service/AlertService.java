package io.github.sh1iba.financemanager.service;

import io.github.sh1iba.financemanager.model.Wallet;

import java.math.BigDecimal;
import java.util.List;

public class AlertService {
    private final BudgetService budgetService;

    private static final BigDecimal WARNING_THRESHOLD =
            new BigDecimal("0.80");

    public AlertService(BudgetService budgetService) {
        this.budgetService = budgetService;
    }
    public List<String> checkBudgets(Wallet wallet) {
        throw new UnsupportedOperationException();
    }

    public List<String> checkBalance(Wallet wallet) {
        throw new UnsupportedOperationException();
    }

    public List<String> getAlerts(Wallet wallet) {
        throw new UnsupportedOperationException();
    }
}
