package academy.model;

import java.time.OffsetDateTime;

/** Модель записи из лог-файла NGINX. */
public record LogEntry(
        String remoteAddress,
        String remoteUser,
        OffsetDateTime timestamp,
        String method,
        String resource,
        String protocol,
        int statusCode,
        long bodyBytesSent,
        String httpReferer,
        String httpUserAgent) {}
