package io.github.sh1iba.financemanager.model;

import java.math.BigDecimal;
import java.util.UUID;

public class Budget {
    private final UUID categoryId;
    private BigDecimal limit;

    public Budget(UUID categoryId, BigDecimal limit) {
        this.categoryId = categoryId;
        this.limit = limit;
    }

    public UUID getCategoryId() {
        return categoryId;
    }

    public BigDecimal getLimit() {
        return limit;
    }

    public void setLimit(BigDecimal limit) {
        this.limit = limit;
    }
}
