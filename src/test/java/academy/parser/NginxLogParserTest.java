package academy.parser;

import static org.junit.jupiter.api.Assertions.*;

import academy.model.LogEntry;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class NginxLogParserTest {

    private NginxLogParser parser;

    @BeforeEach
    void setUp() {
        parser = new NginxLogParser();
    }

    @Test
    @DisplayName("Должен успешно парсить валидную строку лога")
    void shouldParseValidLogLine() {
        String logLine =
                "93.180.71.3 - - [17/May/2015:08:05:32 +0000] \"GET /downloads/product_1 HTTP/1.1\" 304 0 \"-\" \"Debian APT-HTTP/1.3\"";

        Optional<LogEntry> result = parser.parse(logLine);

        assertTrue(result.isPresent());
        LogEntry entry = result.get();
        assertEquals("93.180.71.3", entry.remoteAddress());
        assertEquals("GET", entry.method());
        assertEquals("/downloads/product_1", entry.resource());
        assertEquals("HTTP/1.1", entry.protocol());
        assertEquals(304, entry.statusCode());
        assertEquals(0, entry.bodyBytesSent());
    }

    @Test
    @DisplayName("Должен вернуть пустой Optional для невалидной строки")
    void shouldReturnEmptyForInvalidLine() {
        String invalidLine = "This is not a valid log line";

        Optional<LogEntry> result = parser.parse(invalidLine);

        assertFalse(result.isPresent());
    }

    @Test
    @DisplayName("Должен вернуть пустой Optional для null")
    void shouldReturnEmptyForNull() {
        Optional<LogEntry> result = parser.parse(null);

        assertFalse(result.isPresent());
    }

    @Test
    @DisplayName("Должен вернуть пустой Optional для пустой строки")
    void shouldReturnEmptyForBlankLine() {
        Optional<LogEntry> result = parser.parse("   ");

        assertFalse(result.isPresent());
    }

    @Test
    @DisplayName("Должен парсить разные HTTP протоколы")
    void shouldParseDifferentProtocols() {
        String logLine =
                "93.180.71.3 - - [17/May/2015:08:05:32 +0000] \"GET /downloads/product_1 HTTP/2.0\" 200 100 \"-\" \"Test\"";

        Optional<LogEntry> result = parser.parse(logLine);

        assertTrue(result.isPresent());
        assertEquals("HTTP/2.0", result.get().protocol());
    }
}
