package academy.source;

import java.io.IOException;
import java.net.URI;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.PathMatcher;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

/** Фабрика для создания источников логов. */
public class LogSourceFactory {

    private static final List<String> SUPPORTED_EXTENSIONS = List.of(".log", ".txt");

    /**
     * Создает список источников логов из списка путей.
     *
     * @param paths пути к файлам (локальные или URL)
     * @return список источников логов
     * @throws IOException если файлы не найдены или имеют неподдерживаемый формат
     */
    public List<LogSource> createSources(List<String> paths) throws IOException {
        List<LogSource> sources = new ArrayList<>();

        for (String pathStr : paths) {
            if (isUrl(pathStr)) {
                sources.add(createRemoteSource(pathStr));
            } else if (isGlob(pathStr)) {
                sources.addAll(createGlobSources(pathStr));
            } else {
                sources.add(createFileSource(pathStr));
            }
        }

        if (sources.isEmpty()) {
            throw new IOException("No log files found");
        }

        return sources;
    }

    private boolean isUrl(String path) {
        return path.startsWith("http://") || path.startsWith("https://");
    }

    private boolean isGlob(String path) {
        return path.contains("*") || path.contains("?");
    }

    private LogSource createRemoteSource(String url) throws IOException {
        try {
            URI uri = URI.create(url);
            if (!isSupportedFile(url)) {
                throw new IOException("Unsupported file format: " + url);
            }
            return new RemoteLogSource(uri);
        } catch (IllegalArgumentException e) {
            throw new IOException("Invalid URL: " + url, e);
        }
    }

    private LogSource createFileSource(String pathStr) throws IOException {
        Path path = Path.of(pathStr);
        if (!Files.exists(path)) {
            throw new IOException("File not found: " + pathStr);
        }
        if (!isSupportedFile(pathStr)) {
            throw new IOException("Unsupported file format: " + pathStr);
        }
        return new FileLogSource(path);
    }

    private List<LogSource> createGlobSources(String globPattern) throws IOException {
        List<LogSource> sources = new ArrayList<>();

        // Разделяем pattern на директорию и паттерн файла
        Path basePath = Path.of(".").toAbsolutePath().normalize();
        String pattern = globPattern;

        // Если pattern начинается с пути, извлекаем базовую директорию
        int lastSlash = globPattern.lastIndexOf('/');
        if (lastSlash > 0) {
            basePath = Path.of(globPattern.substring(0, lastSlash))
                    .toAbsolutePath()
                    .normalize();
            pattern = globPattern.substring(lastSlash + 1);
        }

        PathMatcher matcher = FileSystems.getDefault().getPathMatcher("glob:" + pattern);

        if (!Files.exists(basePath)) {
            throw new IOException("Base directory not found: " + basePath);
        }

        try (Stream<Path> paths = Files.walk(basePath, 1)) {
            paths.filter(Files::isRegularFile)
                    .filter(p -> matcher.matches(p.getFileName()))
                    .filter(p -> isSupportedFile(p.toString()))
                    .forEach(p -> sources.add(new FileLogSource(p)));
        }

        if (sources.isEmpty()) {
            throw new IOException("No files matching pattern: " + globPattern);
        }

        return sources;
    }

    private boolean isSupportedFile(String fileName) {
        return SUPPORTED_EXTENSIONS.stream()
                .anyMatch(ext -> fileName.toLowerCase().endsWith(ext));
    }
}
