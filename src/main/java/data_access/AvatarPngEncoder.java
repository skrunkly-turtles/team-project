package data_access;

import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Base64;
import java.util.Iterator;
import java.util.Locale;
import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;
import use_case.account_settings.AvatarEncoder;

/**
 * Normalizes PNG/JPEG input into a bounded 160-by-160 PNG without EXIF metadata.
 */
public final class AvatarPngEncoder implements AvatarEncoder {
    private static final int SIDE = 160;

    @Override
    public String encode(byte[] source) {
        if (source == null || source.length == 0 || source.length > 4 * 1024 * 1024) {
            throw new IllegalArgumentException("Image is too large");
        }
        try (ImageInputStream input =
            ImageIO.createImageInputStream(new ByteArrayInputStream(source))) {
            Iterator<ImageReader> readers = ImageIO.getImageReaders(input);
            if (!readers.hasNext()) {
                throw new IllegalArgumentException("Not an image");
            }
            ImageReader reader = readers.next();
            try {
                reader.setInput(input);
                String format = reader.getFormatName().toLowerCase(Locale.ROOT);
                if (!format.equals("png") && !format.equals("jpeg") && !format.equals("jpg")) {
                    throw new IllegalArgumentException("Only PNG or JPEG images are supported");
                }
                int width = reader.getWidth(0);
                int height = reader.getHeight(0);
                if (width < 1 || height < 1 || (long) width * height > 20_000_000) {
                    throw new IllegalArgumentException("Image dimensions are too large");
                }
                BufferedImage image = reader.read(0);
                int shortest = Math.min(image.getWidth(), image.getHeight());
                int x = (image.getWidth() - shortest) / 2;
                int y = (image.getHeight() - shortest) / 2;
                BufferedImage avatar = new BufferedImage(SIDE, SIDE, BufferedImage.TYPE_INT_ARGB);
                Graphics2D graphics = avatar.createGraphics();
                try {
                    graphics.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                            RenderingHints.VALUE_INTERPOLATION_BILINEAR);
                    graphics.drawImage(image, 0, 0, SIDE, SIDE, x, y, x + shortest, y + shortest,
                        null);
                } finally {
                    graphics.dispose();
                }
                ByteArrayOutputStream output = new ByteArrayOutputStream();
                if (!ImageIO.write(avatar, "png", output) || output.size() > 150_000) {
                    throw new IllegalArgumentException("Could not encode profile image");
                }
                return Base64.getEncoder().encodeToString(output.toByteArray());
            } finally {
                reader.dispose();
            }
        } catch (IOException exception) {
            throw new IllegalArgumentException("Invalid image file", exception);
        }
    }
}
