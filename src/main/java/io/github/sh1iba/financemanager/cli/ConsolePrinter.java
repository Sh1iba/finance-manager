package io.github.sh1iba.financemanager.cli;

import io.github.sh1iba.financemanager.dto.BudgetStatus;
import io.github.sh1iba.financemanager.dto.FinancialReport;
import io.github.sh1iba.financemanager.model.Category;
import io.github.sh1iba.financemanager.model.TransactionType;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.List;

public class ConsolePrinter {
    public void printHelp(boolean authorized) {
        if (authorized) {
            System.out.print("""
                    Кошелёк
                      categories  Список категорий
                      category    Создать категорию
                      income      Записать доход
                      expense     Записать расход
                      balance     Посмотреть баланс
                      transfer    Перевести деньги

                    Бюджеты и отчёты
                      budget      Установить лимит
                      budgets     Посмотреть лимиты и остатки
                      report      Показать отчёт
                      export      Сохранить отчёт в файл

                      logout      Выйти из аккаунта
                      help        Показать справку
                      exit        Закрыть приложение
                    """);
        } else {
            System.out.println("Команды: register, login, help, exit");
        }
    }

    public void printCategories(Collection<Category> categories) {
        if (categories.isEmpty()) {
            System.out.println("Категорий пока нет. Создайте первую командой category.");
            return;
        }
        printCategoryGroup("Категории доходов", categories, TransactionType.INCOME);
        printCategoryGroup("Категории расходов", categories, TransactionType.EXPENSE);
    }

    private void printCategoryGroup(String title, Collection<Category> categories, TransactionType type) {
        System.out.println(title + ":");
        List<String> names = categories.stream()
                .filter(category -> category.getType() == type)
                .map(Category::getName)
                .sorted(String.CASE_INSENSITIVE_ORDER)
                .toList();
        if (names.isEmpty()) {
            System.out.println("  Нет категорий");
            return;
        }
        names.forEach(name -> System.out.println("  - " + name));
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
