package academy.source;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URI;
import java.util.stream.Stream;

/** Источник логов из удаленного файла по URL. */
public class RemoteLogSource implements LogSource {

    private final URI uri;
    private BufferedReader reader;
    private HttpURLConnection connection;

    public RemoteLogSource(URI uri) {
        this.uri = uri;
    }

    @Override
    public Stream<String> lines() throws IOException {
        connection = (HttpURLConnection) uri.toURL().openConnection();
        connection.setRequestMethod("GET");
        connection.setConnectTimeout(10000);
        connection.setReadTimeout(10000);

        int responseCode = connection.getResponseCode();
        if (responseCode == HttpURLConnection.HTTP_NOT_FOUND) {
            throw new IOException("Remote file not found (404): " + uri);
        }
        if (responseCode != HttpURLConnection.HTTP_OK) {
            throw new IOException("Failed to fetch remote file, HTTP code: " + responseCode);
        }

        reader = new BufferedReader(new InputStreamReader(connection.getInputStream()));
        return reader.lines();
    }

    @Override
    public String getName() {
        return uri.toString();
    }

    @Override
    public void close() throws IOException {
        if (reader != null) {
            reader.close();
        }
        if (connection != null) {
            connection.disconnect();
        }
    }
}
