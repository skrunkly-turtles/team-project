package data_access.supabase;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.BiConsumer;
import java.util.function.Function;
import use_case.password_recovery.RecoveryRedirectService;

/**
 * Loopback-only receiver for Supabase's implicit-flow recovery fragment.
 *
 * <p>The emailed link first reaches Supabase's HTTPS verify endpoint. Supabase
 * redirects to /recover/{random-state}#access_token=...&type=recovery. URL
 * fragments never reach an HTTP server; this small local page relays the
 * fragment with a same-origin POST. The receiver validates the access token
 * against Supabase Auth before notifying the Swing application.
 */
public final class RecoveryCallbackServer implements RecoveryRedirectService, AutoCloseable {
    public static final int DEFAULT_PORT = 8765;
    private static final int MAX_POST_BYTES = 10000;
    private static final Duration PENDING_TTL = Duration.ofMinutes(30);
    private final int requestedPort;
    private final Function<String, String> resolveEmail;
    private final SecureRandom random = new SecureRandom();
    private HttpServer server;
    private ExecutorService executor;
    private Pending pending;
    private BiConsumer<String, String> onRecovered;
    private boolean closed;

    private record Pending(String nonce, String email, Instant expiresAt) {
    }

    /** Creates a new recovery callback server. */
    public RecoveryCallbackServer(int port, Function<String, String> resolveEmail) {
        if (port < 0 || port > 65535) {
            throw new IllegalArgumentException("Invalid loopback port");
        }
        this.requestedPort = port;
        this.resolveEmail = Objects.requireNonNull(resolveEmail, "resolveEmail");
    }

    /**
     * Called once by AppBuilder before requests begin. No UI work is done on HTTP threads.
     */
    public synchronized void setOnRecovered(BiConsumer<String, String> listener) {
        this.onRecovered = Objects.requireNonNull(listener, "listener");
    }

    @Override
    public synchronized String prepare(String email) {
        if (closed || onRecovered == null) {
            throw new IllegalStateException("Recovery callback listener is not available");
        }
        if (server == null) {
            try {
                server = HttpServer.create(new InetSocketAddress(
                        InetAddress.getByName("127.0.0.1"), requestedPort), 5);
                server.createContext("/recover/", this::handleGet);
                server.createContext("/complete/", this::handlePost);
                executor = Executors.newCachedThreadPool(task -> {
                    Thread thread = new Thread(task, "passage-map-recovery-callback");
                    thread.setDaemon(true);
                    return thread;
                });
                server.setExecutor(executor);
                server.start();
            } catch (IOException exception) {
                throw new IllegalStateException(
                        "Could not start local recovery callback; check that port 8765 is free",
                            exception);
            }
        }
        byte[] bytes = new byte[24];
        random.nextBytes(bytes);
        String nonce = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        pending = new Pending(nonce, email.trim(), Instant.now().plus(PENDING_TTL));
        return "http://127.0.0.1:" + server.getAddress().getPort() + "/recover/" + nonce;
    }

    private void handleGet(HttpExchange exchange) throws IOException {
        try {
            if (!"GET".equals(exchange.getRequestMethod())
                || !isExpectedPath(exchange, "/recover/")) {
                reply(exchange, 404, "text/plain; charset=UTF-8", "Not found");
                return;
            }
            exchange.getResponseHeaders().set("Content-Security-Policy",
                    "default-src 'none'; script-src 'unsafe-inline'; connect-src 'self'; "
                        + "base-uri 'none'; "
                            + "frame-ancestors 'none'; form-action 'none'");
            reply(exchange, 200, "text/html; charset=UTF-8", relayPage());
        } finally {
            exchange.close();
        }
    }

    /**
     * A constant HTML page: it never inserts user-controlled data into HTML or JS.
     */
    private static String relayPage() {
        return "<!doctype html><html lang=\"en\"><meta charset=\"utf-8\">"
                + "<title>Passage Map password recovery</title>"
                + "<p id=\"status\">Connecting to Passage Map...</p><script>"
                + "(async()=>{const x=new URLSearchParams(location.hash.slice(1));"
                + "history.replaceState(null,'',location.pathname);"
                + "const m=document.getElementById('status');"
                + "if(x.get('type')!=='recovery'||!x.get('access_token')){"
                + "m.textContent='This recovery link is invalid, expired, or already "
                    + "used.';return;}"
                + "try{const r=await fetch(location.pathname.replace('/recover/','/complete/'),"
                + "{method:'POST',credentials:'omit',headers:{'Content-Type':"
                + "'application/x-www-form-urlencoded;charset=UTF-8',"
                + "'X-PassageMap-Callback':'1'},body:new URLSearchParams("
                + "{access_token:x.get('access_token'),type:'recovery'})});"
                + "m.textContent=r.ok?'Switch to Passage Map to set your new password.'"
                + ":'Could not verify this recovery link. Request another email.';"
                + "}catch(e){m.textContent='The Passage Map app must remain open on this "
                    + "computer.';}"
                + "})();</script></html>";
    }

