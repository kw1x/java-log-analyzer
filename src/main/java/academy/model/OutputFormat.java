package academy.model;

/** Поддерживаемые форматы вывода. */
public enum OutputFormat {
    JSON("json"),
    MARKDOWN("markdown"),
    ADOC("adoc");

    private final String format;

    OutputFormat(String format) {
        this.format = format;
    }

    public String getFormat() {
        return format;
    }

    public static OutputFormat fromString(String format) {
        for (OutputFormat outputFormat : values()) {
            if (outputFormat.format.equalsIgnoreCase(format)) {
                return outputFormat;
            }
        }
        throw new IllegalArgumentException("Unsupported format: " + format);
    }

    public String getFileExtension() {
        return switch (this) {
            case JSON -> ".json";
            case MARKDOWN -> ".md";
            case ADOC -> ".ad";
        };
    }
}
