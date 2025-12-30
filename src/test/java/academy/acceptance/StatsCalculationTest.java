package academy.acceptance;

import static org.junit.jupiter.api.Assertions.*;

import academy.Application;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import picocli.CommandLine;

public class StatsCalculationTest {

    @TempDir
    Path tempDir;

    @Test
    @DisplayName("Расчет статистики на основании локального log-файла")
    void happyPathTest() throws IOException {
        String testLog =
                """
                93.180.71.3 - - [17/May/2015:08:05:32 +0000] "GET /downloads/product_1 HTTP/1.1" 304 0 "-" "Debian APT-HTTP/1.3"
                80.91.33.133 - - [17/May/2015:08:05:24 +0000] "GET /downloads/product_1 HTTP/1.1" 200 490 "-" "Debian APT-HTTP/1.3"
                217.168.17.5 - - [17/May/2015:08:05:34 +0000] "GET /downloads/product_2 HTTP/1.1" 200 1000 "-" "Debian APT-HTTP/1.3"
                """;

        Path logFile = tempDir.resolve("test.log");
        Files.writeString(logFile, testLog);

        Path outputFile = tempDir.resolve("output.json");

        Application app = new Application();
        CommandLine cmd = new CommandLine(app);
        int exitCode = cmd.execute(
                "--path", logFile.toString(),
                "--format", "json",
                "--output", outputFile.toString());

        assertEquals(0, exitCode);

        // Проверка содержимого JSON
        ObjectMapper mapper = new ObjectMapper();
        JsonNode root = mapper.readTree(outputFile.toFile());

        assertEquals(3, root.get("totalRequestsCount").asInt());
        assertTrue(root.get("responseSizeInBytes").has("average"));
        assertTrue(root.get("responseSizeInBytes").has("max"));
        assertTrue(root.get("responseSizeInBytes").has("p95"));

        // Проверяем наличие ресурсов
        assertTrue(root.get("resources").isArray());
        assertTrue(root.get("resources").size() > 0);

        // Проверяем коды ответов
        assertTrue(root.get("responseCodes").isArray());
        assertTrue(root.get("responseCodes").size() > 0);
    }
}
