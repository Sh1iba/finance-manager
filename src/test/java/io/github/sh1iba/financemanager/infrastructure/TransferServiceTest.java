package io.github.sh1iba.financemanager.infrastructure;

import com.fasterxml.jackson.databind.json.JsonMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import io.github.sh1iba.financemanager.exception.FinanceException;
import io.github.sh1iba.financemanager.model.TransactionType;
import io.github.sh1iba.financemanager.model.User;
import io.github.sh1iba.financemanager.model.Wallet;
import io.github.sh1iba.financemanager.service.TransferService;
import io.github.sh1iba.financemanager.service.WalletService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class TransferServiceTest {
    @TempDir
    Path directory;

    private final JsonMapper mapper = JsonMapper.builder().addModule(new JavaTimeModule()).build();
    private final Wallet sender = new Wallet("alice");
    private TransferService transfers;
    private JsonWalletRepository wallets;

    @BeforeEach
    void setUp() {
        JsonUserRepository users = new JsonUserRepository(directory.resolve("users.json"), mapper);
        users.save(new User("bob", "unused"));
        wallets = new JsonWalletRepository(directory.resolve("wallets"), mapper);
        WalletService operations = new WalletService();
        operations.createCategory(sender, "Зарплата", TransactionType.INCOME);
        operations.addIncome(sender, "Зарплата", BigDecimal.TEN);
        transfers = new TransferService(users, wallets, operations);
    }

    @Test
    void restoresBothSidesAfterRestartWithoutDuplicatingTransfers() {
        transfers.transfer(sender, "bob", new BigDecimal("2.50"));

        JsonWalletRepository reopened = new JsonWalletRepository(directory.resolve("wallets"), mapper);
        var storedSender = reopened.findByLogin("alice").orElseThrow();
        var recipient = reopened.findByLogin("bob").orElseThrow();
        assertEquals(2, sender.getTransactions().size());
        assertEquals(2, storedSender.getTransactions().size());
        assertEquals(1, recipient.getTransactions().size());
        var debit = storedSender.getTransactions().getLast();
        var credit = recipient.getTransactions().getFirst();
        assertEquals(TransactionType.EXPENSE, debit.getType());
        assertEquals(TransactionType.INCOME, credit.getType());
        assertEquals(new BigDecimal("2.50"), debit.getAmount());
        assertEquals(debit.getAmount(), credit.getAmount());
        assertEquals(1, reopened.findByLogin("bob").orElseThrow().getTransactions().size());
    }

    @Test
    void rejectsInvalidTransfersWithoutChangingWallets() {
        assertThrows(FinanceException.class, () -> transfers.transfer(sender, "alice", BigDecimal.ONE));
        assertThrows(FinanceException.class, () -> transfers.transfer(sender, "missing", BigDecimal.ONE));
        assertThrows(FinanceException.class, () -> transfers.transfer(sender, "bob", new BigDecimal("10.01")));
        assertThrows(FinanceException.class, () -> transfers.transfer(sender, "bob", BigDecimal.ZERO));
        assertEquals(1, sender.getTransactions().size());
        assertTrue(wallets.findByLogin("bob").isEmpty());
    }

    @Test
    void leavesSenderUnchangedIfStorageFails() throws Exception {
        Files.writeString(directory.resolve("wallets"), "obstructed");
        assertThrows(FinanceException.class, () -> transfers.transfer(sender, "bob", BigDecimal.ONE));
        assertEquals(1, sender.getTransactions().size());
        assertEquals(1, sender.getCategories().size());
    }
}
