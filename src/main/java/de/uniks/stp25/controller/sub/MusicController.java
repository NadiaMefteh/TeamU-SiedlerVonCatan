package de.uniks.stp25.controller.sub;

import de.uniks.stp25.service.MusicService;
import jakarta.inject.Inject;
import javafx.fxml.FXML;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.HBox;
import org.fulib.fx.annotation.controller.Component;
import org.fulib.fx.annotation.event.OnRender;

@Component(view = "Music.fxml")
public class MusicController extends HBox {
    @FXML
    public ImageView volumeUpView;
    @FXML
    public ImageView volumeDownView;
    @FXML
    public ImageView nextView;
    @FXML
    public ImageView stopView;
    @FXML
    public ImageView previousView;

    @Inject
    public MusicService musicService;


    @Inject
    public MusicController() {
    }

    @OnRender
    public void render() {
        previousView.setOnMouseClicked(this::handlePreviousTheme);
        nextView.setOnMouseClicked(this::handleSkipTheme);
        stopView.setOnMouseClicked(this::handleToggleMusic);
        volumeDownView.setOnMouseClicked(this::handleVolumeDown);
        volumeUpView.setOnMouseClicked(this::handleVolumeUp);
    }

    public void handleToggleMusic(MouseEvent mouseEvent) {
        musicService.toggleMusic();
    }

    public void handleVolumeUp(MouseEvent mouseEvent) {
        musicService.volumeUp();
    }

    public void handleVolumeDown(MouseEvent mouseEvent) {
        musicService.volumeDown();
    }

    public void handleSkipTheme(MouseEvent mouseEvent) {
        musicService.skipTheme();
    }

    public void handlePreviousTheme(MouseEvent mouseEvent) {
        musicService.previousTheme();
    }

    public void playBackgroundMusic() {
        musicService.playBackgroundMusic();
    }

}
