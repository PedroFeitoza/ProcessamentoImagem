import java.awt.image.BufferedImage;

public class Filters {

    public static BufferedImage toGray(BufferedImage img, int intensity) {
        BufferedImage processedImage = new BufferedImage(img.getWidth(), img.getHeight(), BufferedImage.TYPE_INT_RGB);
        float factor = intensity / 10f;
        
        for (int y = 0; y < img.getHeight(); y++) {
            for (int x = 0; x < img.getWidth(); x++) {
                int rgb = img.getRGB(x, y);
                int r = (rgb >> 16) & 0xff;
                int g = (rgb >> 8) & 0xff;
                int b = rgb & 0xff;
                int gray = (r + g + b) / 3;
                r = (int) ((1 - factor) * r + factor * gray);
                g = (int) ((1 - factor) * g + factor * gray);
                b = (int) ((1 - factor) * b + factor * gray);
                processedImage.setRGB(x, y, (r << 16) | (g << 8) | b);
            }
        }
        return processedImage;
    }

    public static BufferedImage blur(BufferedImage img, int intensity) {
        BufferedImage result = img;
        for (int i = 0; i < intensity; i++) {
            result = applyConvolution(result, new float[][]{
                {1f / 9, 1f / 9, 1f / 9},
                {1f / 9, 1f / 9, 1f / 9},
                {1f / 9, 1f / 9, 1f / 9}
            });
        }
        return result;
    }

    public static BufferedImage sobel(BufferedImage img, int intensity) {
        BufferedImage sobel = applySobel(img, intensity);
        float factor = intensity / 5f;
        return adjustContrast(sobel, factor);
    }

    public static BufferedImage unsharp(BufferedImage img, int intensity) {
        BufferedImage blur = blur(img, intensity);
        return combine(img, blur, 1, -1);
    }

    public static BufferedImage sharpen(BufferedImage img, int intensity) {
        BufferedImage unsharp = unsharp(img, intensity);
        return combine(img, unsharp, 1, 1);
    }

    private static BufferedImage applySobel(BufferedImage img, int intensity) {
        float[][] gx = {
            {1, 0, -1},
            {2, 0, -2},
            {1, 0, -1}
        };
        float[][] gy = {
            {1, 2, 1},
            {0, 0, 0},
            {-1, -2, -1}
        };

        BufferedImage gray = toGray(img, intensity);
        BufferedImage processedImage = new BufferedImage(img.getWidth(), img.getHeight(), BufferedImage.TYPE_INT_RGB);

        for (int y = 1; y < img.getHeight() - 1; y++) {
            for (int x = 1; x < img.getWidth() - 1; x++) {
                float sx = 0, sy = 0;
                for (int i = -1; i <= 1; i++) {
                    for (int j = -1; j <= 1; j++) {
                        int grayVal = gray.getRGB(x + j, y + i) & 0xff;
                        sx += grayVal * gx[i + 1][j + 1];
                        sy += grayVal * gy[i + 1][j + 1];
                    }
                }
                int mag = (int) Math.min(255, Math.sqrt(sx * sx + sy * sy));
                int newPixel = (mag << 16) | (mag << 8) | mag;
                processedImage.setRGB(x, y, newPixel);
            }
        }
        return processedImage;
    }

    private static BufferedImage applyConvolution(BufferedImage img, float[][] mask) {
        int width = img.getWidth();
        int height = img.getHeight();
        BufferedImage processedImage = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);

        for (int y = 1; y < height - 1; y++) {
            for (int x = 1; x < width - 1; x++) {
                float r = 0, g = 0, b = 0;
                for (int i = 0; i < 3; i++) {
                    for (int j = 0; j < 3; j++) {
                        int rgb = img.getRGB(x + j - 1, y + i - 1);
                        r += ((rgb >> 16) & 0xff) * mask[i][j];
                        g += ((rgb >> 8) & 0xff) * mask[i][j];
                        b += (rgb & 0xff) * mask[i][j];
                    }
                }
                int newPixel = (pixelLimiter((int) r) << 16) | (pixelLimiter((int) g) << 8) | pixelLimiter((int) b);
                processedImage.setRGB(x, y, newPixel);
            }
        }
        return processedImage;
    }

    private static BufferedImage combine(BufferedImage a, BufferedImage b, int wa, int wb) {
        BufferedImage processedImage = new BufferedImage(a.getWidth(), a.getHeight(), BufferedImage.TYPE_INT_RGB);
        for (int y = 0; y < a.getHeight(); y++) {
            for (int x = 0; x < a.getWidth(); x++) {
                int rgb1 = a.getRGB(x, y);
                int rgb2 = b.getRGB(x, y);
                int r = pixelLimiter(((rgb1 >> 16) & 0xff) * wa + ((rgb2 >> 16) & 0xff) * wb);
                int g = pixelLimiter(((rgb1 >> 8) & 0xff) * wa + ((rgb2 >> 8) & 0xff) * wb);
                int bl = pixelLimiter((rgb1 & 0xff) * wa + (rgb2 & 0xff) * wb);
                processedImage.setRGB(x, y, (r << 16) | (g << 8) | bl);
            }
        }
        return processedImage;
    }

    private static BufferedImage adjustContrast(BufferedImage img, float factor) {
        BufferedImage processedImage = new BufferedImage(img.getWidth(), img.getHeight(), BufferedImage.TYPE_INT_RGB);
        for (int y = 0; y < img.getHeight(); y++) {
            for (int x = 0; x < img.getWidth(); x++) {
                int rgb = img.getRGB(x, y);
                int r = pixelLimiter((int) (((rgb >> 16) & 0xff) * factor));
                int g = pixelLimiter((int) (((rgb >> 8) & 0xff) * factor));
                int b = pixelLimiter((int) ((rgb & 0xff) * factor));
                processedImage.setRGB(x, y, (r << 16) | (g << 8) | b);
            }
        }
        return processedImage;
    }

    private static int pixelLimiter(int val) {
        return Math.max(0, Math.min(255, val));
    }
}
