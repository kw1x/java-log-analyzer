package academy.parser;

import academy.model.LogEntry;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Locale;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Парсер для NGINX логов в стандартном формате. Формат: '$remote_addr - $remote_user [$time_local] "$request" $status
 * $body_bytes_sent "$http_referer" "$http_user_agent"'
 */
public class NginxLogParser implements LogParser {

    private static final Logger LOGGER = LogManager.getLogger(NginxLogParser.class);

    private static final Pattern LOG_PATTERN = Pattern.compile(
            "^(\\S+) - (\\S+) \\[([^]]+)] \"([A-Z]+) ([^\"]+) ([^\"]+)\" (\\d+) (\\d+) \"([^\"]*)\" \"([^\"]*)\"$");

    private static final DateTimeFormatter DATE_FORMATTER =
            DateTimeFormatter.ofPattern("dd/MMM/yyyy:HH:mm:ss Z", Locale.ENGLISH);

    @Override
    public Optional<LogEntry> parse(String line) {
        if (line == null || line.isBlank()) {
            return Optional.empty();
        }

        Matcher matcher = LOG_PATTERN.matcher(line);
        if (!matcher.matches()) {
            LOGGER.warn("Failed to parse log line: {}", line);
            return Optional.empty();
        }

        try {
            String remoteAddress = matcher.group(1);
            String remoteUser = matcher.group(2);
            OffsetDateTime timestamp = OffsetDateTime.parse(matcher.group(3), DATE_FORMATTER);
            String method = matcher.group(4);
            String resource = matcher.group(5);
            String protocol = matcher.group(6);
            int statusCode = Integer.parseInt(matcher.group(7));
            long bodyBytesSent = Long.parseLong(matcher.group(8));
            String httpReferer = matcher.group(9);
            String httpUserAgent = matcher.group(10);

            return Optional.of(new LogEntry(
                    remoteAddress,
                    remoteUser,
                    timestamp,
                    method,
                    resource,
                    protocol,
                    statusCode,
                    bodyBytesSent,
                    httpReferer,
                    httpUserAgent));
        } catch (DateTimeParseException | NumberFormatException e) {
            LOGGER.warn("Failed to parse log line due to invalid data format: {}", line, e);
            return Optional.empty();
        }
    }
}
