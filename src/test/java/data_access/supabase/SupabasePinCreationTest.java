package data_access.supabase;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonParser;
import entity.Book;
import entity.Coordinate;
import entity.Passage;
import entity.Pin;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.net.Authenticator;
import java.net.CookieHandler;
import java.net.ProxySelector;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpHeaders;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.concurrent.Flow;
import javax.imageio.ImageIO;
import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLParameters;
import javax.net.ssl.SSLSession;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Checks online pin and image requests without real credentials or network calls. */
class SupabasePinCreationTest {
  @TempDir Path directory;
  private static final String USER_ID = "11111111-1111-1111-1111-111111111111";

  /** Uses server-assigned IDs and the session token, rejecting spoofed ownership locally. */
  @Test
  void createsWithAnAtomicRpcAndRejectsWrongOwner() {
    Transport transport = new Transport();
    SupabaseHttp http = http(transport);
    SupabaseSession session = session(http);
    var dao = new SupabaseUserDataAccessObject(http, session);
    transport.response = "42".getBytes(StandardCharsets.UTF_8);
    assertEquals(42, dao.addPin("alice", pin()));
    assertEquals("/rest/v1/rpc/create_my_pin", transport.request.uri().getPath());
    assertEquals("Bearer test-token",
        transport.request.headers().firstValue("Authorization").orElseThrow());
    var payload = JsonParser.parseString(transport.body()).getAsJsonObject()
        .getAsJsonObject("pin_data");
    assertEquals("alice", payload.get("owner").getAsString());
    assertFalse(payload.get("visible").getAsBoolean());
    int calls = transport.calls;
    assertThrows(IllegalStateException.class, () -> dao.addPin("bob", pin()));
    assertEquals(calls, transport.calls);
    transport.response = "null".getBytes(StandardCharsets.UTF_8);
    assertThrows(IllegalStateException.class, () -> dao.addPin("alice", pin()));
    transport.status = 403;
    assertThrows(IllegalStateException.class, () -> dao.addPin("alice", pin()));
  }

  /** Upload/read/delete use authenticated storage and never delete the user's original. */
  @Test
  void photosRemainPrivateAndHavePortableReferences() throws Exception {
    Transport transport = new Transport();
    SupabaseHttp http = http(transport);
    var images = new SupabasePinImageStore(http, session(http));
    Path source = directory.resolve("original.png");
    ImageIO.write(new BufferedImage(3, 2, BufferedImage.TYPE_INT_RGB), "png", source.toFile());
    String reference = images.store(source.toString());
    assertTrue(reference.startsWith("supabase:pin-images/" + USER_ID + "/pin-"));
    assertEquals("image/png", transport.request.headers().firstValue("Content-Type").orElseThrow());
    assertTrue(transport.request.uri().getPath().startsWith("/storage/v1/object/pin-images/"));
    transport.response = Files.readAllBytes(source);
    assertArrayEquals(transport.response, images.read(reference));
    assertTrue(transport.request.uri().getPath().startsWith("/storage/v1/object/authenticated/"));
    assertEquals(3, view.LocalImagePreview.read(transport.response).getWidth());
    transport.response = "[]".getBytes(StandardCharsets.UTF_8);
    images.discard(reference);
    assertEquals("DELETE", transport.request.method());
    assertTrue(transport.body().contains("pin-"));
    assertTrue(Files.exists(source));
    int calls = transport.calls;
    images.discard(source.toString());
    assertEquals(calls, transport.calls);
    assertThrows(IllegalStateException.class, () -> images.read("https://example.com/photo.png"));
    Files.writeString(source, "not a PNG");
    assertThrows(IllegalStateException.class, () -> images.store(source.toString()));
  }

  /** Storage permission errors and oversized downloads fail instead of yielding unchecked bytes. */
  @Test
  void rejectsUnauthorizedAndOversizedPhotos() {
    Transport transport = new Transport();
    SupabaseHttp http = http(transport);
    var images = new SupabasePinImageStore(http, session(http));
    String reference = "supabase:pin-images/" + USER_ID + "/pin-" + USER_ID + ".png";
    transport.status = 403;
    assertThrows(IllegalStateException.class, () -> images.read(reference));
    transport.status = 200;
    transport.response = new byte[10 * 1024 * 1024 + 1];
    assertThrows(IllegalStateException.class, () -> images.read(reference));
  }

