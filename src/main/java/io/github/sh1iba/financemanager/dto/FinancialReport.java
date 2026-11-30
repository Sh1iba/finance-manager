package io.github.sh1iba.financemanager.dto;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public record FinancialReport(
        BigDecimal totalIncome,
        BigDecimal totalExpense,
        BigDecimal balance,
        Map<String, BigDecimal> incomeByCategory,
        Map<String, BigDecimal> expenseByCategory,
        List<BudgetStatus> budgets
) {}
