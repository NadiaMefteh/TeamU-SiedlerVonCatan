package de.uniks.stp25.util;

import javafx.scene.image.Image;
import javafx.scene.image.PixelReader;
import javafx.scene.image.PixelWriter;
import javafx.scene.image.WritableImage;
import javafx.scene.paint.Color;

public class ImageCreation {

    // Use this method to fill the white color in an image with the given color. Make sure the background of the image
    // is transparent and not white. Otherwise, the background will be colored, too
    public static Image paintImageInColor(Image sourceImage, Color color) {
        int width = (int) sourceImage.getWidth();
        int height = (int) sourceImage.getHeight();
        PixelReader reader = sourceImage.getPixelReader();
        WritableImage image = new WritableImage(width, height);
        PixelWriter writer = image.getPixelWriter();
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                Color originalColor = reader.getColor(x, y);
                if (isWhite(originalColor)) {
                    writer.setColor(x, y, color);
                } else {
                    writer.setColor(x, y, originalColor);
                }
            }
        }
        return image;
    }

    private static boolean isWhite(Color color) {
        return color.getBlue() >= 0.8 && color.getGreen() >= 0.8 && color.getRed() >= 0.8;
    }

}
