package io.github.sh1iba.financemanager.service;

import io.github.sh1iba.financemanager.exception.FinanceException;
import io.github.sh1iba.financemanager.model.Category;
import io.github.sh1iba.financemanager.model.Transaction;
import io.github.sh1iba.financemanager.model.TransactionType;
import io.github.sh1iba.financemanager.model.Wallet;
import io.github.sh1iba.financemanager.validation.InputValidator;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

public class WalletService {
    public void addIncome(Wallet wallet, String category, BigDecimal amount) {
        addTransaction(wallet, category, amount, TransactionType.INCOME);
    }

    public void addExpense(Wallet wallet, String category, BigDecimal amount) {
        addTransaction(wallet, category, amount, TransactionType.EXPENSE);
    }

    public void createCategory(Wallet wallet, String name, TransactionType type) {
        InputValidator.validateCategoryName(name);
        if (type == null) {
            throw new FinanceException("Укажите тип категории.");
        }
        if (lookupCategory(wallet, name, type).isPresent()) {
            throw new FinanceException("Категория уже существует: " + name);
        }
        wallet.addCategory(new Category(UUID.randomUUID(), name.strip(), type));
    }

    public void renameCategory(Wallet wallet, String oldName, String newName, TransactionType type) {
        Category category = findCategory(wallet, oldName, type);
        InputValidator.validateCategoryName(newName);
        if (lookupCategory(wallet, newName, type).filter(existing -> existing != category).isPresent()) {
            throw new FinanceException("Категория уже существует: " + newName);
        }
        category.rename(newName.strip());
    }

    public void deleteCategory(Wallet wallet, String name, TransactionType type) {
        UUID categoryId = findCategory(wallet, name, type).getId();
        if (wallet.getTransactions().stream().anyMatch(transaction -> categoryId.equals(transaction.getCategoryId()))) {
            throw new FinanceException("Нельзя удалить категорию, в которой есть операции: " + name);
        }
        wallet.removeCategory(categoryId);
    }

    public Category findCategory(Wallet wallet, String name, TransactionType type) {
        InputValidator.validateCategoryName(name);
        return lookupCategory(wallet, name, type)
                .orElseThrow(() -> new FinanceException("Категория не найдена: " + name));
    }

    private Optional<Category> lookupCategory(Wallet wallet, String name, TransactionType type) {
        String normalizedName = name.strip();
        return wallet.getCategories().values().stream()
                .filter(category -> category.getType() == type && category.getName().equalsIgnoreCase(normalizedName))
                .findFirst();
    }

    private void addTransaction(Wallet wallet, String category, BigDecimal amount, TransactionType type) {
        InputValidator.validateAmount(amount);
        Category foundCategory = findCategory(wallet, category, type);
        wallet.addTransaction(new Transaction(type, amount, foundCategory.getId()));
    }
}
