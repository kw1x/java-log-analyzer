package academy.validator;

import academy.model.OutputFormat;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.OffsetDateTime;
import java.time.format.DateTimeParseException;

/** Валидатор аргументов командной строки. */
public class ArgumentValidator {

    /**
     * Проверяет, что даты в формате ISO8601 и from < to.
     *
     * @param from дата начала
     * @param to дата окончания
     * @throws IllegalArgumentException если даты некорректны
     */
    public void validateDateRange(String from, String to) {
        OffsetDateTime fromDate = null;
        OffsetDateTime toDate = null;

        if (from != null && !from.isBlank()) {
            try {
                fromDate = OffsetDateTime.parse(from);
            } catch (DateTimeParseException e) {
                throw new IllegalArgumentException("Invalid --from date format, expected ISO8601: " + from);
            }
        }

        if (to != null && !to.isBlank()) {
            try {
                toDate = OffsetDateTime.parse(to);
            } catch (DateTimeParseException e) {
                throw new IllegalArgumentException("Invalid --to date format, expected ISO8601: " + to);
            }
        }

        if (fromDate != null && toDate != null && !fromDate.isBefore(toDate)) {
            throw new IllegalArgumentException("--from date must be before --to date");
        }
    }

    /**
     * Проверяет корректность выходного файла.
     *
     * @param outputPath путь к выходному файлу
     * @param format формат вывода
     * @throws IllegalArgumentException если файл некорректен
     */
    public void validateOutputFile(Path outputPath, OutputFormat format) {
        if (Files.exists(outputPath)) {
            throw new IllegalArgumentException("Output file already exists: " + outputPath);
        }

        var fileNamePath = outputPath.getFileName();
        if (fileNamePath == null) {
            throw new IllegalArgumentException("Invalid output path: " + outputPath);
        }

        String fileName = fileNamePath.toString();
        String expectedExtension = format.getFileExtension();

        if (!fileName.endsWith(expectedExtension)) {
            throw new IllegalArgumentException(String.format(
                    "Output file extension must be %s for format %s", expectedExtension, format.getFormat()));
        }

        Path parent = outputPath.getParent();
        if (parent != null && !Files.exists(parent)) {
            throw new IllegalArgumentException("Output directory does not exist: " + parent);
        }

        if (parent != null && !Files.isWritable(parent)) {
            throw new IllegalArgumentException("Output directory is not writable: " + parent);
        }
    }
}
