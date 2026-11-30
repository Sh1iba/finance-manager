package io.github.sh1iba.financemanager.cli;

import io.github.sh1iba.financemanager.exception.FinanceException;
import io.github.sh1iba.financemanager.infrastructure.ReportExporter;
import io.github.sh1iba.financemanager.model.TransactionType;
import io.github.sh1iba.financemanager.model.User;
import io.github.sh1iba.financemanager.model.Wallet;
import io.github.sh1iba.financemanager.repository.WalletRepository;
import io.github.sh1iba.financemanager.service.*;
import io.github.sh1iba.financemanager.utils.WalletSnapshotStorage;

import java.math.BigDecimal;
import java.util.Scanner;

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
            case "income" -> recordTransaction(TransactionType.INCOME);
            case "expense" -> recordTransaction(TransactionType.EXPENSE);
            case "balance" -> showBalance();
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
