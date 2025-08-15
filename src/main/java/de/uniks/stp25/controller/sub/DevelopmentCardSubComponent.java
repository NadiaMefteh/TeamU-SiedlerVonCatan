package de.uniks.stp25.controller.sub;

import de.uniks.stp25.App;
import de.uniks.stp25.Main;
import de.uniks.stp25.controller.InGameController;
import de.uniks.stp25.controller.sub.map.MapController;
import de.uniks.stp25.model.Sprite;
import de.uniks.stp25.model.User;
import de.uniks.stp25.model.dto.rx.GameResponseDTO;
import de.uniks.stp25.service.InGameService;
import de.uniks.stp25.service.KnightCardService;
import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.collections.ListChangeListener;
import javafx.collections.MapChangeListener;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.effect.Glow;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.util.Callback;
import javafx.util.Duration;
import org.fulib.fx.annotation.controller.Component;
import org.fulib.fx.annotation.event.OnDestroy;
import org.fulib.fx.annotation.event.OnRender;
import org.fulib.fx.annotation.param.Param;

import javax.inject.Inject;
import javax.inject.Provider;
import java.util.Map;
import java.util.Objects;

@Component(view = "DevCard.fxml")
public class DevelopmentCardSubComponent extends AnchorPane {

    @Inject
    public DevelopmentCardSubComponent() {
    }

    @FXML
    AnchorPane rootPane;
    @FXML
    ImageView devImage;
    @FXML
    Label knightCounter;
    @Param("sprite")
    Sprite sprite;
    @Param("gameResponseDto")
    GameResponseDTO game;
    @Param("inGameService")
    InGameService inGameService;
    @Param("user")
    User user;
    @Param("devCardBox")
    HBox devCardBox;
    @Param("inGameController")
    InGameController inGameController;
    @Inject
    App app;
    @Inject
    Provider<BuyDevelopmentCardSubComponent> buyDevelopmentCardSubComponentProvider;
    @Inject
    Provider<DevCardSelectionSubComponent> devCardSelectionSubComponentProvider;
    @Inject
    KnightCardService knightCardService;

    @Param("dialogContainer")
    StackPane dialogContainer;
    @Param("mapController")
    MapController mapController;

    @OnRender
    public void render() {
        devImage.setImage(new Image(Objects.requireNonNull(
                Main.class.getResource(sprite.getPath())
        ).toExternalForm()));

        if (sprite == Sprite.devCard) {
            rootPane.setOpacity(0.5);

            Runnable updateDevCardState = () -> Platform.runLater(() -> {
                Map<String, Integer> resources = inGameService.getOwnPlayer().resourceProperty();
                boolean hasEnoughResources = resources.getOrDefault("ore", 0) >= 1
                        && resources.getOrDefault("grain", 0) >= 1
                        && resources.getOrDefault("wool", 0) >= 1;

                boolean canClick = inGameService.getCurrentPlayerIds().contains(user.getUserID())
                        && inGameService.currentActionProperty().get().equals("build") && hasEnoughResources;

                rootPane.setMouseTransparent(!canClick);
                rootPane.setOpacity(canClick ? 1.0 : 0.5);

                if (canClick) {
                    Glow glow = new Glow(0.0);
                    rootPane.setEffect(glow);

                    Timeline timeline = new Timeline(
                            new KeyFrame(Duration.ZERO, new KeyValue(glow.levelProperty(), 0.0)),
                            new KeyFrame(Duration.seconds(0.5), new KeyValue(glow.levelProperty(), 1.0)),
                            new KeyFrame(Duration.seconds(1.0), new KeyValue(glow.levelProperty(), 0.0))
                    );
                    timeline.setCycleCount(Animation.INDEFINITE);
                    timeline.setAutoReverse(true);
                    timeline.play();

                    rootPane.setOnMouseClicked(event -> {

                        BuyDevelopmentCardSubComponent component = buyDevelopmentCardSubComponentProvider.get();
                        Node renderedComponent = app.initAndRender(component, Map.of(
                                "parent", dialogContainer,
                                "user", user,
                                "closeCallback", (Callback<BuyDevelopmentCardSubComponent, Void>) c -> {
                                    dialogContainer.getChildren().remove(c);
                                    return null;
                                }
                        ));

                        dialogContainer.getChildren().add(renderedComponent);
                        dialogContainer.setVisible(true);
                        dialogContainer.setMouseTransparent(false);
                    });
                } else {
                    rootPane.setEffect(null);
                    rootPane.setOnMouseClicked(null);
                }
            });

            updateDevCardState.run();

            inGameService.currentActionProperty().addListener((obs, old, newVal) -> updateDevCardState.run());
            inGameService.getOwnPlayer().resourceProperty().addListener(
                    (MapChangeListener<String, Integer>) change -> updateDevCardState.run()
            );
            Platform.runLater(() -> inGameService.getCurrentPlayerIds().addListener((ListChangeListener<? super String>) change -> updateDevCardState.run()));
        } else if (sprite == Sprite.hiddenHandCard) {
            rootPane.setDisable(false);
            rootPane.setOnMouseClicked(event -> {
                DevCardSelectionSubComponent component = devCardSelectionSubComponentProvider.get();
                inGameController.showDialog(component, Map.of(
                        "inGameController", inGameController,
                        "mapController", mapController,
                        "dialogContainer", this.dialogContainer
                ));
            });

        } else if (sprite == Sprite.knightCounterIcon) {
            setupKnightCounterLogic();

        } else {
            rootPane.setOnMouseClicked(null);
            rootPane.setDisable(true);
            if (knightCounter != null) {
                knightCounter.setVisible(false);
            }
        }
    }

    private void setupKnightCounterLogic() {
        if (knightCounter != null) {
            knightCounter.setVisible(true);

            knightCounter.textProperty().bind(knightCardService.playedKnightsCountProperty().asString());
        }
        rootPane.setDisable(true);
    }

    @OnDestroy
    public void onDestroy() {
        if (knightCounter != null) {
            knightCounter.textProperty().unbind();
        }

    }
}