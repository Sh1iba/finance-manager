package io.github.sh1iba.financemanager.model;

import java.util.UUID;

public class Category {
    private final UUID id;
    private String name;
    private final TransactionType type;

    public Category(UUID id, String name, TransactionType type) {
        this.id = id;
        this.name = name;
        this.type = type;
    }

    public UUID getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public TransactionType getType() {
        return type;
    }

    public void rename(String categoryName) {
        this.name = categoryName;
    }
}
