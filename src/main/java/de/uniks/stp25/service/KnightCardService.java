package de.uniks.stp25.service;

import de.uniks.stp25.controller.InGameController;
import de.uniks.stp25.controller.sub.InfoDialogController;
import de.uniks.stp25.model.InGamePlayer;
import de.uniks.stp25.model.Sprite;
import de.uniks.stp25.model.User;
import de.uniks.stp25.util.ImageCache;
import javafx.application.Platform;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.scene.image.Image;

import javax.inject.Inject;
import javax.inject.Provider;
import javax.inject.Singleton;
import java.util.Map;

import de.uniks.stp25.util.NotificationHelper;
import org.fulib.fx.controller.Subscriber;
import retrofit2.HttpException;


@Singleton
public class KnightCardService {

    private final InGameService inGameService;
    private final User user;
    private final Provider<InfoDialogController> infoDialogProvider;
    private final NotificationHelper notificationHelper;
    private final IntegerProperty playedKnightsCount = new SimpleIntegerProperty(0);


    private InGameController inGameController;

    @Inject
    public KnightCardService(InGameService inGameService,
                             User user,
                             Provider<InfoDialogController> infoDialogProvider,
                             NotificationHelper notificationHelper) {
        this.inGameService = inGameService;
        this.user = user;
        this.infoDialogProvider = infoDialogProvider;
        this.notificationHelper = notificationHelper;
    }

    public void init(InGameController inGameController) {
        this.inGameController = inGameController;
    }

    public void initiateKnightCardPlay() {
        if (inGameController == null) {
            System.err.println("KnightCardService not initialized! Call init() first.");
            return;
        }

        Subscriber actionSubscriber = new Subscriber();
        actionSubscriber.subscribe(
                inGameService.playKnightCard(),
                response -> {
                },
                error -> {
                    if (!(error instanceof HttpException httpEx && httpEx.code() == 403)) {
                        Platform.runLater(() -> notificationHelper.showError("Could not play knight card: " + error.getMessage()));
                    }
                }
        );
    }

    public void checkLargestArmy(InGamePlayer challenger, int playedKnights) {
        if (challenger.getUserId().equals(user.getUserID())) {
            Platform.runLater(() -> setPlayedKnightsCount(playedKnights));
        }

        if (playedKnights < 3 || playedKnights <= inGameService.getArmySizeToBeat()) {
            return;
        }

        InGamePlayer previousHolder = inGameService.getLargestArmyHolder();
        inGameService.setLargestArmyHolder(challenger);
        inGameService.setArmySizeToBeat(playedKnights);

        showLargestArmyNotifications(challenger, previousHolder);
    }

    private void showLargestArmyNotifications(InGamePlayer newHolder, InGamePlayer previousHolder) {
        if (inGameController == null) {
            System.err.println("KnightCardService not initialized! Call init() first.");
            return;
        }

        Platform.runLater(() -> {
            String title = "";
            String message = "";
            Image icon = ImageCache.get(Sprite.largest_army);
            boolean showDialog = true;

            if (previousHolder == null) {
                title = "A New Power!";
                message = "Victory favors the bold. " + newHolder.getUsername() + " claims the largest army and reshapes the fate of Catan.";
            } else if (!previousHolder.getUserId().equals(newHolder.getUserId())) {
                if (previousHolder.getUserId().equals(user.getUserID())) {
                    title = "Reign Ended!";
                    message = "Your reign has ended! " + newHolder.getUsername() + " now commands the largest army. The 2 victory points are hers/his.";
                } else {
                    title = "Power Shift!";
                    message = "A new power rises. " + newHolder.getUsername() + " now commands the largest army.";
                }
            } else {
                showDialog = false;
            }

            if (showDialog) {
                InfoDialogController dialog = infoDialogProvider.get();
                inGameController.showDialog(dialog, Map.of(
                        "title", title,
                        "message", message,
                        "image", icon,
                        "inGameController", inGameController
                ));
            }
        });
    }

    public IntegerProperty playedKnightsCountProperty() {
        return playedKnightsCount;
    }


    public void setPlayedKnightsCount(int count) {
        this.playedKnightsCount.set(count);
    }

    public void reset() {
        Platform.runLater(() -> playedKnightsCount.set(0));
    }
}