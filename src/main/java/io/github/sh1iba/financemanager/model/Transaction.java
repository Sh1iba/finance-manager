package io.github.sh1iba.financemanager.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public class Transaction {
    private final UUID id;
    private final TransactionType type;
    private final BigDecimal amount;
    private final UUID categoryId;
    private final LocalDateTime date;
    private final String description;

    public Transaction(TransactionType type, BigDecimal amount, UUID categoryId) {
        this(UUID.randomUUID(), type, amount, categoryId, LocalDateTime.now(), "");
    }

    public Transaction(
            UUID id,
            TransactionType type,
            BigDecimal amount,
            UUID categoryId,
            LocalDateTime date,
            String description
    ) {
        this.id = id;
        this.type = type;
        this.amount = amount;
        this.categoryId = categoryId;
        this.date = date;
        this.description = description;
    }

    public UUID getId() {
        return id;
    }

    public TransactionType getType() {
        return type;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public UUID getCategoryId() {
        return categoryId;
    }

    public LocalDateTime getDate() {
        return date;
    }

    public String getDescription() {
        return description;
    }
}
