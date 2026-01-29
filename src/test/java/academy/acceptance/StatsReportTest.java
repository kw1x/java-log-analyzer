package academy.acceptance;

import static org.junit.jupiter.api.Assertions.*;

import academy.Application;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import picocli.CommandLine;

public class StatsReportTest {

    @TempDir
    Path tempDir;

    private static final String TEST_LOG =
            """
            93.180.71.3 - - [17/May/2015:08:05:32 +0000] "GET /downloads/product_1 HTTP/1.1" 304 0 "-" "Debian APT-HTTP/1.3"
            80.91.33.133 - - [17/May/2015:08:05:24 +0000] "GET /downloads/product_2 HTTP/1.1" 200 490 "-" "Debian APT-HTTP/1.3"
            """;

    @Test
    @DisplayName("Сохранение статистики в формате JSON")
    void jsonTest() throws IOException {
        Path logFile = tempDir.resolve("test.log");
        Files.writeString(logFile, TEST_LOG);

        Path outputFile = tempDir.resolve("output.json");

        Application app = new Application();
        CommandLine cmd = new CommandLine(app);
        int exitCode = cmd.execute(
                "--path", logFile.toString(),
                "--format", "json",
                "--output", outputFile.toString());

        assertEquals(0, exitCode);
        assertTrue(Files.exists(outputFile));

        String content = Files.readString(outputFile);
        assertTrue(content.contains("\"files\""));
        assertTrue(content.contains("\"totalRequestsCount\""));
        assertTrue(content.contains("\"responseSizeInBytes\""));
    }

    @Test
    @DisplayName("Сохранение статистики в формате MARKDOWN")
    void markdownTest() throws IOException {
        Path logFile = tempDir.resolve("test.log");
        Files.writeString(logFile, TEST_LOG);

        Path outputFile = tempDir.resolve("output.md");

        Application app = new Application();
        CommandLine cmd = new CommandLine(app);
        int exitCode = cmd.execute(
                "--path", logFile.toString(),
                "--format", "markdown",
                "--output", outputFile.toString());

        assertEquals(0, exitCode);
        assertTrue(Files.exists(outputFile));

        String content = Files.readString(outputFile);
        assertTrue(content.contains("#### Общая информация"));
        assertTrue(content.contains("Количество запросов"));
    }

    @Test
    @DisplayName("Сохранение статистики в формате ADOC")
    void adocTest() throws IOException {
        Path logFile = tempDir.resolve("test.log");
        Files.writeString(logFile, TEST_LOG);

        Path outputFile = tempDir.resolve("output.ad");

        Application app = new Application();
        CommandLine cmd = new CommandLine(app);
        int exitCode = cmd.execute(
                "--path", logFile.toString(),
                "--format", "adoc",
                "--output", outputFile.toString());

        assertEquals(0, exitCode);
        assertTrue(Files.exists(outputFile));

        String content = Files.readString(outputFile);
        assertTrue(content.contains("= Статистика по логам NGINX"));
        assertTrue(content.contains("== Общая информация"));
    }
}
