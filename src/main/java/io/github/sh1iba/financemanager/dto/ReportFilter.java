package io.github.sh1iba.financemanager.dto;

import java.time.LocalDate;
import java.util.Set;
import java.util.UUID;

public record ReportFilter(
        Set<UUID> categoryIds,
        LocalDate from,
        LocalDate to
) {}