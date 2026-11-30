package io.github.sh1iba.financemanager.service;

import io.github.sh1iba.financemanager.dto.FinancialReport;
import io.github.sh1iba.financemanager.dto.ReportFilter;
import io.github.sh1iba.financemanager.exception.FinanceException;
import io.github.sh1iba.financemanager.model.Transaction;
import io.github.sh1iba.financemanager.model.TransactionType;
import io.github.sh1iba.financemanager.model.Wallet;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ReportServiceTest {
    private final Wallet wallet = new Wallet("alice");
    private final WalletService walletService = new WalletService();
    private final BudgetService budgetService = new BudgetService(walletService);
    private final ReportService reportService = new ReportService(budgetService);

    @Test
    void calculatesTotalsAndBudgetOverruns() {
        walletService.createCategory(wallet, "Зарплата", TransactionType.INCOME);
        walletService.createCategory(wallet, "Еда", TransactionType.EXPENSE);
        walletService.addIncome(wallet, "Зарплата", new BigDecimal("100.00"));
        walletService.addExpense(wallet, "Еда", new BigDecimal("150.50"));
        budgetService.setBudget(wallet, "Еда", new BigDecimal("100.00"));

        FinancialReport report = reportService.generateReport(wallet, null);
        assertEquals(new BigDecimal("100.00"), report.totalIncome());
        assertEquals(new BigDecimal("150.50"), report.totalExpense());
        assertEquals(new BigDecimal("-50.50"), report.balance());
        assertEquals(new BigDecimal("-50.50"), report.budgets().getFirst().remaining());
        assertEquals(2, new AlertService(budgetService).getAlerts(wallet).size());
    }

    @Test
    void filtersMultipleCategoriesAndIncludesDateBoundaries() {
        LocalDate date = LocalDate.of(2026, 11, 30);
        UUID food = addExpense("Еда", BigDecimal.TEN, date);
        UUID taxi = addExpense("Такси", BigDecimal.ONE, date);
        addExpense("Связь", BigDecimal.TEN, date);
        wallet.addTransaction(new Transaction(UUID.randomUUID(), TransactionType.EXPENSE,
                BigDecimal.TEN, food, date.minusDays(1).atStartOfDay(), ""));

        FinancialReport report = reportService.generateReport(wallet, new ReportFilter(Set.of(food, taxi), date, date));
        assertEquals(new BigDecimal("11"), report.totalExpense());
        assertEquals(Set.of("Еда", "Такси"), report.expenseByCategory().keySet());
        assertThrows(FinanceException.class, () ->
                reportService.generateReport(wallet, new ReportFilter(Set.of(UUID.randomUUID()), null, null)));
    }

    @Test
    void handlesZeroBudgetWithoutDividingByZero() {
        addExpense("Еда", BigDecimal.ONE, LocalDate.of(2026, 11, 30));
        budgetService.setBudget(wallet, "Еда", BigDecimal.ZERO);
        assertNull(budgetService.getBudgetStatuses(wallet).getFirst().usagePercent());
        assertEquals(1, new AlertService(budgetService).checkBudgets(wallet).size());
    }

    private UUID addExpense(String name, BigDecimal amount, LocalDate date) {
        walletService.createCategory(wallet, name, TransactionType.EXPENSE);
        UUID categoryId = walletService.findCategory(wallet, name, TransactionType.EXPENSE).getId();
        wallet.addTransaction(new Transaction(UUID.randomUUID(), TransactionType.EXPENSE,
                amount, categoryId, date.atStartOfDay(), ""));
        return categoryId;
    }
}
