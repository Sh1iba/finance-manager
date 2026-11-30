package io.github.sh1iba.financemanager.service;

import io.github.sh1iba.financemanager.model.Wallet;

import java.util.ArrayList;
import java.util.List;

public class AlertService {
    private final BudgetService budgetService;
    private final ReportService reportService;

    public AlertService(BudgetService budgetService) {
        this.budgetService = budgetService;
        this.reportService = new ReportService(budgetService);
    }

    public List<String> checkBudgets(Wallet wallet) {
        return budgetService.getBudgetStatuses(wallet).stream()
                .filter(budget -> budget.remaining().signum() < 0)
                .map(budget -> "Превышен бюджет категории «" + budget.categoryName()
                        + "» на " + budget.remaining().abs().toPlainString() + ".")
                .toList();
    }

    public List<String> checkBalance(Wallet wallet) {
        if (reportService.getTotalExpense(wallet).compareTo(reportService.getTotalIncome(wallet)) > 0) {
            return List.of("Расходы превысили доходы.");
        }
        return List.of();
    }

    public List<String> getAlerts(Wallet wallet) {
        List<String> alerts = new ArrayList<>(checkBudgets(wallet));
        alerts.addAll(checkBalance(wallet));
        return alerts;
    }
}
