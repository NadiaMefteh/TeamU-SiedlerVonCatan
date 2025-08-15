package de.uniks.stp25.service;

import de.uniks.stp25.App;
import de.uniks.stp25.model.InGamePlayer;
import de.uniks.stp25.model.dto.rx.MoveResponseDTO;
import de.uniks.stp25.model.dto.tx.CreateMoveDTO;
import de.uniks.stp25.network.REST.PioneersApiService;
import de.uniks.stp25.util.NotificationHelper;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleIntegerProperty;
import org.fulib.fx.controller.Subscriber;
import retrofit2.HttpException;

import javax.inject.Inject;
import javax.inject.Singleton;
import java.util.HashMap;
import java.util.Map;

import static de.uniks.stp25.util.Constants.ACTION_OFFER;
import static de.uniks.stp25.util.UtilMethods.invertResources;

@Singleton
public class TradePtPAcceptOfferService {
    @Inject
    App app;
    @Inject
    Subscriber subscriber;
    @Inject
    InGameService inGameService;
    @Inject
    PioneersApiService pioneersApiService;
    @Inject
    NotificationHelper notificationHelper;
    public SimpleIntegerProperty tradeFinished = new SimpleIntegerProperty(0); // 0: not finished, 1: finished, 2: error
    public SimpleBooleanProperty tradeCanceled = new SimpleBooleanProperty(false);
    public InGamePlayer partner;

    public SimpleIntegerProperty getTradeFinished() {
        return tradeFinished;
    }

    @Inject
    public TradePtPAcceptOfferService() {
    }

    public void acceptTrade(MoveResponseDTO move) {
        if (hasEnoughResources(move.resources())) {
            subscriber.subscribe(pioneersApiService.createMove(move.gameId(), new CreateMoveDTO(
                    ACTION_OFFER,
                    null,
                    invertResources(move.resources()),
                    null,
                    null,
                    null
            )), moveResponseDTO -> tradeFinished.set(1), throwable -> {
                if (throwable instanceof HttpException httpException) {
                    notificationHelper.showError("Internal error occurred. Please try again. Or let the other player " +
                            "send the trade again\n" + "Error: " + httpException.getMessage());
                } else {
                    notificationHelper.showError("Internal error occurred. Please try again. Or let the other player send the trade again");
                }
                tradeFinished.set(2);
            });
        } else {
            notificationHelper.showError("You don’t have enough resources for this trade.");
            tradeFinished.set(2);
        }
    }

    private boolean hasEnoughResources(HashMap<String, Integer> resources) {
        Map<String, Integer> inventory = inGameService.getOwnPlayer().resourceProperty();
        for (Map.Entry<String, Integer> entry : resources.entrySet()) {
            if (entry.getValue() > inventory.getOrDefault(entry.getKey(), 0)) {
                return false;
            }
        }
        return true;
    }

    public void cancelTrade() {
        tradeCanceled.set(true);
    }

    public void resetService() {
        tradeFinished.set(0);
        tradeCanceled.set(false);
        partner = null;
        if(subscriber != null) subscriber.dispose();
    }
}
