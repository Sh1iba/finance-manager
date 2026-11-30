package io.github.sh1iba.financemanager.service;

import io.github.sh1iba.financemanager.exception.FinanceException;
import io.github.sh1iba.financemanager.model.Category;
import io.github.sh1iba.financemanager.model.Transaction;
import io.github.sh1iba.financemanager.model.TransactionType;
import io.github.sh1iba.financemanager.model.Wallet;
import io.github.sh1iba.financemanager.repository.UserRepository;
import io.github.sh1iba.financemanager.repository.WalletRepository;
import io.github.sh1iba.financemanager.validation.InputValidator;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public class TransferService {
    private static final String TRANSFER_CATEGORY = "Переводы";
    private final UserRepository userRepository;

    private final WalletRepository walletRepository;

    private final WalletService walletService;

    public TransferService(
            UserRepository userRepository,
            WalletRepository walletRepository,
            WalletService walletService
    ) {
        this.userRepository = userRepository;
        this.walletRepository = walletRepository;
        this.walletService = walletService;
    }

    public synchronized void transfer(
            Wallet sender,
            String recipientLogin,
            BigDecimal amount
    ) {
        InputValidator.validateLogin(recipientLogin);
        InputValidator.validateAmount(amount);
        String login = recipientLogin.strip();
        if (sender.getOwnerLogin().equals(login)) {
            throw new FinanceException("Нельзя перевести деньги самому себе.");
        }
        if (!userRepository.existsByLogin(login)) {
            throw new FinanceException("Получатель не найден: " + login);
        }
        BigDecimal balance = sender.getTransactions().stream()
                .map(transaction -> transaction.getType() == TransactionType.INCOME
                        ? transaction.getAmount() : transaction.getAmount().negate())
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        if (balance.compareTo(amount) < 0) {
            throw new FinanceException("Недостаточно средств для перевода.");
        }

        Wallet updatedSender = new Wallet(sender.getOwnerLogin(), sender.getTransactions(),
                sender.getCategories(), sender.getBudgets());
        Wallet recipient = walletRepository.findByLogin(login).orElseGet(() -> new Wallet(login));
        recordTransfer(updatedSender, TransactionType.EXPENSE, amount, "Перевод пользователю " + login);
        recordTransfer(recipient, TransactionType.INCOME, amount, "Перевод от " + sender.getOwnerLogin());
        walletRepository.saveTransfer(updatedSender, recipient);

        Transaction debit = updatedSender.getTransactions().getLast();
        sender.addCategory(updatedSender.getCategories().get(debit.getCategoryId()));
        sender.addTransaction(debit);
    }

    private void recordTransfer(Wallet wallet, TransactionType type, BigDecimal amount, String description) {
        boolean categoryExists = wallet.getCategories().values().stream()
                .anyMatch(category -> category.getType() == type
                        && category.getName().equalsIgnoreCase(TRANSFER_CATEGORY));
        if (!categoryExists) {
            walletService.createCategory(wallet, TRANSFER_CATEGORY, type);
        }
        Category category = walletService.findCategory(wallet, TRANSFER_CATEGORY, type);
        wallet.addTransaction(new Transaction(UUID.randomUUID(), type, amount,
                category.getId(), LocalDateTime.now(), description));
    }
}
