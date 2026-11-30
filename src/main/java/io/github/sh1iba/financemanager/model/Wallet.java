package io.github.sh1iba.financemanager.model;

import java.util.List;
import java.util.UUID;

public class Wallet {
    private final String ownerLogin;
    private final List<Transaction> transactions;
    private final Map<UUID, Category> categories;
    private final Map<UUID, Budget> budgets;

    public String getOwnerLogin() {
        return ownerLogin;
    }

    public List<Transaction> getTransactions() {
        return transactions;
    }

    public Map<UUID, Category> getCategories() {
        return categories;
    }

    public Map<UUID, Budget> getBudgets() {
        return budgets;
    }

    public void addTransaction(Transaction transaction);

    public void addCategory(Category category);

    public void removeCategory(UUID categoryId);

    public void setBudget(Budget budget);

    public void removeBudget(UUID categoryId);
}
