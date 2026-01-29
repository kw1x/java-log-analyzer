package academy.parser;

import academy.model.LogEntry;
import java.util.Optional;

/** Интерфейс для парсинга лог-файлов. */
public interface LogParser {

    /**
     * Парсит строку из лог-файла.
     *
     * @param line строка лога
     * @return распарсенную запись или Optional.empty(), если строка не соответствует формату
     */
    Optional<LogEntry> parse(String line);
}
