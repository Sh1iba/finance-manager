package io.github.sh1iba.financemanager.infrastructure;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.github.sh1iba.financemanager.dto.FinancialReport;
import io.github.sh1iba.financemanager.exception.FinanceException;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

public class ReportExporter {
    private final ObjectMapper mapper = new ObjectMapper();

    public void exportCsv(FinancialReport report, Path path) {
        StringBuilder csv = new StringBuilder("type,category,amount,limit,remaining\r\n");
        appendRow(csv, "total_income", "", report.totalIncome(), "", "");
        appendRow(csv, "total_expense", "", report.totalExpense(), "", "");
        appendRow(csv, "balance", "", report.balance(), "", "");
        report.incomeByCategory().forEach((name, amount) -> appendRow(csv, "income", name, amount, "", ""));
        report.expenseByCategory().forEach((name, amount) -> appendRow(csv, "expense", name, amount, "", ""));
        report.budgets().forEach(budget -> appendRow(csv, "budget", budget.categoryName(), budget.spent(),
                budget.limit().toPlainString(), budget.remaining().toPlainString()));
        write(path, csv.toString());
    }

    public void exportJson(FinancialReport report, Path path) {
        try {
            write(path, mapper.writerWithDefaultPrettyPrinter().writeValueAsString(report));
        } catch (IOException e) {
            throw new FinanceException("Не удалось сформировать JSON-отчёт.", e);
        }
    }

    private void appendRow(StringBuilder csv, String type, String category, BigDecimal amount,
                           String limit, String remaining) {
        csv.append(type).append(",\"").append(category.replace("\"", "\"\"")).append("\",")
                .append(amount.toPlainString()).append(',').append(limit).append(',').append(remaining)
                .append("\r\n");
    }

    private void write(Path path, String content) {
        try {
            Files.writeString(path, content, StandardOpenOption.CREATE_NEW, StandardOpenOption.WRITE);
        } catch (FileAlreadyExistsException e) {
            throw new FinanceException("Файл уже существует: " + path, e);
        } catch (IOException e) {
            throw new FinanceException("Не удалось записать отчёт: " + path, e);
        }
    }
}
