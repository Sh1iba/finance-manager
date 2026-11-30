package io.github.sh1iba.financemanager.cli;

import io.github.sh1iba.financemanager.dto.BudgetStatus;
import io.github.sh1iba.financemanager.dto.FinancialReport;

import java.util.List;

public class ConsolePrinter {
    public void printHelp(boolean authorized) {
        if (authorized) {
            System.out.println("Команды: logout, help, exit");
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
        throw new UnsupportedOperationException();
    }

    public void printError(String message) {
        System.out.println("Ошибка: " + message);
    }

    public void printSuccess(String message) {
        System.out.println(message);
    }
}
