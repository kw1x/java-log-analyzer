package academy.statistics;

import static org.junit.jupiter.api.Assertions.*;

import academy.model.LogEntry;
import academy.model.LogStatistics;
import java.time.OffsetDateTime;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class StatisticsCalculatorTest {

    private StatisticsCalculator calculator;

    @BeforeEach
    void setUp() {
        calculator = new StatisticsCalculator();
    }

    @Test
    @DisplayName("Должен рассчитывать статистику для пустого списка")
    void shouldCalculateForEmptyList() {
        LogStatistics stats = calculator.calculate(List.of(), List.of("test.log"));

        assertEquals(0, stats.totalRequestsCount());
        assertTrue(stats.resources().isEmpty());
        assertTrue(stats.responseCodes().isEmpty());
    }

    @Test
    @DisplayName("Должен рассчитывать средний размер ответа")
    void shouldCalculateAverageResponseSize() {
        List<LogEntry> entries = List.of(createEntry(100), createEntry(200), createEntry(300));

        LogStatistics stats = calculator.calculate(entries, List.of("test.log"));

        assertEquals(200.0, stats.responseSizeInBytes().average());
        assertEquals(300.0, stats.responseSizeInBytes().max());
    }

    @Test
    @DisplayName("Должен корректно считать топ ресурсов")
    void shouldCalculateTopResources() {
        List<LogEntry> entries = List.of(
                createEntryWithResource("/resource1"),
                createEntryWithResource("/resource1"),
                createEntryWithResource("/resource2"));

        LogStatistics stats = calculator.calculate(entries, List.of("test.log"));

        assertEquals(2, stats.resources().size());
        assertEquals("/resource1", stats.resources().get(0).resource());
        assertEquals(2, stats.resources().get(0).totalRequestsCount());
    }

    @Test
    @DisplayName("Должен считать коды ответов")
    void shouldCalculateResponseCodes() {
        List<LogEntry> entries =
                List.of(createEntryWithStatus(200), createEntryWithStatus(200), createEntryWithStatus(404));

        LogStatistics stats = calculator.calculate(entries, List.of("test.log"));

        assertEquals(2, stats.responseCodes().size());
    }

    private LogEntry createEntry(long bodySize) {
        return new LogEntry(
                "127.0.0.1", "-", OffsetDateTime.now(), "GET", "/test", "HTTP/1.1", 200, bodySize, "-", "Test Agent");
    }

    private LogEntry createEntryWithResource(String resource) {
        return new LogEntry(
                "127.0.0.1", "-", OffsetDateTime.now(), "GET", resource, "HTTP/1.1", 200, 100, "-", "Test Agent");
    }

    private LogEntry createEntryWithStatus(int status) {
        return new LogEntry(
                "127.0.0.1", "-", OffsetDateTime.now(), "GET", "/test", "HTTP/1.1", status, 100, "-", "Test Agent");
    }
}
