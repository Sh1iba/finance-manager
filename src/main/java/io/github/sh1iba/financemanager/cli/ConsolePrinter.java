package io.github.sh1iba.financemanager.cli;

import io.github.sh1iba.financemanager.dto.BudgetStatus;
import io.github.sh1iba.financemanager.dto.FinancialReport;

import java.math.BigDecimal;
import java.util.List;

public class ConsolePrinter {
    public void printHelp(boolean authorized) {
        if (authorized) {
            System.out.println("Команды: category, income, expense, balance, budget, budgets, report, export, transfer, logout, help, exit");
        } else {
            System.out.println("Команды: register, login, help, exit");
        }
    }

    public void printPrompt(String prompt) {
        System.out.print(prompt + ": ");
        System.out.flush();
    }

    public void printReport(FinancialReport report) {
        printBalance(report.totalIncome(), report.totalExpense());
        System.out.println("Доходы по категориям:");
        report.incomeByCategory().forEach((name, amount) -> printCategoryTotal(name, amount));
        System.out.println("Расходы по категориям:");
        report.expenseByCategory().forEach((name, amount) -> printCategoryTotal(name, amount));
        printBudgets(report.budgets());
    }

    public void printBudgets(List<BudgetStatus> budgets) {
        if (budgets.isEmpty()) {
            System.out.println("Бюджеты пока не установлены.");
            return;
        }
        System.out.println("Бюджеты по категориям за всё время:");
        for (BudgetStatus budget : budgets) {
            System.out.println(budget.categoryName() + ": лимит " + budget.limit().toPlainString()
                    + ", потрачено " + budget.spent().toPlainString()
                    + ", остаток " + budget.remaining().toPlainString());
        }
    }

    private void printCategoryTotal(String name, BigDecimal amount) {
        System.out.println(name + ": " + amount.toPlainString());
    }

    public void printAlerts(List<String> alerts) {
        alerts.forEach(System.out::println);
    }

    public void printBalance(BigDecimal income, BigDecimal expense) {
        System.out.println("Доходы: " + income.toPlainString());
        System.out.println("Расходы: " + expense.toPlainString());
        System.out.println("Баланс: " + income.subtract(expense).toPlainString());
    }

    public void printError(String message) {
        System.out.println("Ошибка: " + message);
    }

    public void printSuccess(String message) {
        System.out.println(message);
    }
}
