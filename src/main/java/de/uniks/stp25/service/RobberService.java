package de.uniks.stp25.service;

import de.uniks.stp25.controller.InGameController;
import de.uniks.stp25.controller.sub.NoPlayerToRobDialogController;
import de.uniks.stp25.controller.sub.SelectPlayerToRobController;
import de.uniks.stp25.controller.sub.map.MapController;
import de.uniks.stp25.model.InGamePlayer;
import de.uniks.stp25.model.dto.rx.TileResponseDTO;
import de.uniks.stp25.util.NotificationHelper;
import org.fulib.fx.controller.Subscriber;

import javax.inject.Inject;
import javax.inject.Provider;
import javax.inject.Singleton;
import java.util.ArrayList;
import java.util.Map;

@Singleton
public class RobberService {

    private final InGameService inGameService;
    private final NotificationHelper notificationHelper;
    private final Provider<SelectPlayerToRobController> selectPlayerToRobProvider;
    private final Provider<NoPlayerToRobDialogController> noPlayerToRobDialogProvider;

    private InGameController inGameController;
    private MapController mapController;

    @Inject
    public RobberService(InGameService inGameService,
                         NotificationHelper notificationHelper,
                         Provider<SelectPlayerToRobController> selectPlayerToRobProvider,
                         Provider<NoPlayerToRobDialogController> noPlayerToRobDialogProvider) {
        this.inGameService = inGameService;
        this.notificationHelper = notificationHelper;
        this.selectPlayerToRobProvider = selectPlayerToRobProvider;
        this.noPlayerToRobDialogProvider = noPlayerToRobDialogProvider;
    }

    public void init(InGameController inGameController, MapController mapController) {
        this.inGameController = inGameController;
        this.mapController = mapController;
    }

    public void startRobberProcess() {
        if (inGameController == null || mapController == null) {
            System.err.println("RobberService not initialized! Call init() first.");
            return;
        }

        mapController.robberHighlight(selectedTile -> {
            ArrayList<InGamePlayer> robbablePlayers = inGameService.checkTouchingNodes(selectedTile, mapController.getGraphService());

            if (robbablePlayers.isEmpty()) {
                Subscriber robSubscriber = new Subscriber();
                robSubscriber.subscribe(
                        inGameService.rob(selectedTile, null),
                        response -> inGameController.showDialog(noPlayerToRobDialogProvider.get(), Map.of("inGameController", inGameController)),
                        error -> notificationHelper.showError("Robber move failed: " + error.getMessage())
                );
            } else {
                inGameController.showDialog(selectPlayerToRobProvider.get(), Map.of(
                        "players", robbablePlayers,
                        "tile", selectedTile,
                        "inGameController", inGameController
                ));
            }
        });
    }

    public void playerSelectedForRobbery(TileResponseDTO tile, String targetPlayerId) {
        if (inGameController == null) return;

        Subscriber robSubscriber = new Subscriber();
        robSubscriber.subscribe(
                inGameService.rob(tile, targetPlayerId),
                response -> inGameController.closeDialog(),
                error -> {
                    notificationHelper.showError("Robbing failed: " + error.getMessage());
                    inGameController.closeDialog();
                }
        );
    }
}