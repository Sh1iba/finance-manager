package io.github.sh1iba.financemanager.cli;

import io.github.sh1iba.financemanager.dto.BudgetStatus;
import io.github.sh1iba.financemanager.dto.FinancialReport;

import java.math.BigDecimal;
import java.util.List;

public class ConsolePrinter {
    public void printHelp(boolean authorized) {
        if (authorized) {
            System.out.println("Команды: category, income, expense, balance, logout, help, exit");
        } else {
            System.out.println("Команды: register, login, help, exit");
        }
    }

    public void printPrompt(String prompt) {
        System.out.print(prompt + ": ");
        System.out.flush();
    }

    public void printReport(FinancialReport report) {
        throw new UnsupportedOperationException();
    }

    public void printBudgets(List<BudgetStatus> budgets) {
        throw new UnsupportedOperationException();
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
