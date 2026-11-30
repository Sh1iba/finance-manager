package io.github.sh1iba.financemanager.infrastructure;

import com.fasterxml.jackson.databind.json.JsonMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import io.github.sh1iba.financemanager.exception.FinanceException;
import io.github.sh1iba.financemanager.model.TransactionType;
import io.github.sh1iba.financemanager.model.Wallet;
import io.github.sh1iba.financemanager.service.AuthServiceImpl;
import io.github.sh1iba.financemanager.service.BudgetService;
import io.github.sh1iba.financemanager.service.WalletService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JsonPersistenceTest {
    @TempDir
    Path directory;

    private final JsonMapper mapper = JsonMapper.builder().addModule(new JavaTimeModule()).build();

    @Test
    void restoresAccountAndVerifiesPasswordAfterRestart() throws Exception {
        Path file = directory.resolve("users.json");
        auth(file).register("alice", "secret-password");

        AuthServiceImpl reopened = auth(file);
        assertEquals("alice", reopened.login("alice", "secret-password").getLogin());
        assertThrows(FinanceException.class, () -> reopened.login("alice", "wrong"));
        assertThrows(FinanceException.class, () -> reopened.register("alice", "another-password"));
        assertFalse(Files.readString(file).contains("secret-password"));
    }

    @Test
    void restoresOperationsAndBudgetsForTheCorrectUser() {
        Path wallets = directory.resolve("wallets");
        Wallet original = new Wallet("../alice");
        WalletService operations = new WalletService();
        operations.createCategory(original, "Еда", TransactionType.EXPENSE);
        operations.addExpense(original, "Еда", new BigDecimal("250.50"));
        new BudgetService(operations).setBudget(original, "Еда", new BigDecimal("400.00"));
        new JsonWalletRepository(wallets, mapper).save(original);

        JsonWalletRepository reopened = new JsonWalletRepository(wallets, mapper);
        Wallet restored = reopened.findByLogin("../alice").orElseThrow();
        var transaction = restored.getTransactions().getFirst();
        assertEquals(new BigDecimal("250.50"), transaction.getAmount());
        assertEquals(original.getTransactions().getFirst().getDate(), transaction.getDate());
        assertEquals("Еда", restored.getCategories().get(transaction.getCategoryId()).getName());
        assertEquals(new BigDecimal("400.00"), restored.getBudgets().get(transaction.getCategoryId()).getLimit());
        assertTrue(reopened.findByLogin("bob").isEmpty());
    }

    @Test
    void corruptWalletIsReportedAsAnError() throws Exception {
        Path wallets = directory.resolve("wallets");
        JsonWalletRepository repository = new JsonWalletRepository(wallets, mapper);
        repository.save(new Wallet("alice"));
        try (var files = Files.list(wallets)) {
            Files.writeString(files.findFirst().orElseThrow(), "invalid json");
        }
        assertThrows(FinanceException.class, () -> repository.findByLogin("alice"));
    }

    private AuthServiceImpl auth(Path file) {
        return new AuthServiceImpl(new JsonUserRepository(file, mapper), new Pbkdf2PasswordHasher());
    }
}
