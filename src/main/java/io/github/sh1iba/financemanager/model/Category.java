package io.github.sh1iba.financemanager.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.UUID;

public class Category {
    private final UUID id;
    private String name;
    private final TransactionType type;

    @JsonCreator
    public Category(@JsonProperty("id") UUID id, @JsonProperty("name") String name, @JsonProperty("type") TransactionType type) {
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
