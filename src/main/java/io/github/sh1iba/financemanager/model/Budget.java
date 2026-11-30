package io.github.sh1iba.financemanager.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;
import java.util.UUID;

public class Budget {
    private final UUID categoryId;
    private BigDecimal limit;

    @JsonCreator
    public Budget(@JsonProperty("categoryId") UUID categoryId, @JsonProperty("limit") BigDecimal limit) {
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
