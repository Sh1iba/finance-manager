package io.github.sh1iba.financemanager.service;

import io.github.sh1iba.financemanager.dto.FinancialReport;
import io.github.sh1iba.financemanager.dto.ReportFilter;
import io.github.sh1iba.financemanager.exception.FinanceException;
import io.github.sh1iba.financemanager.model.Transaction;
import io.github.sh1iba.financemanager.model.TransactionType;
import io.github.sh1iba.financemanager.model.Wallet;
import io.github.sh1iba.financemanager.validation.InputValidator;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public class ReportService {
    private final BudgetService budgetService;

    public ReportService(BudgetService budgetService) {
        this.budgetService = budgetService;
    }
    public BigDecimal getTotalIncome(Wallet wallet) {
        return calculateTotal(wallet.getTransactions(), TransactionType.INCOME);
    }

    public BigDecimal getTotalExpense(Wallet wallet) {
        return calculateTotal(wallet.getTransactions(), TransactionType.EXPENSE);
    }

    public Map<String, BigDecimal> getIncomeByCategory(
            Wallet wallet
    ) {
        return groupByCategory(wallet, wallet.getTransactions(), TransactionType.INCOME);
    }

    public Map<String, BigDecimal> getExpenseByCategory(
            Wallet wallet
    ) {
        return groupByCategory(wallet, wallet.getTransactions(), TransactionType.EXPENSE);
    }

    public List<Transaction> filterTransactions(
            Wallet wallet,
            ReportFilter filter
    ) {
        if (filter == null) {
            return List.copyOf(wallet.getTransactions());
        }
        InputValidator.validatePeriod(filter.from(), filter.to());
        Set<UUID> categoryIds = filter.categoryIds() == null ? Set.of() : filter.categoryIds();
        for (UUID id : categoryIds) {
            if (!wallet.getCategories().containsKey(id)) {
                throw new FinanceException("Категория не найдена: " + id);
            }
        }
        return wallet.getTransactions().stream()
                .filter(transaction -> categoryIds.isEmpty() || categoryIds.contains(transaction.getCategoryId()))
                .filter(transaction -> withinPeriod(transaction.getDate().toLocalDate(), filter))
                .toList();
    }

    private boolean withinPeriod(LocalDate date, ReportFilter filter) {
        return (filter.from() == null || !date.isBefore(filter.from()))
                && (filter.to() == null || !date.isAfter(filter.to()));
    }

    public FinancialReport generateReport(
            Wallet wallet,
            ReportFilter filter
    ) {
        List<Transaction> transactions = filterTransactions(wallet, filter);
        BigDecimal income = calculateTotal(transactions, TransactionType.INCOME);
        BigDecimal expense = calculateTotal(transactions, TransactionType.EXPENSE);
        return new FinancialReport(income, expense, income.subtract(expense),
                groupByCategory(wallet, transactions, TransactionType.INCOME),
                groupByCategory(wallet, transactions, TransactionType.EXPENSE),
                budgetService.getBudgetStatuses(wallet));
    }

    private BigDecimal calculateTotal(
            List<Transaction> transactions,
            TransactionType type
    ) {
        return transactions.stream()
                .filter(transaction -> transaction.getType() == type)
                .map(Transaction::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private Map<String, BigDecimal> groupByCategory(
            Wallet wallet,
            List<Transaction> transactions,
            TransactionType type
    ) {
        Map<String, BigDecimal> totals = new LinkedHashMap<>();
        for (Transaction transaction : transactions) {
            if (transaction.getType() == type) {
                String category = wallet.getCategories().get(transaction.getCategoryId()).getName();
                totals.merge(category, transaction.getAmount(), BigDecimal::add);
            }
        }
        return totals;
    }

}
