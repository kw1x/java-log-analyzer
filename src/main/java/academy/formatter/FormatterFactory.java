package academy.formatter;

import academy.model.OutputFormat;

/** Фабрика для создания форматтеров вывода. */
public class FormatterFactory {

    /**
     * Создает форматтер для указанного формата.
     *
     * @param format формат вывода
     * @return форматтер
     */
    public OutputFormatter createFormatter(OutputFormat format) {
        return switch (format) {
            case JSON -> new JsonOutputFormatter();
            case MARKDOWN -> new MarkdownOutputFormatter();
            case ADOC -> new AdocOutputFormatter();
        };
    }
}
