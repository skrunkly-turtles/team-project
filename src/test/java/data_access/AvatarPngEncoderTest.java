package data_access;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.util.Base64;
import javax.imageio.ImageIO;
import org.junit.jupiter.api.Test;

/** Avatars are normalized to a bounded PNG, not stored as untrusted source files. */
class AvatarPngEncoderTest {
  @Test
  void normalizesLargePngToSmallSquare() throws Exception {
    BufferedImage input = new BufferedImage(320, 180, BufferedImage.TYPE_INT_RGB);
    ByteArrayOutputStream bytes = new ByteArrayOutputStream();
    ImageIO.write(input, "png", bytes);
    byte[] png = Base64.getDecoder().decode(new AvatarPngEncoder().encode(bytes.toByteArray()));
    assertTrue(png.length < 150000);
    BufferedImage resized = ImageIO.read(new ByteArrayInputStream(png));
    assertEquals(160, resized.getWidth());
    assertEquals(160, resized.getHeight());
  }

  @Test
  void rejectsNonImagesAndLargeInputs() {
    AvatarPngEncoder encoder = new AvatarPngEncoder();
    assertThrows(IllegalArgumentException.class, () -> encoder.encode(new byte[] {1, 2, 3}));
    assertThrows(IllegalArgumentException.class,
        () -> encoder.encode(new byte[4 * 1024 * 1024 + 1]));
  }
}
