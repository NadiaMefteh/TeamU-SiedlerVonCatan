package de.uniks.stp25.util;

import de.uniks.stp25.Main;
import de.uniks.stp25.model.Sprite;
import javafx.scene.image.Image;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public final class ImageCache {
    private static ImageCache INSTANCE;
    private static final Map<Sprite, Image> images = new HashMap<>();

    private ImageCache() {
        // Loads every image, if wished, can be changed to lazy loading, to only load what
        // wanted
        for (Sprite sprite : Sprite.values()) {
            load(sprite);
        }
    }

    public static ImageCache getInstance() {
        if (Objects.isNull(INSTANCE)) {
            INSTANCE = new ImageCache();
        }
        return INSTANCE;
    }

    public static Image get(Sprite sprite) {
        return getInstance().getImage(sprite);
    }

    private Image getImage(Sprite sprite) {
        return images.get(sprite);
    }

    private void load(Sprite sprite) {
        String finalPath = Objects.requireNonNull(Main.class.getResource(sprite.getPath())).toExternalForm();
        Image image = new Image(finalPath, false);
        images.put(sprite, image);
    }

}