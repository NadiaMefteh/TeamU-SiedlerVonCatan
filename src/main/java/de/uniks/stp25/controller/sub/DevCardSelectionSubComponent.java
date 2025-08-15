package de.uniks.stp25.controller.sub;

import de.uniks.stp25.App;
import de.uniks.stp25.controller.InGameController;
import de.uniks.stp25.controller.sub.map.MapController;
import de.uniks.stp25.model.Sprite;
import de.uniks.stp25.model.dto.DevelopmentCardDTO;
import de.uniks.stp25.service.InGameService;
import de.uniks.stp25.service.KnightCardService;
import de.uniks.stp25.util.ImageCache;
import de.uniks.stp25.util.NotificationHelper;
import javafx.application.Platform;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.util.Callback;
import org.fulib.fx.annotation.controller.Component;
import org.fulib.fx.annotation.event.OnDestroy;
import org.fulib.fx.annotation.event.OnRender;
import org.fulib.fx.annotation.param.Param;
import org.fulib.fx.controller.Subscriber;

import javax.inject.Inject;
import javax.inject.Provider;
import java.util.Map;

import static de.uniks.stp25.controller.util.DialogNav.showDialog;
import static de.uniks.stp25.util.Constants.*;

import java.util.List;

import static de.uniks.stp25.util.Constants.ACTION_BUILD;
import static de.uniks.stp25.util.Constants.ACTION_ROLL;

@Component(view = "DevelopmentcardsScreen.fxml")
public class DevCardSelectionSubComponent extends StackPane {
    @FXML
    public StackPane rootStackPane;
    @FXML
    public Button cancelButton;
    @FXML
    public Label knightCardCountLabel;
    @FXML
    public Label monopolyCardCountLabel;
    @FXML
    public Label yearOfPlentyCardCountLabel;
    @FXML
    public Label roadBuildingCardCountLabel;
    @FXML
    public Label winningPointCardCountLabel;
    @FXML
    public ImageView knightCardImage;
    @FXML
    public ImageView monopolyCardImage;
    @FXML
    public ImageView yearOfPlentyCardImage;
    @FXML
    public ImageView roadBuildingCardImage;
    @FXML
    public ImageView winningPointCardImage;

    @Param("parent")
    StackPane parent;
    @Param("mapController")
    MapController mapController;
    @Param("dialogContainer")
    StackPane dialogContainer;

    @Inject
    InGameService inGameService;
    @Inject
    NotificationHelper notificationHelper;
    @Inject
    Subscriber subscriber;
    @Inject
    App app;
    @Inject
    Provider<EWCardYearOfPlentyController> ewCardYearOfPlentyControllerProvider;
    @Param("closeHiddenHandCallback")
    Callback<String, Void> closeHiddenHandCallback;
    @Param("inGameController")
    InGameController inGameController;
    @Inject
    KnightCardService knightCardService;

    @Inject
    public DevCardSelectionSubComponent() {
    }

    @OnRender
    public void render() {
        Platform.runLater(() -> {
            BackgroundSize backgroundSize = new BackgroundSize(BackgroundSize.AUTO, BackgroundSize.AUTO, false, false, false, true);
            rootStackPane.setBackground(new Background(new BackgroundImage(ImageCache.get(Sprite.schriftrolle_background_gedreht_schmal),
                    BackgroundRepeat.NO_REPEAT, BackgroundRepeat.NO_REPEAT, BackgroundPosition.DEFAULT, backgroundSize)));
        });
        knightCardCountLabel.setText(countDevCard("knight") + "");
        monopolyCardCountLabel.setText(countDevCard(ACTION_MONOPOLY) + "");
        yearOfPlentyCardCountLabel.setText(countDevCard(ACTION_YEAR_OF_PLENTY) + "");
        roadBuildingCardCountLabel.setText(countDevCard(DEV_CARD_ROAD_BUILDING) + "");
        winningPointCardCountLabel.setText(countDevCard("victory-point") + "");
    }


