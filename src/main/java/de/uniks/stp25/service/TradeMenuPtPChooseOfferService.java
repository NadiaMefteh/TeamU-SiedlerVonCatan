package de.uniks.stp25.service;

import de.uniks.stp25.model.InGamePlayer;
import de.uniks.stp25.model.dto.rx.MoveResponseDTO;
import de.uniks.stp25.model.dto.tx.CreateMoveDTO;
import de.uniks.stp25.network.REST.PioneersApiService;
import de.uniks.stp25.util.NotificationHelper;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import org.fulib.fx.controller.Subscriber;

import javax.inject.Inject;
import javax.inject.Singleton;

import static de.uniks.stp25.util.Constants.ACTION_ACCEPT;
import static de.uniks.stp25.util.UtilMethods.invertResources;

@Singleton
public class TradeMenuPtPChooseOfferService {

    public ObservableList<InGamePlayer> possibleTradePartners = FXCollections.observableArrayList();
    private MoveResponseDTO move;
    @Inject
    InGameService inGameService;
    @Inject
    TradeMenuPtPInitService initService;
    @Inject
    PioneersApiService pioneersApiService;

    @Inject
    public TradeMenuPtPChooseOfferService() {

    }

    public void addTradeOption(MoveResponseDTO move) {
        this.move = move;
        possibleTradePartners.add(inGameService.getPlayerById(move.userId()));
    }

    public void tradeWithPartner(Subscriber subscriber, NotificationHelper notificationHelper, SimpleIntegerProperty tradeFinished,InGamePlayer partner) {
        subscriber.subscribe(pioneersApiService.createMove(inGameService.getGameID(), new CreateMoveDTO(
                        ACTION_ACCEPT,
                        null,
                        invertResources(move.resources()),
                        partner.getUserId(),
                        null,
                null
                )),
                moveResponseDTO -> {
                    notificationHelper.showInfo("Trade with " + partner.getUsername() + " completed.");
                    tradeFinished.setValue(1);
                },
                throwable -> {
                    notificationHelper.showError("Failed to trade with " + partner.getUsername() + ": " + throwable.getMessage());
                    tradeFinished.setValue(2);
                });
    }

    public void resetService() {
        possibleTradePartners.clear();
        move = null;
    }

    public void cancelTrade(Subscriber subscriber, NotificationHelper notificationHelper, SimpleIntegerProperty cancellationState) {
        subscriber.subscribe(pioneersApiService.createMove(inGameService.getGameID(), new CreateMoveDTO(
                        ACTION_ACCEPT,
                        null,
                        null,
                        null,
                        null,
                null
                )),
                moveResponseDTO -> {
                    notificationHelper.showInfo("Trade successfully canceled.");
                    cancellationState.set(1);
                }, throwable -> {
                    notificationHelper.showError("Failed to cancel trade: " + throwable.getMessage());
                    cancellationState.set(2);
                });
    }
}