    private void handlePost(HttpExchange exchange) throws IOException {
        try {
            String origin = exchange.getRequestHeaders().getFirst("Origin");
            String expectedOrigin = "http://127.0.0.1:" + server.getAddress().getPort();
            String contentType = exchange.getRequestHeaders().getFirst("Content-Type");
            if (!"POST".equals(exchange.getRequestMethod())
                    || !isExpectedPath(exchange, "/complete/")
                    || !expectedOrigin.equals(origin)
                    || !"1".equals(exchange.getRequestHeaders().getFirst("X-PassageMap-Callback"))
                    || contentType == null
                        || !contentType.startsWith("application/x-www-form-urlencoded")) {
                reply(exchange, 403, "text/plain; charset=UTF-8", "Recovery request rejected");
                return;
            }
            byte[] body = exchange.getRequestBody().readNBytes(MAX_POST_BYTES + 1);
            if (body.length > MAX_POST_BYTES) {
                reply(exchange, 413, "text/plain; charset=UTF-8", "Recovery request too long");
                return;
            }
            Map<String, String> fields = parseForm(new String(body, StandardCharsets.UTF_8));
            String token = fields.get("access_token");
            if (!"recovery".equals(fields.get("type")) || token == null
                    || token.isBlank() || token.length() > 8192
                        || token.chars().anyMatch(Character::isWhitespace)) {
                reply(exchange, 400, "text/plain; charset=UTF-8", "Invalid recovery payload");
                return;
            }
            Pending request;
            synchronized (this) {
                request = pending;
            }
            if (request == null) {
                reply(exchange, 403, "text/plain; charset=UTF-8", "No pending recovery");
                return;
            }
            String matchedEmail;
            try {
                matchedEmail = resolveEmail.apply(token);
            } catch (RuntimeException exception) {
                reply(exchange, 403, "text/plain; charset=UTF-8", "Recovery token not verified");
                return;
            }
            if (!request.email().equalsIgnoreCase(matchedEmail)) {
                reply(exchange, 403, "text/plain; charset=UTF-8", "Wrong recovery account");
                return;
            }
            BiConsumer<String, String> callback;
            synchronized (this) {
                if (pending != request || !isExpectedPath(exchange, "/complete/")) {
                    reply(exchange, 403, "text/plain; charset=UTF-8", "Recovery request expired");
                    return;
                }
                pending = null; // One callback per recovery email request.
                callback = onRecovered;
            }
            reply(exchange, 200, "text/plain; charset=UTF-8",
                "Passage Map received the recovery session");
            if (callback != null) {
                callback.accept(request.email(), token);
            }
        } catch (IllegalArgumentException exception) {
            reply(exchange, 400, "text/plain; charset=UTF-8", "Malformed request");
        } finally {
            exchange.close();
        }
    }

    private synchronized boolean isExpectedPath(HttpExchange exchange, String prefix) {
        return pending != null && Instant.now().isBefore(pending.expiresAt())
                && exchange.getRequestURI().getRawQuery() == null
                && exchange.getRequestURI().getRawPath().equals(prefix + pending.nonce());
    }

    private static Map<String, String> parseForm(String body) {
        Map<String, String> values = new HashMap<>();
        for (String entry : body.split("&")) {
            String[] pair = entry.split("=", 2);
            if (pair.length == 2) {
                values.put(URLDecoder.decode(pair[0], StandardCharsets.UTF_8),
                        URLDecoder.decode(pair[1], StandardCharsets.UTF_8));
            }
        }
        return values;
    }

    private static void reply(HttpExchange exchange, int status, String contentType,
                              String body) throws IOException {
        exchange.getResponseHeaders().set("Content-Type", contentType);
        exchange.getResponseHeaders().set("Cache-Control", "no-store");
        exchange.getResponseHeaders().set("Referrer-Policy", "no-referrer");
        exchange.getResponseHeaders().set("X-Content-Type-Options", "nosniff");
        exchange.getResponseHeaders().set("X-Frame-Options", "DENY");
        byte[] response = body.getBytes(StandardCharsets.UTF_8);
        exchange.sendResponseHeaders(status, response.length);
        exchange.getResponseBody().write(response);
    }

    @Override
    public synchronized void close() {
        closed = true;
        pending = null;
        if (server != null) {
            server.stop(0);
            server = null;
        }
        if (executor != null) {
            executor.shutdownNow();
            executor = null;
        }
    }
}
