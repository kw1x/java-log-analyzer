package academy;

import academy.formatter.FormatterFactory;
import academy.formatter.OutputFormatter;
import academy.model.LogEntry;
import academy.model.LogStatistics;
import academy.model.OutputFormat;
import academy.parser.NginxLogParser;
import academy.service.LogProcessingService;
import academy.source.LogSource;
import academy.source.LogSourceFactory;
import academy.statistics.StatisticsCalculator;
import academy.validator.ArgumentValidator;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.OffsetDateTime;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import picocli.CommandLine;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;

@Command(
        name = "log-analyzer",
        version = "1.0",
        mixinStandardHelpOptions = true,
        description = "Analyzes NGINX log files and generates statistics reports")
public class Application implements Runnable {

    private static final Logger LOGGER = LogManager.getLogger(Application.class);
    private static final String UNDEFINED_PARAMETER = "undefined";

    @Option(
            names = {"-p", "--path"},
            required = true,
            description = "Path(s) to log file(s)")
    private List<String> paths;

    @Option(
            names = {"-f", "--format"},
            required = true,
            description = "Output format: json, markdown, adoc")
    private String format;

    @Option(
            names = {"-o", "--output"},
            required = true,
            description = "Output file path")
    private String output;

    @Option(
            names = {"--from"},
            description = "Start date in ISO8601 format")
    private String from;

    @Option(
            names = {"--to"},
            description = "End date in ISO8601 format")
    private String to;

    public static void main(String[] args) {
        // Логирование входных параметров для проверки работоспособности black-box тестов
        debugArgs(Arrays.asList(args));

        // Запуск программы
        int exitCode = new CommandLine(new Application())
                .setExitCodeExceptionMapper(throwable -> {
                    if (throwable instanceof IllegalArgumentException
                            || throwable instanceof CommandLine.ParameterException) {
                        return 2; // Некорректное использование программы
                    }
                    return 1; // Непредвиденная ошибка
                })
                .execute(args);
        System.exit(exitCode);
    }

    @Override
    public void run() {
        try {
            LOGGER.info("Starting log analysis");

            // Валидация параметров
            ArgumentValidator validator = new ArgumentValidator();
            OutputFormat outputFormat = validateAndParseFormat();
            Path outputPath = Path.of(output);

            validator.validateDateRange(from, to);
            validator.validateOutputFile(outputPath, outputFormat);

            // Парсинг дат
            OffsetDateTime fromDate = parseDate(from);
            OffsetDateTime toDate = parseDate(to);

            // Создание источников логов
            LogSourceFactory sourceFactory = new LogSourceFactory();
            List<LogSource> sources = sourceFactory.createSources(paths);
            List<String> fileNames = sources.stream().map(LogSource::getName).toList();

            // Обработка логов
            LogProcessingService processingService = new LogProcessingService(new NginxLogParser());
            List<LogEntry> entries = processingService.processLogs(sources, fromDate, toDate);

            // Расчет статистики
            StatisticsCalculator calculator = new StatisticsCalculator();
            LogStatistics statistics = calculator.calculate(entries, fileNames);

            // Форматирование и сохранение результата
            FormatterFactory formatterFactory = new FormatterFactory();
            OutputFormatter formatter = formatterFactory.createFormatter(outputFormat);
            formatter.format(statistics, outputPath);

            LOGGER.info("Analysis completed successfully. Report saved to: {}", outputPath);

        } catch (IllegalArgumentException e) {
            LOGGER.error("Invalid arguments: {}", e.getMessage());
            throw new CommandLine.ParameterException(new CommandLine(this), e.getMessage(), e);
        } catch (java.io.IOException e) {
            LOGGER.error("File access error: {}", e.getMessage());
            throw new CommandLine.ParameterException(new CommandLine(this), e.getMessage(), e);
        } catch (Exception e) {
            LOGGER.error("Unexpected error during log analysis", e);
            throw new RuntimeException("Failed to analyze logs", e);
        }
    }

    private OutputFormat validateAndParseFormat() {
        try {
            return OutputFormat.fromString(format);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Unsupported format: " + format, e);
        }
    }

    private OffsetDateTime parseDate(String date) {
        if (date == null || date.isBlank()) {
            return null;
        }
        try {
            return OffsetDateTime.parse(date);
        } catch (Exception e) {
            throw new IllegalArgumentException("Invalid date format: " + date, e);
        }
    }

    // Note: нужно только для отладки, удалить в случае ненадобности
    @Deprecated(forRemoval = true)
    private static void debugArgs(List<String> args) {
        var argsPerParam = getArgumentsPerParameter(args);
        System.out.printf("Входные параметры программы: %s%n", argsPerParam);

        logPaths("Пути к лог-файлам", argsPerParam, "p", "path");
        logPaths("Пути к отчетам", argsPerParam, "o", "output");
    }

    private static Map<String, List<String>> getArgumentsPerParameter(List<String> args) {
        var argsPerParameter = new HashMap<String, List<String>>();
        argsPerParameter.put(UNDEFINED_PARAMETER, new ArrayList<>());

        var queue = new ArrayDeque<>(args);
        String currentParameter = null;
        while (!queue.isEmpty()) {
            var element = queue.removeFirst();
            if (element.startsWith("-")) {
                currentParameter = element.startsWith("--") ? element.substring(2) : element.substring(1);
                argsPerParameter.putIfAbsent(currentParameter, new ArrayList<>());
            } else {
                argsPerParameter
                        .get(Optional.ofNullable(currentParameter).orElse(UNDEFINED_PARAMETER))
                        .add(element);
            }
        }

        return argsPerParameter;
    }

    private static void logPaths(String description, Map<String, List<String>> argsPerParam, String... params) {
        var paths = new ArrayList<String>();
        for (var param : params) {
            paths.addAll(argsPerParam.getOrDefault(param, List.of()));
        }
        System.out.printf(
                "%s: %s%n",
                description,
                paths.stream()
                        .map(it -> it.contains("*")
                                ? "glob: " + it
                                : "path: %s, exists: %s".formatted(it, Files.exists(Path.of(it))))
                        .collect(Collectors.joining(";")));
    }
}
