package io.github.sh1iba.financemanager.service;

import io.github.sh1iba.financemanager.dto.FinancialReport;
import io.github.sh1iba.financemanager.dto.ReportFilter;
import io.github.sh1iba.financemanager.model.Transaction;
import io.github.sh1iba.financemanager.model.TransactionType;
import io.github.sh1iba.financemanager.model.Wallet;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public class ReportService {
    private final BudgetService budgetService;

    public ReportService(BudgetService budgetService) {
        this.budgetService = budgetService;
    }
    public BigDecimal getTotalIncome(Wallet wallet) {
        throw new UnsupportedOperationException();
    }

    public BigDecimal getTotalExpense(Wallet wallet) {
        throw new UnsupportedOperationException();
    }

    public Map<String, BigDecimal> getIncomeByCategory(
            Wallet wallet
    ) {
        throw new UnsupportedOperationException();
    }

    public Map<String, BigDecimal> getExpenseByCategory(
            Wallet wallet
    ) {
        throw new UnsupportedOperationException();
    }

    public List<Transaction> filterTransactions(
            Wallet wallet,
            ReportFilter filter
    ) {
        throw new UnsupportedOperationException();
    }

    public FinancialReport generateReport(
            Wallet wallet,
            ReportFilter filter
    ) {
        throw new UnsupportedOperationException();
    }

    private BigDecimal calculateTotal(
            List<Transaction> transactions,
            TransactionType type
    ) {
        throw new UnsupportedOperationException();
    }

    private Map<String, BigDecimal> groupByCategory(
            Wallet wallet,
            List<Transaction> transactions,
            TransactionType type
    ) {
        throw new UnsupportedOperationException();
    }

}
