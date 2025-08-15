package de.uniks.stp25.controller.sub;

import de.uniks.stp25.model.InGamePlayer;
import de.uniks.stp25.model.Sprite;
import de.uniks.stp25.service.TradeMenuPtPChooseOfferService;
import de.uniks.stp25.util.ImageCache;
import de.uniks.stp25.util.NotificationHelper;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.value.ChangeListener;
import javafx.event.Event;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.layout.*;
import javafx.util.Callback;
import org.fulib.fx.annotation.controller.Component;
import org.fulib.fx.annotation.event.OnDestroy;
import org.fulib.fx.annotation.event.OnRender;
import org.fulib.fx.annotation.param.Param;
import org.fulib.fx.controller.Subscriber;

import javax.inject.Inject;
import java.util.ArrayList;

@Component(view = "TradeMenuPtPChoose.fxml")
public class TradeMenuPtPChooseController extends VBox {
    @FXML
    public ListView<InGamePlayer> playerListView;
    @FXML
    public Button cancelTradeButton;
    @FXML
    VBox rootVBox;

    @Inject
    public TradeMenuPtPChooseOfferService tradeMenuPtPChooseOfferService;
    @Inject
    Subscriber subscriber;
    @Inject
    NotificationHelper notificationHelper;

    @Param("closeTradeMenuCallback")
    static Callback<TradeMenuPtPChooseController, Void> callback;

    private final ChangeListener<Number> cancellationStatechangeListener = (observable, oldValue, newValue) -> callback.call(this);
    private final ArrayList<SimpleIntegerProperty> cancellationStates = new ArrayList<>();

    @Inject
    public TradeMenuPtPChooseController() {

    }

    @OnRender
    public void render() {
        BackgroundSize backgroundSize = new BackgroundSize(100, 100, true, true, true, false);
        rootVBox.setBackground(new Background(new BackgroundImage(ImageCache.get(Sprite.schriftrolle_background),
                BackgroundRepeat.NO_REPEAT, BackgroundRepeat.NO_REPEAT, BackgroundPosition.DEFAULT, backgroundSize)));

        tradeMenuPtPChooseOfferService.resetService();

        playerListView.setItems(tradeMenuPtPChooseOfferService.possibleTradePartners);
        playerListView.setCellFactory(inGamePlayerListView ->
                new TradePartnerCell(tradeMenuPtPChooseOfferService, this, subscriber, notificationHelper));
    }

    public void handleOnCancelTradeClicked(Event event) {
        SimpleIntegerProperty cancellationState = new SimpleIntegerProperty(0);// 0: nothing done, 1: canceled, 2: error
        tradeMenuPtPChooseOfferService.cancelTrade(subscriber, notificationHelper, cancellationState);
        cancellationState.addListener(cancellationStatechangeListener);
        cancellationStates.add(cancellationState);
    }

    @OnDestroy
    public void destroy() {
        tradeMenuPtPChooseOfferService.resetService();
        playerListView.getItems().clear();
        cancellationStates.forEach(cancellationState -> cancellationState.removeListener(cancellationStatechangeListener));
    }

    private static class TradePartnerCell extends ListCell<InGamePlayer> {
        private final Button button = new Button();
        private InGamePlayer player;
        private final SimpleIntegerProperty tradeFinished = new SimpleIntegerProperty(0);
        private final ArrayList<ChangeListener<Number>> tradeFinishedChangeListeners = new ArrayList<>();

        public TradePartnerCell(TradeMenuPtPChooseOfferService tradePtPService, TradeMenuPtPChooseController controller, Subscriber subscriber, NotificationHelper notificationHelper) {
            this.setAlignment(Pos.CENTER);
            button.setStyle(
                    "-fx-background-color: transparent;" +
                            "-fx-border-color: #040303;" +
                            "-fx-border-width: 1px;" +
                            "-fx-border-radius: 0;" +
                            "-fx-text-fill: #040303;" +
                            "-fx-background-radius: 0;" +
                            "-fx-padding: 5 10;" // Optional: Padding
            );
            button.setOnAction(event -> {
                if (player != null)
                    tradePtPService.tradeWithPartner(subscriber, notificationHelper, tradeFinished, player);
            });
            ChangeListener<Number> tradeFinishedChangeListener = (observable, oldValue, newValue) -> callback.call(controller);
            tradeFinished.addListener(tradeFinishedChangeListener);
            tradeFinishedChangeListeners.add(tradeFinishedChangeListener);
        }

        @Override
        public void updateItem(InGamePlayer item, boolean empty) {
            super.updateItem(item, empty);

            if (item != null) {
                player = item;
                button.setText(item.getUsername());
                setGraphic(button);
            }
        }

        @OnDestroy
        public void onDestroy() {
            tradeFinishedChangeListeners.forEach(tradeFinished::removeListener);
        }
    }
}
