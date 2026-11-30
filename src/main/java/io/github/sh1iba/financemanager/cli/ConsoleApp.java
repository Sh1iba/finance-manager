package io.github.sh1iba.financemanager.cli;

import io.github.sh1iba.financemanager.dto.FinancialReport;
import io.github.sh1iba.financemanager.dto.ReportFilter;
import io.github.sh1iba.financemanager.exception.FinanceException;
import io.github.sh1iba.financemanager.infrastructure.ReportExporter;
import io.github.sh1iba.financemanager.model.TransactionType;
import io.github.sh1iba.financemanager.model.User;
import io.github.sh1iba.financemanager.model.Wallet;
import io.github.sh1iba.financemanager.repository.WalletRepository;
import io.github.sh1iba.financemanager.service.*;
import io.github.sh1iba.financemanager.utils.WalletSnapshotStorage;

import java.math.BigDecimal;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.LinkedHashSet;
import java.util.Scanner;
import java.util.Set;
import java.util.UUID;

public class ConsoleApp {
    private final Scanner scanner;

    private final AuthService authService;
    private final WalletService walletService;
    private final BudgetService budgetService;
    private final ReportService reportService;
    private final AlertService alertService;
    private final TransferService transferService;

    private final WalletRepository walletRepository;
    private final WalletSnapshotStorage snapshotStorage;
    private final ReportExporter reportExporter;

    private final ConsolePrinter printer;
    private final CommandParser parser;

    private User currentUser;
    private Wallet currentWallet;

    private boolean running;

    public ConsoleApp(
            Scanner scanner,
            AuthService authService,
            WalletService walletService,
            BudgetService budgetService,
            ReportService reportService,
            AlertService alertService,
            TransferService transferService,
            WalletRepository walletRepository,
            WalletSnapshotStorage snapshotStorage,
            ReportExporter reportExporter,
            ConsolePrinter printer,
            CommandParser parser
    ) {
        this.scanner = scanner;
        this.authService = authService;
        this.walletService = walletService;
        this.budgetService = budgetService;
        this.reportService = reportService;
        this.alertService = alertService;
        this.transferService = transferService;
        this.walletRepository = walletRepository;
        this.snapshotStorage = snapshotStorage;
        this.reportExporter = reportExporter;
        this.printer = printer;
        this.parser = parser;
    }

    public void run() {
        running = true;
        printer.printHelp(currentUser != null);
        while (running && scanner.hasNextLine()) {
            String command = scanner.nextLine().strip();
            if (command.isEmpty()) {
                continue;
            }
            try {
                if (currentUser == null) {
                    handleGuestCommand(command);
                } else {
                    handleUserCommand(command);
                }
            } catch (FinanceException e) {
                printer.printError(e.getMessage());
            }
        }
        if (running) {
            exit();
        }
    }

    private void handleGuestCommand(String command) {
        switch (command) {
            case "register" -> register();
            case "login" -> login();
            case "help" -> printer.printHelp(false);
            case "exit" -> exit();
            default -> printer.printError("Неизвестная команда. Введите help.");
        }
    }

    private void handleUserCommand(String command) {
        switch (command) {
            case "category" -> createCategory();
            case "categories" -> printer.printCategories(currentWallet.getCategories().values());
            case "income" -> recordTransaction(TransactionType.INCOME);
            case "expense" -> recordTransaction(TransactionType.EXPENSE);
            case "balance" -> showBalance();
            case "budget" -> setBudget();
            case "budgets" -> printer.printBudgets(budgetService.getBudgetStatuses(currentWallet));
            case "report" -> showReport();
            case "export" -> exportReport();
            case "transfer" -> transfer();
            case "logout" -> logout();
            case "help" -> printer.printHelp(true);
            case "exit" -> exit();
            default -> printer.printError("Неизвестная команда. Введите help.");
        }
    }

    private void createCategory() {
        String name = readLine("Название категории");
        TransactionType type = switch (readLine("Тип (income или expense)").strip()) {
            case "income" -> TransactionType.INCOME;
            case "expense" -> TransactionType.EXPENSE;
            default -> throw new FinanceException("Введите тип income или expense.");
        };
        walletService.createCategory(currentWallet, name, type);
        printer.printSuccess("Категория создана.");
    }

