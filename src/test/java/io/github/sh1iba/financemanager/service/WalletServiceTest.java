package io.github.sh1iba.financemanager.service;

import io.github.sh1iba.financemanager.exception.FinanceException;
import io.github.sh1iba.financemanager.model.Category;
import io.github.sh1iba.financemanager.model.Transaction;
import io.github.sh1iba.financemanager.model.TransactionType;
import io.github.sh1iba.financemanager.model.Wallet;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class WalletServiceTest {
    private final WalletService service = new WalletService();
    private final Wallet wallet = new Wallet("alice");

    @Test
    void recordsIncomeAndExpenseWithMatchingCategories() {
        service.createCategory(wallet, "Переводы", TransactionType.INCOME);
        service.createCategory(wallet, "Переводы", TransactionType.EXPENSE);
        service.addIncome(wallet, "Переводы", new BigDecimal("1000.00"));
        service.addExpense(wallet, "Переводы", new BigDecimal("250.50"));

        assertEquals(2, wallet.getTransactions().size());
        Transaction income = wallet.getTransactions().getFirst();
        Transaction expense = wallet.getTransactions().getLast();
        assertEquals(TransactionType.INCOME, income.getType());
        assertEquals(TransactionType.EXPENSE, expense.getType());
        assertEquals(new BigDecimal("250.50"), expense.getAmount());
        assertEquals(service.findCategory(wallet, "Переводы", TransactionType.INCOME).getId(), income.getCategoryId());
        assertEquals(service.findCategory(wallet, "Переводы", TransactionType.EXPENSE).getId(), expense.getCategoryId());
        assertNotNull(income.getId());
        assertNotNull(income.getDate());
    }

    @Test
    void rejectsInvalidAmountsAndUnknownCategoriesWithoutChangingWallet() {
        service.createCategory(wallet, "Еда", TransactionType.EXPENSE);

        assertThrows(FinanceException.class, () -> service.addExpense(wallet, "Еда", BigDecimal.ZERO));
        assertThrows(FinanceException.class, () -> service.addExpense(wallet, "Такси", BigDecimal.ONE));
        assertTrue(wallet.getTransactions().isEmpty());
    }

    @Test
    void renamesCategoryKeepingItsIdAndRejectsDuplicateNames() {
        service.createCategory(wallet, " Еда ", TransactionType.EXPENSE);
        Category original = service.findCategory(wallet, "еда", TransactionType.EXPENSE);
        assertThrows(FinanceException.class,
                () -> service.createCategory(wallet, "ЕДА", TransactionType.EXPENSE));

        service.renameCategory(wallet, "Еда", "Продукты", TransactionType.EXPENSE);
        assertEquals(original.getId(), service.findCategory(wallet, "Продукты", TransactionType.EXPENSE).getId());
    }

    @Test
    void keepsCategoriesReferencedByTransactions() {
        service.createCategory(wallet, "Еда", TransactionType.EXPENSE);
        service.createCategory(wallet, "Такси", TransactionType.EXPENSE);
        service.addExpense(wallet, "Еда", BigDecimal.TEN);

        assertThrows(FinanceException.class, () -> service.deleteCategory(wallet, "Еда", TransactionType.EXPENSE));
        service.deleteCategory(wallet, "Такси", TransactionType.EXPENSE);
        assertEquals(1, wallet.getCategories().size());
    }
}
