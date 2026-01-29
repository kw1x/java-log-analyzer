package academy.source;

import java.io.IOException;
import java.util.stream.Stream;

/** Интерфейс источника лог-данных. */
public interface LogSource extends AutoCloseable {

    /**
     * Получить поток строк из источника.
     *
     * @return поток строк
     * @throws IOException в случае ошибок чтения
     */
    Stream<String> lines() throws IOException;

    /**
     * Получить имя источника (для отображения в отчете).
     *
     * @return имя источника
     */
    String getName();
}
