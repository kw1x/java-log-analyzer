package academy.service;

import academy.model.LogEntry;
import academy.parser.LogParser;
import academy.source.LogSource;
import java.io.IOException;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/** Сервис для обработки лог-файлов. */
public class LogProcessingService {

    private static final Logger LOGGER = LogManager.getLogger(LogProcessingService.class);

    private final LogParser parser;

    public LogProcessingService(LogParser parser) {
        this.parser = parser;
    }

    /**
     * Обрабатывает логи из источников с учетом фильтрации по датам.
     *
     * @param sources список источников логов
     * @param from дата начала (может быть null)
     * @param to дата окончания (может быть null)
     * @return список распарсенных записей
     * @throws IOException в случае ошибок чтения
     */
    public List<LogEntry> processLogs(List<LogSource> sources, OffsetDateTime from, OffsetDateTime to)
            throws IOException {
        List<LogEntry> entries = new ArrayList<>();

        for (LogSource source : sources) {
            try {
                LOGGER.info("Processing log source: {}", source.getName());
                processSource(source, from, to, entries);
            } catch (IOException e) {
                LOGGER.error("Failed to process source: {}", source.getName(), e);
                throw e;
            }
        }

        LOGGER.info("Total log entries processed: {}", entries.size());
        return entries;
    }

    private void processSource(LogSource source, OffsetDateTime from, OffsetDateTime to, List<LogEntry> entries)
            throws IOException {
        try (source) {
            source.lines().forEach(line -> {
                parser.parse(line)
                        .filter(entry -> isInDateRange(entry, from, to))
                        .ifPresent(entries::add);
            });
        } catch (Exception e) {
            throw new IOException("Failed to process source: " + source.getName(), e);
        }
    }

    private boolean isInDateRange(LogEntry entry, OffsetDateTime from, OffsetDateTime to) {
        OffsetDateTime timestamp = entry.timestamp();

        if (from != null && timestamp.isBefore(from)) {
            return false;
        }

        if (to != null && timestamp.isAfter(to)) {
            return false;
        }

        return true;
    }
}
