package academy.formatter;

import academy.model.LogStatistics;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/** Форматтер для вывода в Markdown. */
public class MarkdownOutputFormatter implements OutputFormatter {

    @Override
    public void format(LogStatistics statistics, Path outputPath) throws IOException {
        StringBuilder markdown = new StringBuilder();

        // Общая информация
        markdown.append("#### Общая информация%n%n");
        markdown.append("|        Метрика        |     Значение |%n");
        markdown.append("|:---------------------:|-------------:|%n");
        markdown.append(String.format(
                "|       Файл(-ы)        | %s |%n",
                String.join(
                        ", ",
                        statistics.files().stream().map(f -> "`" + f + "`").toList())));
        markdown.append(String.format("|  Количество запросов  | %,d |%n", statistics.totalRequestsCount()));
        markdown.append(String.format(
                "| Средний размер ответа | %.2fb |%n",
                statistics.responseSizeInBytes().average()));
        markdown.append(String.format(
                "|  95p размера ответа   | %.2fb |%n%n",
                statistics.responseSizeInBytes().p95()));

        // Запрашиваемые ресурсы
        if (!statistics.resources().isEmpty()) {
            markdown.append("#### Запрашиваемые ресурсы%n%n");
            markdown.append("|     Ресурс      | Количество |%n");
            markdown.append("|:---------------:|-----------:|%n");
            for (LogStatistics.ResourceStats resource : statistics.resources()) {
                markdown.append(String.format("| `%s` | %,d |%n", resource.resource(), resource.totalRequestsCount()));
            }
            markdown.append("%n");
        }

        // Коды ответа
        if (!statistics.responseCodes().isEmpty()) {
            markdown.append("#### Коды ответа%n%n");
            markdown.append("| Код | Количество |%n");
            markdown.append("|:---:|-----------:|%n");
            for (LogStatistics.ResponseCodeStats code : statistics.responseCodes()) {
                markdown.append(String.format("| %d | %,d |%n", code.code(), code.totalResponsesCount()));
            }
            markdown.append("%n");
        }

        // Распределение по датам
        if (!statistics.requestsPerDate().isEmpty()) {
            markdown.append("#### Распределение запросов по датам%n%n");
            markdown.append("|    Дата    | День недели | Количество | Процент |%n");
            markdown.append("|:----------:|:-----------:|-----------:|--------:|%n");
            for (LogStatistics.RequestPerDateStats dateStats : statistics.requestsPerDate()) {
                markdown.append(String.format(
                        "| %s | %s | %,d | %.2f%% |%n",
                        dateStats.date(),
                        dateStats.weekday(),
                        dateStats.totalRequestsCount(),
                        dateStats.totalRequestsPercentage()));
            }
            markdown.append("%n");
        }

        // Уникальные протоколы
        if (!statistics.uniqueProtocols().isEmpty()) {
            markdown.append("#### Уникальные протоколы%n%n");
            for (String protocol : statistics.uniqueProtocols()) {
                markdown.append(String.format("- %s%n", protocol));
            }
        }

        Files.writeString(outputPath, markdown.toString());
    }
}
