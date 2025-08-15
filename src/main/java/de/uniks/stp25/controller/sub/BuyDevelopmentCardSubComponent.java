package de.uniks.stp25.controller.sub;

import de.uniks.stp25.App;
import de.uniks.stp25.model.User;
import de.uniks.stp25.model.dto.DevelopmentCardDTO;
import de.uniks.stp25.service.InGameService;
import de.uniks.stp25.util.NotificationHelper;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.layout.*;
import org.fulib.fx.annotation.controller.Component;
import org.fulib.fx.annotation.event.OnDestroy;
import org.fulib.fx.annotation.event.OnRender;
import org.fulib.fx.annotation.param.Param;
import javafx.util.Callback;
import org.fulib.fx.controller.Subscriber;

import javax.inject.Inject;
import javax.inject.Provider;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

@Component(view = "DevCardAquireMenu.fxml")
public class BuyDevelopmentCardSubComponent extends AnchorPane {

    @FXML
    public Button yesButton;
    @FXML
    public Button noButton;
    @Inject
    NotificationHelper notificationHelper;

    @Param("parent")
    StackPane parent;
    @Param("user")
    User user;
    @Param("closeCallback")
    Callback<BuyDevelopmentCardSubComponent, Void> closeCallback;

    @Inject
    App app;
    @Inject
    InGameService inGameService;
    @Inject
    Provider<ObtainDevelopmentCardSubComponent> obtainDevCardProvider;
    @Inject
    Subscriber subscriber;


    @Inject
    public BuyDevelopmentCardSubComponent() {
    }

    @OnRender
    public void onRender() {
    }

    @FXML
    public void onCancelClicked() {
        if (closeCallback != null) {
            closeCallback.call(this);
        }
    }

    @FXML
    public void onConfirmClicked() {
        if (closeCallback != null) {
            closeCallback.call(this);
        }

        Subscriber actionSubscriber = new Subscriber();
        actionSubscriber.subscribe(
                inGameService.buyDevelopmentCard(inGameService.getGameID()),
                move -> actionSubscriber.subscribe(
                        inGameService.fetchOwnPlayer(),
                        updatedPlayer -> {
                            List<DevelopmentCardDTO> devCards = updatedPlayer.developmentCards();
                            if (devCards == null || devCards.isEmpty()) {
                                Platform.runLater(() -> notificationHelper.showError("No development card received."));
                                return;
                            }
                            List<DevelopmentCardDTO> reversedDevCards = new ArrayList<>(devCards);
                            Collections.reverse(reversedDevCards);

                            String type = reversedDevCards.stream()
                                    .filter(card -> !card.revealed())
                                    .map(DevelopmentCardDTO::type)
                                    .findFirst()
                                    .orElse("unknown");

                            Platform.runLater(() -> {
                                ObtainDevelopmentCardSubComponent cardDialog = obtainDevCardProvider.get();
                                Node renderedDialog = app.initAndRender(cardDialog, Map.of(
                                        "parent", parent,
                                        "cardType", type,
                                        "closeCallback", (Callback<ObtainDevelopmentCardSubComponent, Void>) c -> {
                                            if (parent != null) parent.getChildren().remove(c);
                                            return null;
                                        }
                                ));
                                if (parent != null) {
                                    parent.getChildren().add(renderedDialog);
                                }
                            });
                        },
                        error -> Platform.runLater(() -> notificationHelper.showError("Couldn't fetch player data: " + error.getMessage()))
                ),
                error -> Platform.runLater(() -> {
                    if (error.getMessage() != null && error.getMessage().contains("409")) {
                        notificationHelper.showInfo("The development card stack is empty. No more cards can be bought.");
                    } else {
                        notificationHelper.showError("Couldn't buy a card: " + error.getMessage());
                    }
                })
        );
    }

    @OnDestroy
    public void onDestroy() {
        if (subscriber != null) {
            subscriber.dispose();
        }
    }

}