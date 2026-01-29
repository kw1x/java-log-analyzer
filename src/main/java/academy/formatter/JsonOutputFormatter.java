package academy.formatter;

import academy.model.LogStatistics;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/** Форматтер для вывода в JSON. */
public class JsonOutputFormatter implements OutputFormatter {

    private final ObjectMapper objectMapper;

    public JsonOutputFormatter() {
        this.objectMapper = new ObjectMapper();
        this.objectMapper.enable(SerializationFeature.INDENT_OUTPUT);
    }

    @Override
    public void format(LogStatistics statistics, Path outputPath) throws IOException {
        String json = objectMapper.writeValueAsString(statistics);
        Files.writeString(outputPath, json);
    }
}
