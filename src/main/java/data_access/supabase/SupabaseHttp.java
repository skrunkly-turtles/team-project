package data_access.supabase;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonNull;
import com.google.gson.JsonParser;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;

/**
 * Small HTTP/JSON adapter. Keeps authentication and network details out of use cases.
 */
public final class SupabaseHttp {
    private static final Gson GSON = new Gson();
    private final SupabaseConfig config;
    private final HttpClient client;

    /** Creates a new Supabase HTTP. */
    public SupabaseHttp(SupabaseConfig config) {
        this(config, HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build());
    }

    /**
     * Allows transport-level tests without a real server or credentials.
     */
    SupabaseHttp(SupabaseConfig config, HttpClient client) {
        this.config = config;
        this.client = client;
    }

    /** Percent-encodes a value for use in a URL. */
    public static String encode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }

    /**
     * Sends JSON to the project's authenticated API.
     */
    public JsonElement request(String method, String path, Object body, String jwt) {
        byte[] bytes = body == null ? null : GSON.toJson(body).getBytes(StandardCharsets.UTF_8);
        String contents = new String(exchange(method, path, bytes, "application/json", jwt,
                16 * 1024 * 1024), StandardCharsets.UTF_8);
        return contents.isBlank() ? JsonNull.INSTANCE : JsonParser.parseString(contents);
    }

    /**
     * Uploads validated image bytes without using public URLs or overwriting objects.
     */
    public void upload(String path, byte[] bytes, String contentType, String jwt) {
        exchange("POST", path, bytes, contentType, jwt, 64 * 1024);
    }

    /**
     * Downloads an authorized photo with a bounded response body.
     */
    public byte[] download(String path, String jwt) {
        return exchange("GET", path, null, null, jwt, 10 * 1024 * 1024);
    }

    /**
     * Executes bounded requests, closing all response streams even after failure.
     */
    private byte[] exchange(String method, String path, byte[] body, String contentType,
                            String jwt, int limit) {
        if (!path.startsWith("/") || path.startsWith("//") || path.contains("..")) {
            throw new IllegalArgumentException("API path must be relative");
        }
        HttpRequest.Builder builder = HttpRequest.newBuilder(URI.create(config.url() + path))
                .timeout(Duration.ofSeconds(40)).header("apikey", config.publishableKey());
        if (jwt != null && !jwt.isBlank()) {
            builder.header("Authorization", "Bearer " + jwt);
        }
        if (body != null) {
            builder.header("Content-Type", contentType);
        }
        builder.method(method, body == null ? HttpRequest.BodyPublishers.noBody()
                : HttpRequest.BodyPublishers.ofByteArray(body));
        try {
            HttpResponse<java.io.InputStream> response = client.send(builder.build(),
                    HttpResponse.BodyHandlers.ofInputStream());
            try (var stream = response.body()) {
                byte[] contents = stream.readNBytes(limit + 1);
                if (response.statusCode() < 200 || response.statusCode() >= 300) {
                    throw new IllegalStateException("Supabase returned HTTP "
                        + response.statusCode());
                }
                if (contents.length > limit) {
                    throw new IllegalStateException("Supabase response is too large");
                }
                return contents;
            }
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Supabase request interrupted", exception);
        } catch (java.io.IOException exception) {
            throw new IllegalStateException("Could not connect to Supabase", exception);
        }
    }
}
