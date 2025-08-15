package de.uniks.stp25.controller;

import de.uniks.stp25.App;
import de.uniks.stp25.Main;
import de.uniks.stp25.controller.sub.MusicController;
import de.uniks.stp25.controller.sub.map.MapCreationController;
import de.uniks.stp25.controller.sub.map.MapEditorSelectionController;
import de.uniks.stp25.model.Sprite;
import de.uniks.stp25.util.ImageCache;
import jakarta.inject.Inject;
import javafx.beans.value.ChangeListener;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import org.fulib.fx.annotation.controller.Controller;
import org.fulib.fx.annotation.controller.Title;
import org.fulib.fx.annotation.event.OnDestroy;
import org.fulib.fx.annotation.event.OnRender;
import org.fulib.fx.controller.Subscriber;

import javax.inject.Provider;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import static de.uniks.stp25.controller.util.DialogNav.showDialog;

@Title("MapEditorLobby")
@Controller
public class MapEditorLobbyController extends BaseController {
    @FXML
    public StackPane rootStackPane;
    @FXML
    public HBox musicControllerBox;
    @FXML
    public VBox contentVBox;
    @FXML
    public Button createMapButton;
    @FXML
    public Button myMapsButton;
    @FXML
    public ImageView optionsView;
    @FXML
    public VBox optionsVBox;
    @FXML
    public VBox overlayVBox;
    private ChangeListener<Number> widthListener;
    private ChangeListener<Number> heightListener;
    @FXML
    private ImageView backgroundView;
    private List<Node> originalContent;
    private ImageView leaveGameImg;
    private ImageView musicImg;

    @Inject
    MusicController musicController;
    @Inject
    Provider<MapCreationController> MapCreationControllerProvider;
    @Inject
    Provider<MapEditorSelectionController> mapEditorSelectionControllerProvider;

    @Inject
    public MapEditorLobbyController(App app, Subscriber subscriber) {
        super(app, subscriber);
    }

    @OnRender
    public void render() {
        setBackground();
        musicControllerBox.getChildren().add(app.initAndRender(musicController));
        optionsView.setOnMouseClicked(this::handleOptionsClick);
        createMusicImg();
        createLeaveImg();
    }

    private void setBackground() {
        backgroundView = new ImageView(
                new Image(Objects.requireNonNull(Main.class.getResource("images/MapEditor/mapEditorBackground.png")).toExternalForm())
        );
        backgroundView.setPreserveRatio(false);
        backgroundView.setFitWidth(rootStackPane.getWidth());
        backgroundView.setFitHeight(rootStackPane.getHeight());
        widthListener = (obs, oldVal, newVal) -> backgroundView.setFitWidth(newVal.doubleValue());
        heightListener = (obs, oldVal, newVal) -> backgroundView.setFitHeight(newVal.doubleValue());
        rootStackPane.widthProperty().addListener(widthListener);
        rootStackPane.heightProperty().addListener(heightListener);
        rootStackPane.getChildren().addFirst(backgroundView);
    }

    private void handleOptionsClick(MouseEvent mouseEvent) {
        if (optionsVBox.getChildren().size() == 1) {
            optionsVBox.getChildren().add(musicImg);
            optionsVBox.getChildren().add(leaveGameImg);
        } else {
            optionsVBox.getChildren().remove(musicImg);
            optionsVBox.getChildren().remove(leaveGameImg);
            musicControllerBox.setVisible(false);
        }
    }

    public void onOptionsClick() {
        if (optionsVBox.getChildren().size() == 1) {
            optionsVBox.getChildren().add(musicImg);
            optionsVBox.getChildren().add(leaveGameImg);
        } else {
            optionsVBox.getChildren().remove(musicImg);
            optionsVBox.getChildren().remove(leaveGameImg);
            musicControllerBox.setVisible(false);
        }
    }

    private void createMusicImg() {
        musicImg = new ImageView(ImageCache.get(Sprite.music_options));
        musicImg.setFitHeight(88);
        musicImg.setFitWidth(88);
        musicImg.setOnMouseClicked(event -> musicControllerBox.setVisible(!musicControllerBox.isVisible()));
    }

    private void createLeaveImg() {
        leaveGameImg = new ImageView(ImageCache.get(Sprite.leave_game));
        leaveGameImg.setFitHeight(88);
        leaveGameImg.setFitWidth(88);
        leaveGameImg.setOnMouseClicked(event -> {
            app.show("/lobby");
            if (musicControllerBox.isVisible()) {
                musicControllerBox.setVisible(false);
            }
        });
    }

    public void onCreateNewMap() {
        if (originalContent == null) originalContent = new ArrayList<>(contentVBox.getChildren());
        contentVBox.getChildren().clear();
        contentVBox.getChildren().add(app.initAndRender(MapCreationControllerProvider.get(), Map.of("lobby", this)));
    }

    public void onEditMyMaps() {
        if (originalContent == null) originalContent = new ArrayList<>(contentVBox.getChildren());
        showDialog(contentVBox, mapEditorSelectionControllerProvider.get(),
                Map.of("lobby", this, "overlayVBox", overlayVBox), app);
    }

    public void cancel() {
        contentVBox.getChildren().clear();
        if (originalContent != null) {
            contentVBox.getChildren().addAll(originalContent);
        }
    }

    @OnDestroy
    public void onDestroy() {
        subscriber.dispose();
        super.destroy();
        if (widthListener != null) {
            rootStackPane.widthProperty().removeListener(widthListener);
        }
        if (heightListener != null) {
            rootStackPane.heightProperty().removeListener(heightListener);
        }
    }
}

