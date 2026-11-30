package io.github.sh1iba.financemanager;

import com.fasterxml.jackson.databind.json.JsonMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import io.github.sh1iba.financemanager.cli.CommandParser;
import io.github.sh1iba.financemanager.cli.ConsoleApp;
import io.github.sh1iba.financemanager.cli.ConsolePrinter;
import io.github.sh1iba.financemanager.exception.FinanceException;
import io.github.sh1iba.financemanager.infrastructure.JsonUserRepository;
import io.github.sh1iba.financemanager.infrastructure.JsonWalletRepository;
import io.github.sh1iba.financemanager.infrastructure.JsonWalletSnapshotStorage;
import io.github.sh1iba.financemanager.infrastructure.Pbkdf2PasswordHasher;
import io.github.sh1iba.financemanager.infrastructure.ReportExporter;
import io.github.sh1iba.financemanager.service.AlertService;
import io.github.sh1iba.financemanager.service.AuthServiceImpl;
import io.github.sh1iba.financemanager.service.BudgetService;
import io.github.sh1iba.financemanager.service.ReportService;
import io.github.sh1iba.financemanager.service.TransferService;
import io.github.sh1iba.financemanager.service.WalletService;

import java.nio.file.Path;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        ConsolePrinter printer = new ConsolePrinter();
        Path data = Path.of("data");
        JsonMapper mapper = JsonMapper.builder().addModule(new JavaTimeModule()).build();
        try (Scanner scanner = new Scanner(System.in)) {
            JsonUserRepository users = new JsonUserRepository(data.resolve("users.json"), mapper);
            JsonWalletRepository wallets = new JsonWalletRepository(data.resolve("wallets"), mapper);
            WalletService walletService = new WalletService();
            BudgetService budgetService = new BudgetService(walletService);
            ConsoleApp app = new ConsoleApp(
                    scanner, new AuthServiceImpl(users, new Pbkdf2PasswordHasher()), walletService,
                    budgetService, new ReportService(budgetService), new AlertService(budgetService),
                    new TransferService(users, wallets, walletService), wallets,
                    new JsonWalletSnapshotStorage(), new ReportExporter(), printer, new CommandParser()
            );
            app.run();
        } catch (FinanceException e) {
            printer.printError(e.getMessage());
        }
    }
}
