package de.uniks.stp25.controller.sub;

import de.uniks.stp25.App;
import de.uniks.stp25.model.Sprite;
import de.uniks.stp25.model.dto.rx.MoveResponseDTO;
import de.uniks.stp25.service.InGameService;
import de.uniks.stp25.service.TradePtPAcceptOfferService;
import de.uniks.stp25.util.Constants;
import de.uniks.stp25.util.ImageCache;
import de.uniks.stp25.util.NotificationHelper;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.*;
import javafx.util.Callback;
import org.fulib.fx.annotation.controller.Component;
import org.fulib.fx.annotation.event.OnDestroy;
import org.fulib.fx.annotation.event.OnRender;
import org.fulib.fx.annotation.param.Param;
import org.fulib.fx.controller.Subscriber;

import javax.inject.Inject;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

@Component(view = "TradeMenuPtPAcceptOffer.fxml")
public class TradeMenuPtPAcceptOfferController extends VBox {
    @FXML
    public Label tradePartnerLabel;
    @FXML
    public Label tradeConditionsLabel;
    @FXML
    VBox rootVBox;

    @Inject
    App app;
    @Inject
    Subscriber subscriber;
    @Inject
    InGameService inGameService;
    @Inject
    NotificationHelper notificationHelper;
    @Inject
    TradePtPAcceptOfferService tradePtPAcceptOfferService;

    @Param("move")
    MoveResponseDTO move;
    @Param("closeTradeMenuCallback")
    Callback<TradeMenuPtPAcceptOfferController, Void> closeTradeMenuCallback;

    private final ChangeListener<Number> tradeFinishedChangeListener = (observable, oldValue, newValue) -> {
        if (newValue.intValue() == 1) closeTradeMenuCallback.call(this);
    };

    @Inject
    public TradeMenuPtPAcceptOfferController() {
    }

    @OnRender
    public void render() {
        tradePtPAcceptOfferService.resetService();

        BackgroundSize backgroundSize = new BackgroundSize(100, 100, true, true, true, false);
        rootVBox.setBackground(new Background(new BackgroundImage(ImageCache.get(Sprite.schriftrolle_background),
                BackgroundRepeat.NO_REPEAT, BackgroundRepeat.NO_REPEAT, BackgroundPosition.DEFAULT, backgroundSize)));
        tradePartnerLabel.setText(inGameService.getPlayerById(move.userId()).getUsername() + " " + "requests following trade:");
        tradeConditionsLabel.setText(buildConditionsString());
        tradePtPAcceptOfferService.tradeCanceled.addListener(this::handleTradeCanceled);
    }

    private void handleTradeCanceled(ObservableValue<? extends Boolean> observableValue, Boolean oldValue, Boolean newValue) {
        if (newValue) {
            notificationHelper.showInfo("Trade was terminated without your participation. Either the owner of the trade " +
                    "canceled the trade or they has traded with another player.");
            closeTradeMenuCallback.call(this);
        }
    }

    private String buildConditionsString() {
        Map<String, Integer> receive = new HashMap<>();
        Map<String, Integer> costs = new HashMap<>();
        move.resources().forEach((key, value) -> {
            // Replace the server resource with the custom ressources
            String resourceName = Constants.RESOURCES_MAP.getOrDefault(key, key);
            if (value < 0) {
                receive.put(resourceName, Math.abs(value));  // is sent by server with negative values
            } else {
                costs.put(resourceName, value);
            }
        });
        StringBuilder conditions = new StringBuilder();
        conditionsAppendAll(conditions, receive.entrySet());
        conditions.append(" for ");
        conditionsAppendAll(conditions, costs.entrySet());
        return conditions.toString();
    }

    private void conditionsAppendAll(StringBuilder conditions, Set<Map.Entry<String, Integer>> entries) {
        for (Map.Entry<String, Integer> entry : entries) {
            conditions.append(entry.getValue()).append(" ").append(entry.getKey()).append(", ");
        }
        if (!conditions.isEmpty()) {
            conditions.delete(conditions.length() - 2, conditions.length());
        }
    }

    public void declineTradeButtonPressed() {
        closeTradeMenuCallback.call(this);
    }

    public void acceptTradeButtonPressed() {
        tradePtPAcceptOfferService.acceptTrade(move);
        tradePtPAcceptOfferService.getTradeFinished().addListener(tradeFinishedChangeListener);

    }

    @OnDestroy
    public void destroy() {
        tradePtPAcceptOfferService.resetService();
        subscriber.dispose();
        tradePtPAcceptOfferService.tradeCanceled.removeListener(this::handleTradeCanceled);
        tradePtPAcceptOfferService.getTradeFinished().removeListener(tradeFinishedChangeListener);
    }
}
