package io.github.sh1iba.financemanager.cli;

import io.github.sh1iba.financemanager.infrastructure.ReportExporter;
import io.github.sh1iba.financemanager.model.User;
import io.github.sh1iba.financemanager.model.Wallet;
import io.github.sh1iba.financemanager.repository.WalletRepository;
import io.github.sh1iba.financemanager.service.*;
import io.github.sh1iba.financemanager.utils.WalletSnapshotStorage;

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
        throw new UnsupportedOperationException();
    }

    private void handleGuestCommand(String command) {
        throw new UnsupportedOperationException();
    }

    private void handleUserCommand(String command) {
        throw new UnsupportedOperationException();
    }

    private void register() {
        throw new UnsupportedOperationException();
    }

    private void login() {
        throw new UnsupportedOperationException();
    }

    private void logout() {
        throw new UnsupportedOperationException();
    }

    private void exit() {
        throw new UnsupportedOperationException();
    }
}
