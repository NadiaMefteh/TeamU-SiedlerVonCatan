package de.uniks.stp25.service;


import de.uniks.stp25.model.dto.tx.CreateMoveDTO;
import de.uniks.stp25.network.REST.PioneersApiService;
import de.uniks.stp25.util.NotificationHelper;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.IntegerProperty;
import javafx.collections.FXCollections;
import javafx.collections.MapChangeListener;
import javafx.collections.ObservableMap;
import org.fulib.fx.controller.Subscriber;

import javax.inject.Inject;
import javax.inject.Singleton;
import java.util.HashMap;

import static de.uniks.stp25.util.Constants.ACTION_BUILD;
import static de.uniks.stp25.util.Constants.RESOURCES_MAP;

@Singleton
public class TradeMenuPtPInitService {
    public final ObservableMap<String, Integer> resourceMap;
    private final ObservableMap<String, Integer> possibleOfferResourceMap;
    private final ObservableMap<String, Integer> selectedOfferResourceMap = FXCollections.observableHashMap();
    private final ObservableMap<String, Integer> selectedDemandResourceMap = FXCollections.observableHashMap();
    private HashMap<String, Integer> referenceResourceMap; // used to handle changes of resourceMap

    public final int MAX_NUM_RESOURCE_TRADE = Integer.MAX_VALUE;// max number of cards to trade from one resource at a time
    @Inject
    InGameService inGameService;
    @Inject
    PioneersApiService pioneersApiService;
    @Inject
    NotificationHelper notificationHelper;
    private HashMap<String, Integer> tradeConditions;

    @Inject
    public TradeMenuPtPInitService(InGameService inGameService) {
        this.inGameService = inGameService;
        resourceMap = inGameService.getOwnPlayer().resourceProperty();    // get the current resources of the player
        resourceMap.addListener(this::handleResourceMapChanged);
        referenceResourceMap = new HashMap<>(resourceMap);
        possibleOfferResourceMap = FXCollections.observableMap(referenceResourceMap);    // local copy
    }

    public void initiateTrade(BooleanProperty cancelClicked, BooleanProperty tradeClicked, Subscriber subscriber) {
        if (!cancelClicked.get()) { // could happen when a trade menu isn't closed fast enough
            tradeConditions = buildTradeTransferResourceMap();
            if (tradeConditionsAreNoGift() && tradeConditionsHaveOffer()) {
                CreateMoveDTO dto = new CreateMoveDTO(
                        ACTION_BUILD,
                        null,
                        tradeConditions,
                        null,
                        null,
                        null
                );
                subscriber.subscribe(pioneersApiService.createMove(inGameService.getGameID(), dto
                        ), moveResponseDTO -> tradeClicked.setValue(true),
                        throwable -> notificationHelper.showError(throwable.getMessage()));
            } else if (!tradeConditionsHaveOffer()) {
                notificationHelper.showError("You must offer at least one resource.");
            } else {
                notificationHelper.showError("You must demand at least one resource.");
            }
        }
    }

    private boolean tradeConditionsHaveOffer() {
        if (tradeConditions == null || tradeConditions.isEmpty()) {
            return false;
        }
        for (int num : tradeConditions.values()) {
            if (num < 0) return true;
        }
        return false;
    }

    private boolean tradeConditionsAreNoGift() {
        for (int num : tradeConditions.values()) {
            if (num > 0) return true;
        }
        return false;
    }

    private HashMap<String, Integer> buildTradeTransferResourceMap() {
        HashMap<String, Integer> transferResourceMap = new HashMap<>();
        for (String resource : RESOURCES_MAP.keySet()) {
            int numToOffer = selectedOfferResourceMap.getOrDefault(resource, 0);
            int numToDemand = selectedDemandResourceMap.getOrDefault(resource, 0);
            if (numToOffer > 0 && numToDemand > 0) {
                System.err.println("This should not happen. Please report this error to the developer.");
                System.err.println("Offer: " + resource + " " + numToOffer + " Demand: " + resource + " " + numToDemand);
            } else if (numToOffer > 0) {
                transferResourceMap.put(resource, -numToOffer);
            } else if (numToDemand > 0) {
                transferResourceMap.put(resource, numToDemand);
            }
        }
        return transferResourceMap;
    }

    public boolean addToOffer(String resource, IntegerProperty amount) {
        if (possibleOfferResourceMap.getOrDefault(resource, 0) > 0) {
            amount.set(amount.get() + 1);
            selectedOfferResourceMap.put(resource, amount.get());
            possibleOfferResourceMap.put(resource, possibleOfferResourceMap.getOrDefault(resource, 0) - 1);
            return true;
        } else {
            return false;
        }
    }

    public boolean removeFromOffer(String resource, IntegerProperty amount) {
        if (amount.get() > 0) {
            amount.set(amount.get() - 1);
            selectedOfferResourceMap.put(resource, amount.get());
            possibleOfferResourceMap.put(resource, possibleOfferResourceMap.getOrDefault(resource, 0) + 1);
            return true;
        } else {
            return false;
        }
    }

    public boolean addToDemand(String resource, IntegerProperty amount) {
        if (amount.get() < MAX_NUM_RESOURCE_TRADE) {
            amount.set(amount.get() + 1);
            selectedDemandResourceMap.put(resource, amount.get());
            return true;
        } else {
            return false;
        }
    }

    public boolean removeFromDemand(String resource, IntegerProperty amount) {
        if (amount.get() > 0) {
            amount.set(amount.get() - 1);
            selectedDemandResourceMap.put(resource, amount.get());
            return true;
        } else {
            return false;
        }
    }

    /**
     * Keep the internal datastructures up to date.
     */
    public void handleResourceMapChanged(MapChangeListener.Change<? extends String, ? extends Integer> change) {
        int newValue = resourceMap.getOrDefault(change.getKey(), 0);
        int oldValue = referenceResourceMap.getOrDefault(change.getKey(), 0);
        int diff = oldValue - newValue;
        if (diff > 0) { // resource was removed
            int possibleOfferResourcesLeft = possibleOfferResourceMap.getOrDefault(change.getKey(), 0) - diff;
            if (possibleOfferResourcesLeft >= 0) {
                possibleOfferResourceMap.put(change.getKey(), possibleOfferResourcesLeft);
            } else {
                possibleOfferResourceMap.remove(change.getKey());
            }
        } else if (diff < 0) {    // resource was added
            possibleOfferResourceMap.put(change.getKey(), possibleOfferResourceMap.getOrDefault(change.getKey(), 0) - diff); // means oldValue + diff
        }
        referenceResourceMap.put(change.getKey(), newValue); // keep the referenceResourceMap hold the last stand
    }

    public void resetService() {
        referenceResourceMap = new HashMap<>(resourceMap);
        possibleOfferResourceMap.clear();
        possibleOfferResourceMap.putAll(referenceResourceMap);
        selectedOfferResourceMap.clear();
        selectedDemandResourceMap.clear();
        tradeConditions = null;
    }
}
