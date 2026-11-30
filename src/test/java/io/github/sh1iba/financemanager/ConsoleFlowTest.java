package io.github.sh1iba.financemanager;

import com.fasterxml.jackson.databind.json.JsonMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

class ConsoleFlowTest {
    @TempDir
    Path directory;

    @Test
    void recordsOperationsAndRestoresBudgetAfterRestart() throws Exception {
        run("register", "alice", "test-password", "login", "alice", "test-password",
                "category", "Salary", "income", "category", "Food", "expense",
                "income", "Salary", "1000.00", "budget", "Food", "200.00",
                "expense", "Food", "bad amount", "expense", "Food", "250,50", "exit");

        String output = run("login", "alice", "test-password", "balance", "budgets", "exit");
        assertTrue(output.contains("749.50"), output);
        assertTrue(output.contains("-50.50"), output);
    }

    @Test
    void transfersMoneyAndExportsRecipientReportAfterRestart() throws Exception {
        String output = run("register", "alice", "test-password", "register", "bob", "test-password",
                "login", "alice", "test-password", "category", "Salary", "income",
                "income", "Salary", "100.00", "transfer", "bob", "25.00", "balance", "exit");
        assertTrue(output.contains("75.00"), output);

        run("login", "bob", "test-password", "export", "", "", "", "json", "report.json", "exit");
        var report = new JsonMapper().readTree(directory.resolve("report.json").toFile());
        assertEquals(25, report.get("totalIncome").asInt());
        assertEquals(0, report.get("totalExpense").asInt());
    }

    @Test
    void listsCategoriesWithoutTransactionsByTypeAfterRestart() throws Exception {
        String initial = run("register", "alice", "test-password", "login", "alice", "test-password",
                "categories", "category", "Salary", "income", "category", "Taxi", "expense",
                "category", "Food", "expense", "exit");
        assertTrue(initial.contains("Категорий пока нет"), initial);

        String output = run("login", "alice", "test-password", "categories", "exit").replace("\r\n", "\n");
        assertTrue(output.contains("Категории доходов:\n  - Salary\n"), output);
        assertTrue(output.contains("Категории расходов:\n  - Food\n  - Taxi\n"), output);
    }

    private String run(String... lines) throws Exception {
        Path input = directory.resolve("stdin.txt");
        Path output = directory.resolve("stdout.txt");
        Files.writeString(input, String.join("\n", lines) + "\n");
        String classpath = System.getProperty("surefire.test.class.path", System.getProperty("java.class.path"));
        Path java = Path.of(System.getProperty("java.home"), "bin", "java");
        Process process = new ProcessBuilder(java.toString(), "-Dstdout.encoding=UTF-8", "-cp", classpath,
                Main.class.getName())
                .directory(directory.toFile())
                .redirectInput(input.toFile())
                .redirectOutput(output.toFile())
                .redirectErrorStream(true)
                .start();
        if (!process.waitFor(20, TimeUnit.SECONDS)) {
            process.destroyForcibly();
            fail("Console process did not exit");
        }
        String transcript = Files.readString(output);
        assertEquals(0, process.exitValue(), transcript);
        return transcript;
    }
}
