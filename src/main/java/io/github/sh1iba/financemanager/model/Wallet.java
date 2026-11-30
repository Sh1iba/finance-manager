package io.github.sh1iba.financemanager.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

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
        this(ownerLogin, List.of(), Map.of(), Map.of());
    }

    @JsonCreator
    public Wallet(
            @JsonProperty(value = "ownerLogin", required = true) String ownerLogin,
            @JsonProperty(value = "transactions", required = true) List<Transaction> transactions,
            @JsonProperty(value = "categories", required = true) Map<UUID, Category> categories,
            @JsonProperty(value = "budgets", required = true) Map<UUID, Budget> budgets
    ) {
        this.ownerLogin = ownerLogin;
        this.transactions = new ArrayList<>(transactions);
        this.categories = new LinkedHashMap<>(categories);
        this.budgets = new LinkedHashMap<>(budgets);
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
        budgets.put(budget.getCategoryId(), budget);
    }

    public void removeBudget(UUID categoryId) {
        budgets.remove(categoryId);
    }
}