    private void recordTransaction(TransactionType type) {
        String category = readLine("Категория");
        BigDecimal amount = parser.parseAmount(readLine("Сумма"));
        if (type == TransactionType.INCOME) {
            walletService.addIncome(currentWallet, category, amount);
        } else {
            walletService.addExpense(currentWallet, category, amount);
        }
        printer.printSuccess("Операция добавлена.");
        printer.printAlerts(alertService.getAlerts(currentWallet));
    }

    private void showBalance() {
        BigDecimal income = reportService.getTotalIncome(currentWallet);
        BigDecimal expense = reportService.getTotalExpense(currentWallet);
        printer.printBalance(income, expense);
    }

    private void setBudget() {
        String category = readLine("Категория расходов");
        BigDecimal limit = parser.parseAmount(readLine("Лимит"));
        budgetService.setBudget(currentWallet, category, limit);
        printer.printSuccess("Бюджет установлен.");
        printer.printAlerts(alertService.checkBudgets(currentWallet));
    }

    private void showReport() {
        printer.printReport(readReport());
    }

    private FinancialReport readReport() {
        Set<UUID> categories = new LinkedHashSet<>();
        String name = readLine("Категория для отчёта (пустая строка завершает выбор)").strip();
        while (!name.isEmpty()) {
            boolean found = false;
            for (var category : currentWallet.getCategories().values()) {
                if (category.getName().equalsIgnoreCase(name)) {
                    categories.add(category.getId());
                    found = true;
                }
            }
            if (!found) {
                throw new FinanceException("Категория не найдена: " + name);
            }
            name = readLine("Следующая категория (или пустая строка)").strip();
        }
        LocalDate from = parser.parseDate(readLine("Начало периода (ГГГГ-ММ-ДД или пусто)"));
        LocalDate to = parser.parseDate(readLine("Конец периода (ГГГГ-ММ-ДД или пусто)"));
        return reportService.generateReport(currentWallet, new ReportFilter(categories, from, to));
    }

    private void exportReport() {
        FinancialReport report = readReport();
        String format = readLine("Формат (json или csv)").strip();
        if (!format.equals("json") && !format.equals("csv")) {
            throw new FinanceException("Выберите формат json или csv.");
        }
        String filename = readLine("Путь к новому файлу").strip();
        if (filename.isEmpty()) {
            throw new FinanceException("Укажите путь к файлу.");
        }
        Path path;
        try {
            path = Path.of(filename);
        } catch (InvalidPathException e) {
            throw new FinanceException("Некорректный путь к файлу.", e);
        }
        if (format.equals("json")) {
            reportExporter.exportJson(report, path);
        } else {
            reportExporter.exportCsv(report, path);
        }
        printer.printSuccess("Отчёт сохранён в " + path + ".");
    }

    private void transfer() {
        String recipient = readLine("Логин получателя");
        BigDecimal amount = parser.parseAmount(readLine("Сумма перевода"));
        transferService.transfer(currentWallet, recipient, amount);
        printer.printSuccess("Перевод выполнен.");
        printer.printAlerts(alertService.getAlerts(currentWallet));
    }

    private void register() {
        String login = readLine("Логин");
        String password = readLine("Пароль");
        authService.register(login, password);
        printer.printSuccess("Пользователь зарегистрирован. Для входа введите login.");
    }

    private void login() {
        String login = readLine("Логин");
        String password = readLine("Пароль");
        User user = authService.login(login, password);
        Wallet wallet = walletRepository.findByLogin(user.getLogin())
                .orElseGet(() -> new Wallet(user.getLogin()));
        currentUser = user;
        currentWallet = wallet;
        printer.printSuccess("Вы вошли как " + user.getLogin() + ".");
        printer.printHelp(true);
    }

    private void logout() {
        walletRepository.save(currentWallet);
        currentWallet = null;
        currentUser = null;
        printer.printSuccess("Кошелёк сохранён.");
        printer.printHelp(false);
    }

    private void exit() {
        if (currentWallet != null) {
            walletRepository.save(currentWallet);
            currentWallet = null;
            currentUser = null;
        }
        running = false;
    }

    private String readLine(String prompt) {
        printer.printPrompt(prompt);
        if (!scanner.hasNextLine()) {
            throw new FinanceException("Ввод завершён.");
        }
        return scanner.nextLine();
    }

}
