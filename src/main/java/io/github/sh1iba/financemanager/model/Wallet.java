package io.github.sh1iba.financemanager.model;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class Wallet {
    private final String ownerLogin;
    private final List<Transaction> transactions;
    private final Map<UUID, Category> categories;
    private final Map<UUID, Budget> budgets;

    public Wallet(String ownerLogin) {
        this.ownerLogin = ownerLogin;
        this.transactions = new ArrayList<>();
        this.categories = new LinkedHashMap<>();
        this.budgets = new LinkedHashMap<>();
    }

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

    public void addTransaction(Transaction transaction) {
        transactions.add(transaction);
    }

    public void addCategory(Category category) {
        categories.put(category.getId(), category);
    }

    public void removeCategory(UUID categoryId) {
        categories.remove(categoryId);
        budgets.remove(categoryId);
    }

    public void setBudget(Budget budget) {
        throw new UnsupportedOperationException();
    }

    public void removeBudget(UUID categoryId) {
        throw new UnsupportedOperationException();
    }
}
