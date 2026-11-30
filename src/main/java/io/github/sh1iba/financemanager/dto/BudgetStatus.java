package io.github.sh1iba.financemanager.dto;

import java.math.BigDecimal;

public record BudgetStatus(
        String categoryName,
        BigDecimal limit,
        BigDecimal spent,
        BigDecimal remaining,
        BigDecimal usagePercent
) {}
