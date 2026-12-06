package view;

import java.awt.Image;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.util.Base64;
import java.util.Iterator;
import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;
import javax.swing.ImageIcon;
import javax.swing.JLabel;

/**
 * Bounded avatar preview; decodes only small PNG images.
 */
public final class AvatarRenderer {
    private AvatarRenderer() {
    }

    /** Shows the avatar image in the label, scaled to the given size. */
    public static void display(JLabel target, String image, int size) {
        target.setIcon(null);
        target.setText("No photo");
        if (image == null || image.isEmpty() || image.length() > 200000) {
            return;
        }
        try {
            byte[] bytes = Base64.getDecoder().decode(image);
            if (bytes.length > 150000) {
                return;
            }
            try (ImageInputStream input = ImageIO.createImageInputStream(
                    new ByteArrayInputStream(bytes))) {
                Iterator<ImageReader> readers = ImageIO.getImageReaders(input);
                if (!readers.hasNext()) {
                    return;
                }
                ImageReader reader = readers.next();
                try {
                    reader.setInput(input);
                    if (!"png".equalsIgnoreCase(reader.getFormatName())
                            || reader.getWidth(0) > 512 || reader.getHeight(0) > 512) {
                        return;
                    }
                    BufferedImage picture = reader.read(0);
                    target.setIcon(
                        new ImageIcon(picture.getScaledInstance(size, size, Image.SCALE_SMOOTH)));
                    target.setText("");
                } finally {
                    reader.dispose();
                }
            }
        } catch (Exception ignored) {
            // Malformed or too-large images display the placeholder.
        }
    }
}
