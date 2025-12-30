package academy.statistics;

import academy.model.LogEntry;
import academy.model.LogStatistics;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.format.TextStyle;
import java.util.*;
import java.util.stream.Collectors;

/** Сервис для расчета статистики по логам. */
public class StatisticsCalculator {

    /**
     * Рассчитывает статистику по набору лог-записей.
     *
     * @param entries лог-записи
     * @param fileNames имена файлов
     * @return статистика
     */
    public LogStatistics calculate(List<LogEntry> entries, List<String> fileNames) {
        if (entries.isEmpty()) {
            return createEmptyStatistics(fileNames);
        }

        long totalRequests = entries.size();

        // Расчет статистики по размерам ответов
        List<Long> bodySizes =
                entries.stream().map(LogEntry::bodyBytesSent).sorted().toList();

        double averageSize =
                round(bodySizes.stream().mapToLong(Long::longValue).average().orElse(0.0));

        double maxSize =
                round(bodySizes.stream().mapToLong(Long::longValue).max().orElse(0L));

        double p95 = calculatePercentile(bodySizes, 95);

        // Топ-10 ресурсов
        Map<String, Long> resourceCounts =
                entries.stream().collect(Collectors.groupingBy(LogEntry::resource, Collectors.counting()));

        List<LogStatistics.ResourceStats> topResources = resourceCounts.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .limit(10)
                .map(e -> new LogStatistics.ResourceStats(e.getKey(), e.getValue()))
                .toList();

        // Коды ответов
        Map<Integer, Long> statusCodes =
                entries.stream().collect(Collectors.groupingBy(LogEntry::statusCode, Collectors.counting()));

        List<LogStatistics.ResponseCodeStats> responseCodeStats = statusCodes.entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .map(e -> new LogStatistics.ResponseCodeStats(e.getKey(), e.getValue()))
                .toList();

        // Распределение по датам
        Map<LocalDate, Long> requestsPerDate = entries.stream()
                .collect(Collectors.groupingBy(entry -> entry.timestamp().toLocalDate(), Collectors.counting()));

        List<LogStatistics.RequestPerDateStats> dateStats = requestsPerDate.entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .map(e -> {
                    String date = e.getKey().toString();
                    String weekday = e.getKey().getDayOfWeek().getDisplayName(TextStyle.FULL, Locale.ENGLISH);
                    long count = e.getValue();
                    double percentage = round(count * 100.0 / totalRequests);
                    return new LogStatistics.RequestPerDateStats(date, weekday, count, percentage);
                })
                .toList();

        // Уникальные протоколы
        List<String> protocols =
                entries.stream().map(LogEntry::protocol).distinct().sorted().toList();

        return new LogStatistics(
                fileNames,
                totalRequests,
                new LogStatistics.ResponseSizeStatistics(averageSize, maxSize, p95),
                topResources,
                responseCodeStats,
                dateStats,
                protocols);
    }

    private LogStatistics createEmptyStatistics(List<String> fileNames) {
        return new LogStatistics(
                fileNames,
                0,
                new LogStatistics.ResponseSizeStatistics(0.0, 0.0, 0.0),
                List.of(),
                List.of(),
                List.of(),
                List.of());
    }

    private double calculatePercentile(List<Long> sortedValues, int percentile) {
        if (sortedValues.isEmpty()) {
            return 0.0;
        }

        double index = percentile / 100.0 * (sortedValues.size() - 1);
        int lowerIndex = (int) Math.floor(index);
        int upperIndex = (int) Math.ceil(index);

        if (lowerIndex == upperIndex) {
            return round(sortedValues.get(lowerIndex));
        }

        double lowerValue = sortedValues.get(lowerIndex);
        double upperValue = sortedValues.get(upperIndex);
        double fraction = index - lowerIndex;

        return round(lowerValue + (upperValue - lowerValue) * fraction);
    }

    private double round(double value) {
        return BigDecimal.valueOf(value).setScale(2, RoundingMode.HALF_UP).doubleValue();
    }
}
