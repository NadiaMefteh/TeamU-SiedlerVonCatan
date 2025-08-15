package de.uniks.stp25.service;

import de.uniks.stp25.model.dto.tx.CreateMoveDTO;
import de.uniks.stp25.network.REST.PioneersApiService;
import de.uniks.stp25.util.NotificationHelper;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleBooleanProperty;
import org.fulib.fx.controller.Subscriber;

import javax.inject.Inject;
import java.util.HashMap;

import static de.uniks.stp25.util.Constants.ACTION_BUILD;
import static de.uniks.stp25.util.Constants.ACTION_YEAR_OF_PLENTY;

public class EWCardYearOfPlentyService {
    private final HashMap<String, Integer> selectedResourceMap = new HashMap<>();
    private int amount = 0;
    private final BooleanProperty resetSelection = new SimpleBooleanProperty(false);
    private final String ERROR_STRING = "The year of plenty operation could not happen due to the error: ";
    @Inject
    InGameService inGameService;
    @Inject
    PioneersApiService pioneersApiService;
    @Inject
    NotificationHelper notificationHelper;

    @Inject
    public EWCardYearOfPlentyService(InGameService inGameService) {
        this.inGameService = inGameService;
    }

    public void claimResources(BooleanProperty tradeClicked, Subscriber subscriber) {
        if (amount == 2) {
            CreateMoveDTO dto = new CreateMoveDTO(
                    ACTION_BUILD,
                    null,
                    null,
                    null,
                    ACTION_YEAR_OF_PLENTY,
                    null
            );
            BooleanProperty initialized_yop = new SimpleBooleanProperty(false);
            subscriber.subscribe(pioneersApiService.createMove(inGameService.getGameID(), dto
                    ), moveResponseDTO -> initialized_yop.setValue(true),
                    throwable -> {
                        notificationHelper.showError(ERROR_STRING + throwable.getMessage());
                        reset();
                    });
            initialized_yop.addListener((observable, oldValue, newValue) -> subscriber.subscribe(pioneersApiService.createMove(inGameService.getGameID(), new CreateMoveDTO(
                            ACTION_YEAR_OF_PLENTY,
                            null,
                            selectedResourceMap,
                            null,
                            null,
                            null
                    )), dto2 -> tradeClicked.setValue(true),
                    throwable -> {
                        notificationHelper.showError(ERROR_STRING + throwable.getMessage());
                        reset();
                    }));
        } else {
            notificationHelper.showError("You have to select exactly two resources to claim them.");
        }
    }

    private void reset() {
        selectedResourceMap.clear();
        amount = 0;
        resetSelection.setValue(!resetSelection.getValue());
    }

    public BooleanProperty getResetSelection() {
        return resetSelection;
    }

    public boolean addToSelected(String resource, IntegerProperty amount) {
        final int MAX_NUM_TO_CLAIM = 2;
        if (this.amount < MAX_NUM_TO_CLAIM) {
            amount.set(amount.get() + 1);
            selectedResourceMap.put(resource, amount.get());
            this.amount++;
            return true;
        } else {
            return false;
        }
    }

    public void removeFromSelected(String resource, IntegerProperty amount) {
        if (amount.get() > 0) {
            amount.set(amount.get() - 1);
            selectedResourceMap.put(resource, amount.get());
            this.amount--;
        }
    }

    public void resetService() {
        amount = 0;
        selectedResourceMap.clear();
    }
}
