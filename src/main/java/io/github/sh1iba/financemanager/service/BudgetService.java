package io.github.sh1iba.financemanager.service;

import io.github.sh1iba.financemanager.dto.BudgetStatus;
import io.github.sh1iba.financemanager.exception.FinanceException;
import io.github.sh1iba.financemanager.model.Budget;
import io.github.sh1iba.financemanager.model.Transaction;
import io.github.sh1iba.financemanager.model.TransactionType;
import io.github.sh1iba.financemanager.model.Wallet;
import io.github.sh1iba.financemanager.validation.InputValidator;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.UUID;

public class BudgetService {
    private final WalletService walletService;

    public BudgetService(WalletService walletService) {
        this.walletService = walletService;
    }

    public void setBudget(Wallet wallet, String category, BigDecimal limit) {
        InputValidator.validateBudget(limit);
        UUID categoryId = walletService.findCategory(wallet, category, TransactionType.EXPENSE).getId();
        wallet.setBudget(new Budget(categoryId, limit));
    }

    public void removeBudget(Wallet wallet, String category) {
        UUID categoryId = walletService.findCategory(wallet, category, TransactionType.EXPENSE).getId();
        wallet.removeBudget(categoryId);
    }

    public BigDecimal getSpent(Wallet wallet, UUID categoryId) {
        return wallet.getTransactions().stream()
                .filter(transaction -> transaction.getType() == TransactionType.EXPENSE)
                .filter(transaction -> transaction.getCategoryId().equals(categoryId))
                .map(Transaction::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public BigDecimal getRemainingBudget(Wallet wallet, UUID categoryId) {
        Budget budget = wallet.getBudgets().get(categoryId);
        if (budget == null) {
            throw new FinanceException("Для категории не установлен бюджет.");
        }
        return budget.getLimit().subtract(getSpent(wallet, categoryId));
    }

    public List<BudgetStatus> getBudgetStatuses(Wallet wallet) {
        return wallet.getBudgets().values().stream()
                .map(budget -> getBudgetStatus(wallet, budget))
                .toList();
    }

    private BudgetStatus getBudgetStatus(Wallet wallet, Budget budget) {
        UUID categoryId = budget.getCategoryId();
        BigDecimal limit = budget.getLimit();
        BigDecimal spent = getSpent(wallet, categoryId);
        BigDecimal usagePercent = limit.signum() == 0 ? null
                : spent.movePointRight(2).divide(limit, 2, RoundingMode.HALF_UP);
        return new BudgetStatus(wallet.getCategories().get(categoryId).getName(),
                limit, spent, limit.subtract(spent), usagePercent);
    }
}
