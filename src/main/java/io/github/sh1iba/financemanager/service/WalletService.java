package io.github.sh1iba.financemanager.service;

import io.github.sh1iba.financemanager.model.Category;
import io.github.sh1iba.financemanager.model.TransactionType;
import io.github.sh1iba.financemanager.model.Wallet;
import io.github.sh1iba.financemanager.validation.InputValidator;

import java.math.BigDecimal;

public class WalletService {
    public WalletService() {
    }

    public void addIncome(Wallet wallet, String category, BigDecimal amount){}

    public void addExpense(Wallet wallet, String category, BigDecimal amount){}

    public void createCategory(Wallet wallet, String name, TransactionType type){}

    public void renameCategory(Wallet wallet, String oldName, String newName, TransactionType type){}

    public void deleteCategory(Wallet wallet, String name, TransactionType type){}

    public Category findCategory(Wallet wallet, String name, TransactionType type){
        throw new UnsupportedOperationException();
    }

    private void addTransaction(Wallet wallet, String category, BigDecimal amount, TransactionType type){
        InputValidator.validateAmount(amount);
        InputValidator.validateCategoryName(category);
    }
}
