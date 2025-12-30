package academy.formatter;

import academy.model.LogStatistics;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/** Форматтер для вывода в AsciiDoc. */
public class AdocOutputFormatter implements OutputFormatter {

    @Override
    public void format(LogStatistics statistics, Path outputPath) throws IOException {
        StringBuilder adoc = new StringBuilder();

        adoc.append("= Статистика по логам NGINX%n%n");

        // Общая информация
        adoc.append("== Общая информация%n%n");
        adoc.append("[cols=\"2,1\", options=\"header\"]%n");
        adoc.append("|===%n");
        adoc.append("| Метрика | Значение%n%n");
        adoc.append(String.format("| Файл(-ы) | %s%n", String.join(", ", statistics.files())));
        adoc.append(String.format("| Количество запросов | %,d%n", statistics.totalRequestsCount()));
        adoc.append(String.format(
                "| Средний размер ответа | %.2fb%n",
                statistics.responseSizeInBytes().average()));
        adoc.append(String.format(
                "| 95p размера ответа | %.2fb%n",
                statistics.responseSizeInBytes().p95()));
        adoc.append("|===%n%n");

        // Запрашиваемые ресурсы
        if (!statistics.resources().isEmpty()) {
            adoc.append("== Запрашиваемые ресурсы%n%n");
            adoc.append("[cols=\"3,1\", options=\"header\"]%n");
            adoc.append("|===%n");
            adoc.append("| Ресурс | Количество%n%n");
            for (LogStatistics.ResourceStats resource : statistics.resources()) {
                adoc.append(String.format("| %s | %,d%n", resource.resource(), resource.totalRequestsCount()));
            }
            adoc.append("|===%n%n");
        }

        // Коды ответа
        if (!statistics.responseCodes().isEmpty()) {
            adoc.append("== Коды ответа%n%n");
            adoc.append("[cols=\"1,1\", options=\"header\"]%n");
            adoc.append("|===%n");
            adoc.append("| Код | Количество%n%n");
            for (LogStatistics.ResponseCodeStats code : statistics.responseCodes()) {
                adoc.append(String.format("| %d | %,d%n", code.code(), code.totalResponsesCount()));
            }
            adoc.append("|===%n%n");
        }

        // Распределение по датам
        if (!statistics.requestsPerDate().isEmpty()) {
            adoc.append("== Распределение запросов по датам%n%n");
            adoc.append("[cols=\"1,1,1,1\", options=\"header\"]%n");
            adoc.append("|===%n");
            adoc.append("| Дата | День недели | Количество | Процент%n%n");
            for (LogStatistics.RequestPerDateStats dateStats : statistics.requestsPerDate()) {
                adoc.append(String.format(
                        "| %s | %s | %,d | %.2f%%%n",
                        dateStats.date(),
                        dateStats.weekday(),
                        dateStats.totalRequestsCount(),
                        dateStats.totalRequestsPercentage()));
            }
            adoc.append("|===%n%n");
        }

        // Уникальные протоколы
        if (!statistics.uniqueProtocols().isEmpty()) {
            adoc.append("== Уникальные протоколы%n%n");
            for (String protocol : statistics.uniqueProtocols()) {
                adoc.append(String.format("* %s%n", protocol));
            }
        }

        Files.writeString(outputPath, adoc.toString());
    }
}
