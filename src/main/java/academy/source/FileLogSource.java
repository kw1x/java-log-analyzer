package academy.source;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.stream.Stream;

/** Источник логов из локального файла. */
public class FileLogSource implements LogSource {

    private final Path path;
    private BufferedReader reader;

    public FileLogSource(Path path) {
        this.path = path;
    }

    @Override
    public Stream<String> lines() throws IOException {
        if (!Files.exists(path)) {
            throw new IOException("File not found: " + path);
        }
        if (!Files.isRegularFile(path)) {
            throw new IOException("Not a regular file: " + path);
        }
        reader = Files.newBufferedReader(path);
        return reader.lines();
    }

    @Override
    public String getName() {
        var fileName = path.getFileName();
        return fileName != null ? fileName.toString() : path.toString();
    }

    @Override
    public void close() throws IOException {
        if (reader != null) {
            reader.close();
        }
    }
}
