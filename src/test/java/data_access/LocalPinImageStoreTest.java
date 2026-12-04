package data_access;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.image.BufferedImage;
import java.nio.ByteBuffer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.zip.CRC32;
import javax.imageio.ImageIO;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Checks managed image copies, limits and safe cleanup. */
class LocalPinImageStoreTest {
  @TempDir Path directory;

  /** PNG/JPEG detection uses content; copies survive moving the source and have unique names. */
  @Test
  void storesIndependentCopiesAndNeverDeletesOriginals() throws Exception {
    LocalPinImageStore images = new LocalPinImageStore(directory.resolve("photos"));
    for (String format : new String[] {"png", "jpeg"}) {
      Path source = directory.resolve(format + ".untrusted-extension");
      ImageIO.write(new BufferedImage(12, 8, BufferedImage.TYPE_INT_RGB), format, source.toFile());
      Path saved = Path.of(images.store(source.toString()));
      Path second = Path.of(images.store(source.toString()));
      assertNotEquals(saved, second);
      assertArrayEquals(Files.readAllBytes(source), Files.readAllBytes(saved));
      images.discard(source.toString());
      assertTrue(Files.exists(source));
      Files.delete(source);
      assertNotNull(ImageIO.read(saved.toFile()));
      images.discard(saved.toString());
      images.discard(saved.toString());
      assertFalse(Files.exists(saved));
      assertTrue(Files.exists(second));
    }
    images.discard(null);
  }

  /** Missing, malformed and oversized files leave no managed copy. */
  @Test
  void rejectsUnsupportedOrOversizedImages() throws Exception {
    LocalPinImageStore images = new LocalPinImageStore(directory.resolve("photos"));
    Path invalid = directory.resolve("invalid.png");
    Files.writeString(invalid, "not an image");
    assertThrows(IllegalStateException.class, () -> images.store(invalid.toString()));
    assertThrows(IllegalStateException.class,
        () -> images.store(directory.resolve("missing").toString()));
    Path huge = directory.resolve("huge.png");
    Files.write(huge, new byte[10 * 1024 * 1024 + 1]);
    assertThrows(IllegalStateException.class, () -> images.store(huge.toString()));
    assertFalse(Files.exists(directory.resolve("photos")));
  }

  /** Oversized dimensions are rejected from metadata before allocating decoded pixel storage. */
  @Test
  void rejectsExcessivePixelDimensions() throws Exception {
    Path source = directory.resolve("dimensions.png");
    ImageIO.write(new BufferedImage(2, 2, BufferedImage.TYPE_INT_RGB), "png", source.toFile());
    byte[] bytes = Files.readAllBytes(source);
    ByteBuffer.wrap(bytes).putInt(16, 5000).putInt(20, 5000);
    CRC32 checksum = new CRC32();
    checksum.update(bytes, 12, 17);
    ByteBuffer.wrap(bytes).putInt(29, (int) checksum.getValue());
    Files.write(source, bytes);
    assertThrows(IllegalStateException.class,
        () -> new LocalPinImageStore(directory.resolve("photos")).store(source.toString()));
  }
}
