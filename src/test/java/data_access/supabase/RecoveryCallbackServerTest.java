package data_access.supabase;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.Test;

/** Offline loopback transport tests; no real Supabase project or live mail is required. */
class RecoveryCallbackServerTest {
  private final HttpClient http = HttpClient.newBuilder()
      .connectTimeout(Duration.ofSeconds(3)).build();

  private HttpResponse<String> post(URI url, String origin, String token) throws Exception {
    return http.send(HttpRequest.newBuilder(url)
        .header("Origin", origin)
        .header("Content-Type", "application/x-www-form-urlencoded")
        .header("X-PassageMap-Callback", "1")
        .POST(HttpRequest.BodyPublishers.ofString("type=recovery&access_token=" + token))
        .build(), HttpResponse.BodyHandlers.ofString());
  }

  @Test
  void verifiesOneTimeRecoveryAndRejectsReplays() throws Exception {
    CountDownLatch delivered = new CountDownLatch(1);
    AtomicReference<String> result = new AtomicReference<>();
    try (RecoveryCallbackServer callback = new RecoveryCallbackServer(0,
        token -> "valid".equals(token) ? "a@example.com" : "other@example.com")) {
      callback.setOnRecovered((email, token) -> {
        result.set(email + ":" + token);
        delivered.countDown();
      });
      URI page = URI.create(callback.prepare("a@example.com"));
      URI complete = URI.create(page.toString().replace("/recover/", "/complete/"));
      String origin = "http://127.0.0.1:" + page.getPort();
      assertEquals(200, http.send(HttpRequest.newBuilder(page).GET().build(),
          HttpResponse.BodyHandlers.ofString()).statusCode());
      assertEquals(403, post(complete, "http://evil.example", "valid").statusCode());
      assertEquals(403, post(complete, origin, "wrong").statusCode());
      assertEquals(200, post(complete, origin, "valid").statusCode());
      assertTrue(delivered.await(3, TimeUnit.SECONDS));
      assertEquals("a@example.com:valid", result.get());
      assertEquals(403, post(complete, origin, "valid").statusCode());
    }
  }

  @Test
  void rejectsCallbacksWithoutPendingRecovery() throws Exception {
    try (RecoveryCallbackServer callback = new RecoveryCallbackServer(0, token -> "x@y.z")) {
      callback.setOnRecovered((email, token) -> { });
      URI page = URI.create(callback.prepare("x@y.z"));
      URI stale = URI.create(page.toString().replace("/recover/", "/complete/"));
      callback.prepare("x@y.z"); // Requests invalidate the previous one.
      assertEquals(403, post(stale, "http://127.0.0.1:" + page.getPort(), "token").statusCode());
    }
  }
}
