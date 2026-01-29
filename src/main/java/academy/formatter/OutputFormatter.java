package academy.formatter;

import academy.model.LogStatistics;
import java.io.IOException;
import java.nio.file.Path;

/** Интерфейс для форматирования и сохранения статистики. */
public interface OutputFormatter {

    /**
     * Форматирует и сохраняет статистику в файл.
     *
     * @param statistics статистика
     * @param outputPath путь к выходному файлу
     * @throws IOException в случае ошибки записи
     */
    void format(LogStatistics statistics, Path outputPath) throws IOException;
}
