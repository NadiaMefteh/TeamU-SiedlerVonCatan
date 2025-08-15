package de.uniks.stp25.controller.sub;

import de.uniks.stp25.App;
import de.uniks.stp25.model.Sprite;
import de.uniks.stp25.model.User;
import de.uniks.stp25.service.GameLobbyService;
import de.uniks.stp25.util.ImageCache;
import javafx.fxml.FXML;
import javafx.scene.image.ImageView;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import org.fulib.fx.annotation.event.OnDestroy;
import org.fulib.fx.controller.Subscriber;

import javax.inject.Inject;

import static de.uniks.stp25.util.ImageCreation.paintImageInColor;


public class BaseGameLobbyController extends VBox {
    @FXML
    ImageView colorImageView;
    @Inject
    protected App app;
    @Inject
    protected Subscriber subscriber;
    @Inject
    SettingsController settingsController;
    @Inject
    User user;
    @Inject
    GameLobbyService gameLobbyService;
    protected final String NOT_READY = "Not Ready";
    protected final String READY = "Ready";

    public BaseGameLobbyController(App app, Subscriber subscriber) {
        this.app = app;
        this.subscriber = subscriber;
    }
    public void setSelectedColor(String colorName) {
        if (colorImageView != null) {
            if (colorName == null || colorName.isEmpty()) {
                colorImageView.setImage(null);
            } else {
                try {
                    colorImageView.setImage(paintImageInColor(ImageCache.get(Sprite.gran), Color.web(colorName)));
                } catch (IllegalArgumentException e) {
                    colorImageView.setImage(null);
                    System.err.println("Invalid color: " + colorName);
                }
            }
        }
    }

    @OnDestroy
    public void destroy() {
        if (this.subscriber != null) {
            this.subscriber.dispose();
        }
    }
}