  /** Supplies a complete pin; its temporary ID must not be used for online assignment. */
  private static Pin pin() {
    return new Pin(0, "alice", new Coordinate(-79, 43),
        new Passage(new Book("Title", "Author", 0), "Selected words", 2), "Thoughts", false);
  }

  /** Supplies public test-only configuration and a deterministic transport. */
  private static SupabaseHttp http(Transport transport) {
    return new SupabaseHttp(new SupabaseConfig("https://test.supabase.co", "sb_publishable_test"),
        transport);
  }

  /** Supplies an unexpired session without signing into an actual server. */
  private static SupabaseSession session(SupabaseHttp http) {
    var session = new SupabaseSession(new SupabaseAuthClient(http));
    session.activate("alice", new SupabaseAuthClient.AuthSession(USER_ID, "alice@example.test",
        "test-token", "test-refresh", Instant.now().plusSeconds(3600)));
    return session;
  }

  /** Captures outgoing requests and returns bounded fixture streams. */
  private static final class Transport extends HttpClient {
    HttpRequest request;
    byte[] response = "{}".getBytes(StandardCharsets.UTF_8);
    int status = 200;
    int calls;

    /** Reads the captured body publisher just as an HTTP transport would. */
    String body() {
      var buffer = new java.io.ByteArrayOutputStream();
      request.bodyPublisher().orElseThrow().subscribe(new Flow.Subscriber<ByteBuffer>() {
        public void onSubscribe(Flow.Subscription subscription) {
          subscription.request(Long.MAX_VALUE);
        }

        public void onNext(ByteBuffer item) {
          byte[] bytes = new byte[item.remaining()];
          item.get(bytes);
          buffer.writeBytes(bytes);
        }

        public void onError(Throwable error) {
          throw new AssertionError(error);
        }

        public void onComplete() {}
      });
      return buffer.toString(StandardCharsets.UTF_8);
    }

    /** Returns the in-memory HTTP response without opening any sockets. */
    @Override
    @SuppressWarnings("unchecked")
    public <T> HttpResponse<T> send(HttpRequest outgoing, HttpResponse.BodyHandler<T> handler) {
      request = outgoing;
      calls++;
      return (HttpResponse<T>) new HttpResponse<InputStream>() {
        public int statusCode() {
          return status;
        }

        public HttpRequest request() {
          return outgoing;
        }

        public Optional<HttpResponse<InputStream>> previousResponse() {
          return Optional.empty();
        }

        public HttpHeaders headers() {
          return HttpHeaders.of(Map.of(), (a, b) -> true);
        }

        public InputStream body() {
          return new ByteArrayInputStream(response);
        }

        public Optional<SSLSession> sslSession() {
          return Optional.empty();
        }

        public URI uri() {
          return outgoing.uri();
        }

        public Version version() {
          return Version.HTTP_1_1;
        }
      };
    }

    public Optional<CookieHandler> cookieHandler() {
      return Optional.empty();
    }

    public Optional<Duration> connectTimeout() {
      return Optional.empty();
    }

    public Redirect followRedirects() {
      return Redirect.NEVER;
    }

    public Optional<ProxySelector> proxy() {
      return Optional.empty();
    }

    public SSLContext sslContext() {
      throw new UnsupportedOperationException();
    }

    public SSLParameters sslParameters() {
      return new SSLParameters();
    }

    public Optional<Authenticator> authenticator() {
      return Optional.empty();
    }

    public Version version() {
      return Version.HTTP_1_1;
    }

    public Optional<Executor> executor() {
      return Optional.empty();
    }

    public <T> CompletableFuture<HttpResponse<T>> sendAsync(HttpRequest request,
        HttpResponse.BodyHandler<T> handler) {
      throw new UnsupportedOperationException();
    }

    public <T> CompletableFuture<HttpResponse<T>> sendAsync(HttpRequest request,
        HttpResponse.BodyHandler<T> handler,
        HttpResponse.PushPromiseHandler<T> pushHandler) {
          throw new UnsupportedOperationException();
        }
  }
}
