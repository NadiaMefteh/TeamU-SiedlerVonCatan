package de.uniks.stp25.controller.sub;


import de.uniks.stp25.App;
import de.uniks.stp25.Main;
import de.uniks.stp25.model.InGamePlayer;
import de.uniks.stp25.model.Sprite;
import de.uniks.stp25.model.User;
import de.uniks.stp25.service.InGameService;
import de.uniks.stp25.util.ImageCache;
import de.uniks.stp25.util.ImageCreation;
import de.uniks.stp25.util.NotificationHelper;
import jakarta.inject.Inject;
import jakarta.inject.Provider;
import javafx.application.Platform;
import javafx.beans.value.ChangeListener;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import org.fulib.fx.annotation.controller.Component;
import org.fulib.fx.annotation.event.OnDestroy;
import org.fulib.fx.annotation.event.OnRender;
import org.fulib.fx.annotation.param.Param;

import java.util.HashMap;
import java.util.Objects;

import static de.uniks.stp25.util.Constants.RESOURCES;
import static de.uniks.stp25.util.Constants.UNKNOWN;

@Component(view = "PlayerCard.fxml")
public class PlayerCardController extends VBox {
    @FXML
    public ImageView playerImage;
    @FXML
    public ImageView resourceList;
    @FXML
    public Label resourceCount;
    @FXML
    public VBox backgroundColor;
    @FXML
    public StackPane stackpaneColor;
    @FXML
    public ImageView longestRoadIcon;
    @FXML
    public Label playerName;
    @FXML
    public Label victoryPointsLabel;
    @FXML
    public ImageView largestArmyIcon;

    @Inject
    App app;
    @Inject
    User user;
    @Inject
    InGameService inGameService;
    @Inject
    Provider<HoverCardRoad> hoverCardRoadProvider;
    @Inject
    NotificationHelper notificationHelper;

    @Param("player")
    InGamePlayer player;
    @Param("colorMap")
    HashMap<String, String> colorMap;
    @Param("hoverFieldContainerRoad")
    HBox hoverFieldContainerRoad;

    private final ChangeListener<Boolean> isCurrentPlayerChangeListener = (change, oldValue, newValue) -> Platform.runLater(() -> setCurrentPlayerColor(newValue));
    private final ChangeListener<Number> roadLengthChangeListener = (change, oldValue, newValue) -> Platform.runLater(this::setLongestRoadIcon);
    private final ChangeListener<Number> victoryPointsChangeListener = (change, oldValue, newValue) -> Platform.runLater(() -> setVictoryPointsLabel(newValue.intValue()));
    private final ChangeListener<InGamePlayer> largestArmyListener = (obs, oldHolder, newHolder) -> Platform.runLater(this::updateLargestArmyIcon);

    @Inject
    public PlayerCardController() {
    }

    @OnRender
    public void render() {
        longestRoadIcon.setImage(null);
        largestArmyIcon.setImage(null);
        playerName.setText(player.getUsername());
        if (colorMap.containsKey(player.getUserId())) {
            playerImage.setImage(ImageCreation.paintImageInColor(ImageCache.get(Sprite.user), Color.valueOf(colorMap.get(player.getUserId()))));
        } else {
            playerImage.setImage(ImageCreation.paintImageInColor(ImageCache.get(Sprite.user), Color.GRAY));
        }
        player.isCurrentPlayerProperty().addListener(isCurrentPlayerChangeListener);
        inGameService.largestArmyHolderProperty().addListener(largestArmyListener);
        resourceList.setImage(ImageCache.get(Sprite.resource_card_unknown));
        setCurrentPlayerColor(player.isCurrentPlayer());
        updateCardCount();
        player.getRoadLengthProperty().addListener(roadLengthChangeListener);
        player.getVictoryPointsProperty().addListener(victoryPointsChangeListener);
        updateLargestArmyIcon();
    }

    private void setVictoryPointsLabel(int newValue) {
        victoryPointsLabel.setText(String.valueOf(newValue));
    }

    public void setLongestRoadIcon() {
        if (inGameService.getUserWithLongestRoad() != null) {
            if (player.getUserId().equals(inGameService.getUserWithLongestRoad().getUserId())) {
                longestRoadIcon.setImage(new Image(Objects.requireNonNull(Main.class.getResource("images/InGame/Sonstiges/longest_trade_route.png")).toExternalForm()));
            } else longestRoadIcon.setImage(null);

        } else longestRoadIcon.setImage(null);


    }

    public void setCurrentPlayerColor(boolean isCurrentPlayer) {
        if (isCurrentPlayer) {
            backgroundColor.setStyle("-fx-background-color: white; -fx-background-radius: 10; -fx-border-color: black; -fx-border-width: 2; -fx-border-radius: 8;");
        } else {
            backgroundColor.setStyle("-fx-background-color: #6A8CAC; -fx-background-radius: 10; -fx-border-color: black; -fx-border-width: 2; -fx-border-radius: 8;");
        }
        playerName.setStyle("-fx-background-color: transparent; -fx-border-color: transparent;");
        resourceList.setStyle("-fx-background-color: #F5F5DC; -fx-background-radius: 10; -fx-border-color: #B8860B; -fx-border-width: 2; -fx-border-radius: 8;");
        stackpaneColor.setStyle("-fx-background-color: #F5F5DC; -fx-background-radius: 10; -fx-border-color: #B8860B; -fx-border-width: 2; -fx-border-radius: 8;");
    }

    public void updateCardCount() {
        if (player.getUserId().equals(user.getUserID())) {
            int count = 0;
            for (String resource : RESOURCES) {
                if (player.resourceProperty().containsKey(resource)) {
                    count += player.resourceProperty().get(resource);
                }
            }
            resourceCount.setText(String.valueOf(count));
        } else {
            if (player.resourceProperty().containsKey(UNKNOWN)) {
                resourceCount.setText(String.valueOf(player.resourceProperty().get(UNKNOWN)));
            } else {
                resourceCount.setText("0");
            }
        }
    }
    private void updateLargestArmyIcon() {
        InGamePlayer currentHolder = inGameService.getLargestArmyHolder();
        if (currentHolder != null && currentHolder.getUserId().equals(player.getUserId())) {
            Image icon = ImageCache.get(Sprite.largest_army);

            if (icon == null) {
                notificationHelper.showError("UI-Fehler: largest_army Icon missing!");
                return;
            }
            largestArmyIcon.setImage(ImageCache.get(Sprite.largest_army));
            largestArmyIcon.setVisible(true);
        } else {
            largestArmyIcon.setImage(null);
            largestArmyIcon.setVisible(false);
        }
    }

    @FXML
    private void onLongestRouteHover() {
        if (longestRoadIcon.getImage() == null) {
            return;
        }
        hoverFieldContainerRoad.getChildren().clear();
        HoverCardRoad hoverCard = hoverCardRoadProvider.get();
        hoverFieldContainerRoad.getChildren().add(app.initAndRender(hoverCard));
    }

    @FXML
    private void onLongestRouteExit() {
        hoverFieldContainerRoad.getChildren().clear();
    }

    @OnDestroy
    public void onDestroy() {
        player.isCurrentPlayerProperty().removeListener(isCurrentPlayerChangeListener);
        player.getRoadLengthProperty().removeListener(roadLengthChangeListener);
        player.getVictoryPointsProperty().removeListener(victoryPointsChangeListener);
        inGameService.largestArmyHolderProperty().removeListener(largestArmyListener);
    }
}
