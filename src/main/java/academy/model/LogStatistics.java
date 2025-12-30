package academy.model;

import java.util.List;

/** Статистика по логам. */
public record LogStatistics(
        List<String> files,
        long totalRequestsCount,
        ResponseSizeStatistics responseSizeInBytes,
        List<ResourceStats> resources,
        List<ResponseCodeStats> responseCodes,
        List<RequestPerDateStats> requestsPerDate,
        List<String> uniqueProtocols) {

    public record ResponseSizeStatistics(double average, double max, double p95) {}

    public record ResourceStats(String resource, long totalRequestsCount) {}

    public record ResponseCodeStats(int code, long totalResponsesCount) {}

    public record RequestPerDateStats(
            String date, String weekday, long totalRequestsCount, double totalRequestsPercentage) {}
}
