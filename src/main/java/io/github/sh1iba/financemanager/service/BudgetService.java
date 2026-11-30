package io.github.sh1iba.financemanager.service;

import io.github.sh1iba.financemanager.dto.BudgetStatus;
import io.github.sh1iba.financemanager.model.Wallet;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public class BudgetService {
    private final WalletService walletService;

    public BudgetService(WalletService walletService) {
        this.walletService = walletService;
    }

    public void setBudget(Wallet wallet, String category, BigDecimal limit){

    }

    public void removeBudget(Wallet wallet, String category){

    }

    public BigDecimal getSpent(Wallet wallet, UUID categoryId) {
        throw new UnsupportedOperationException();
    }

    public BigDecimal getRemainingBudget(Wallet wallet, UUID categoryId) {
        throw new UnsupportedOperationException();
    }

    public List<BudgetStatus> getBudgetStatuses(Wallet wallet) {
        throw new UnsupportedOperationException();
    }

}