    @FXML
    private void handlePlayKnightCard() {
        String currentAction = inGameService.currentActionProperty().get();

        if (inGameService.hasPlayedDevelopmentCardThisTurn()) {
            notificationHelper.showInfo("You can only play one development card per turn.");
            return;
        }

        if (inGameService.isNotCurrentPlayer() || !List.of(ACTION_ROLL, ACTION_BUILD).contains(currentAction)) {
            notificationHelper.showInfo("You cannot play a knight card right now.");
            return;
        }

        DevelopmentCardDTO knightCard = findFirstDevCard("knight");
        if (knightCard == null) {
            if (countDevCard("knight") == 0) {
                notificationHelper.showInfo("You don't have a knight card!");
            }
            return;
        }

        inGameController.closeDialog();

        knightCardService.initiateKnightCardPlay();
    }

    @FXML
    private void handlePlayMonopolyCard() {
        if (inGameService.hasPlayedDevelopmentCardThisTurn()) {
            notificationHelper.showInfo("You can only play one development card per turn.");
            return;
        }
        DevelopmentCardDTO monopolyCard = findFirstDevCard(ACTION_MONOPOLY);
    }

    @FXML
    private void handlePlayYearOfPlentyCard() {
        if (inGameService.hasPlayedDevelopmentCardThisTurn()) {
            notificationHelper.showInfo("You can only play one development card per turn.");
            return;
        }

        SimpleBooleanProperty allowedToPlay = new SimpleBooleanProperty(false);
        allowedToPlay.addListener((observable, oldValue, newValue) ->
                showDialog(dialogContainer, ewCardYearOfPlentyControllerProvider.get(), Map.of("dialogContainer", dialogContainer), app));
        handleCardClicked(ACTION_YEAR_OF_PLENTY, allowedToPlay);
    }

    private void handleCardClicked(String type, SimpleBooleanProperty allowedToPlay) {
        DevelopmentCardDTO devCard = findFirstDevCard(type);
        if (devCard != null) {
            if (devCard.locked()) {
                notificationHelper.showInfo("You can play these card next round!");
            } else {
                allowedToPlay.set(true);
            }
        } else {
            notificationHelper.showInfo("You don't have a " + type + "-card!");
        }
    }

    @FXML
    private void handlePlayBuildRoadCard() {
        if (inGameService.hasPlayedDevelopmentCardThisTurn()) {
            notificationHelper.showInfo("You can only play one development card per turn.");
            return;
        }

        SimpleBooleanProperty allowedToPlay = new SimpleBooleanProperty(false);
        allowedToPlay.addListener((observable, oldValue, newValue) ->
                playDevCard());
        handleCardClicked(DEV_CARD_ROAD_BUILDING, allowedToPlay);
    }

    @FXML
    private void handlePlayVictoryPointCard() {

        if (inGameService.hasPlayedDevelopmentCardThisTurn()) {
            notificationHelper.showInfo("You can only play one development card per turn.");
            return;
        }
        DevelopmentCardDTO victoryPoint = findFirstDevCard("victory-point");
    }

    private int countDevCard(String type) {
        int count = 0;
        for (DevelopmentCardDTO devCard : inGameService.getOwnPlayer().getDevCards()) {
            System.out.println(devCard.type());
            if (devCard.type().equals(type) && !devCard.revealed()) {
                count++;
            }
        }
        return count;
    }

    private DevelopmentCardDTO findFirstDevCard(String type) {
        for (DevelopmentCardDTO devCard : inGameService.getOwnPlayer().getDevCards()) {
            if (devCard.type().equals(type) && !devCard.revealed()) {
                return devCard;
            }
        }
        return null;
    }

    private void playDevCard() {
        subscriber.subscribe(inGameService.playDevCard(de.uniks.stp25.util.Constants.DEV_CARD_ROAD_BUILDING),
                moveResponseDTO -> {
                    notificationHelper.showInfo("You played the dev card!");
                    if (closeHiddenHandCallback != null) {
                        closeHiddenHandCallback.call(null);
                    }
                    mapController.handleRoadButton(ACTION_BUILD_ROAD);
                },
                throwable -> System.err.println("Failed to play dev card: " + throwable.getMessage()));
    }

    @FXML
    public void onCancelClicked() {
        inGameController.closeDialog();

    }

    @OnDestroy
    public void destroy() {

    }
}
