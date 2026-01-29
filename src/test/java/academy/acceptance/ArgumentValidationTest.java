package academy.acceptance;

import static org.junit.jupiter.api.Assertions.*;

import academy.Application;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;
import picocli.CommandLine;

public class ArgumentValidationTest {

    @TempDir
    Path tempDir;

    @Test
    @DisplayName("На вход передан несуществующий локальный файл")
    void test1() {
        Application app = new Application();
        CommandLine cmd = new CommandLine(app);

        int exitCode = cmd.execute(
                "--path", "nonexistent.log",
                "--format", "json",
                "--output", tempDir.resolve("output.json").toString());

        assertNotEquals(0, exitCode);
    }

    @Test
    @DisplayName("На вход передан несуществующий удаленный файл")
    void test2() {
        Application app = new Application();
        CommandLine cmd = new CommandLine(app);

        int exitCode = cmd.execute(
                "--path", "http://example.com/nonexistent.log",
                "--format", "json",
                "--output", tempDir.resolve("output.json").toString());

        assertNotEquals(0, exitCode);
    }

    @ParameterizedTest
    @ValueSource(strings = ".docx")
    @DisplayName("На вход передан файл в неподдерживаемом формате")
    void test3(String extension) throws IOException {
        Path unsupportedFile = tempDir.resolve("file" + extension);
        Files.writeString(unsupportedFile, "test");

        Application app = new Application();
        CommandLine cmd = new CommandLine(app);

        int exitCode = cmd.execute(
                "--path", unsupportedFile.toString(),
                "--format", "json",
                "--output", tempDir.resolve("output.json").toString());

        assertNotEquals(0, exitCode);
    }

    @ParameterizedTest
    @ValueSource(strings = {"2025.01.01 10:30", "today"})
    @DisplayName("На вход переданы невалидные параметры --from / --to - {0}")
    void test4(String from) throws IOException {
        Path logFile = tempDir.resolve("test.log");
        Files.writeString(logFile, "test log");

        Application app = new Application();
        CommandLine cmd = new CommandLine(app);

        int exitCode = cmd.execute(
                "--path",
                logFile.toString(),
                "--format",
                "json",
                "--output",
                tempDir.resolve("output.json").toString(),
                "--from",
                from);

        assertNotEquals(0, exitCode);
    }

    @ParameterizedTest
    @ValueSource(strings = "txt")
    @DisplayName("Результаты запрошены в неподдерживаемом формате {0}")
    void test5(String format) throws IOException {
        Path logFile = tempDir.resolve("test.log");
        Files.writeString(logFile, "test log");

        Application app = new Application();
        CommandLine cmd = new CommandLine(app);

        int exitCode = cmd.execute(
                "--path", logFile.toString(),
                "--format", format,
                "--output", tempDir.resolve("output.txt").toString());

        assertEquals(2, exitCode);
    }

    @ParameterizedTest
    @MethodSource("test6ArgumentsSource")
    @DisplayName("По пути в аргументе --output указан файл с некоректным расширением")
    void test6(String format, String output) throws IOException {
        Path logFile = tempDir.resolve("test.log");
        Files.writeString(logFile, "test log");

        Application app = new Application();
        CommandLine cmd = new CommandLine(app);

        int exitCode = cmd.execute(
                "--path", logFile.toString(),
                "--format", format,
                "--output", tempDir.resolve(output).toString());

        assertEquals(2, exitCode);
    }

    @Test
    @DisplayName("По пути в аргументе --output уже существует файл")
    void test7() throws IOException {
        Path logFile = tempDir.resolve("test.log");
        Files.writeString(logFile, "test log");

        Path existingOutput = tempDir.resolve("existing.json");
        Files.writeString(existingOutput, "existing");

        Application app = new Application();
        CommandLine cmd = new CommandLine(app);

        int exitCode = cmd.execute(
                "--path", logFile.toString(),
                "--format", "json",
                "--output", existingOutput.toString());

        assertEquals(2, exitCode);
    }

    @ParameterizedTest
    @ValueSource(strings = {"--path", "--output", "--format", "-p", "-o", "-f"})
    @DisplayName("На вход не передан обязательный параметр \"{0}\"")
    void test8(String argument) {
        Application app = new Application();
        CommandLine cmd = new CommandLine(app);

        // Пропускаем один из обязательных параметров
        int exitCode;
        if (argument.equals("--path") || argument.equals("-p")) {
            exitCode = cmd.execute(
                    "--format",
                    "json",
                    "--output",
                    tempDir.resolve("output.json").toString());
        } else if (argument.equals("--format") || argument.equals("-f")) {
            exitCode = cmd.execute(
                    "--path",
                    "test.log",
                    "--output",
                    tempDir.resolve("output.json").toString());
        } else {
            exitCode = cmd.execute(
                    "--path", "test.log",
                    "--format", "json");
        }

        assertEquals(2, exitCode);
    }

    @ParameterizedTest
    @ValueSource(strings = {"--input", "--filter"})
    @DisplayName("На вход передан неподдерживаемый параметр \"{0}\"")
    void test9(String argument) throws IOException {
        Path logFile = tempDir.resolve("test.log");
        Files.writeString(logFile, "test log");

        Application app = new Application();
        CommandLine cmd = new CommandLine(app);

        int exitCode = cmd.execute(
                "--path",
                logFile.toString(),
                "--format",
                "json",
                "--output",
                tempDir.resolve("output.json").toString(),
                argument,
                "value");

        assertNotEquals(0, exitCode);
    }

    @Test
    @DisplayName("Значение параметра --from больше, чем значение параметра --to")
    void test10() throws IOException {
        Path logFile = tempDir.resolve("test.log");
        Files.writeString(logFile, "test log");

        Application app = new Application();
        CommandLine cmd = new CommandLine(app);

        int exitCode = cmd.execute(
                "--path", logFile.toString(),
                "--format", "json",
                "--output", tempDir.resolve("output.json").toString(),
                "--from", "2025-01-10T00:00:00Z",
                "--to", "2025-01-01T00:00:00Z");

        assertEquals(2, exitCode);
    }

    private static Stream<Arguments> test6ArgumentsSource() {
        return Stream.of(
                Arguments.of("markdown", "./results.txt"),
                Arguments.of("json", "./results.md"),
                Arguments.of("adoc", "./results.ad1"));
    }
}
