package de.uniks.stp25.service;

import de.uniks.stp25.model.dto.rx.BuildingResponseDTO;
import de.uniks.stp25.model.dto.tx.CreateBuildingDTO;
import javafx.animation.PauseTransition;
import javafx.util.Duration;

import javax.inject.Inject;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Predicate;

public class BuildingsService {
    @Inject
    InGameService inGameService;

    private final Map<String, BuildingResponseDTO> buildingCache = new HashMap<>(); // ---> zu service
    private final Map<String, Consumer<BuildingResponseDTO>> buildingListeners = new HashMap<>();

    @Inject
    public BuildingsService() {
    }

    /* ------------------ Handler-Methods --------------------------------------------------------------------------- */


    public void whenBuildingAvailable(String id, Predicate<BuildingResponseDTO> condition, Consumer<BuildingResponseDTO> listener) {
        BuildingResponseDTO cached = buildingCache.get(id);
        if (cached != null && condition.test(cached)) {
            listener.accept(cached);
        } else {
            buildingListeners.put(id, building -> {
                if (condition.test(building)) {
                    listener.accept(building);
                } else {
                    // Retry, falls falsche Version ( noch "settlement")
                    PauseTransition pause = new PauseTransition(Duration.millis(100));
                    pause.setOnFinished(e -> whenBuildingAvailable(id, condition, listener));
                    pause.play();
                }
            });
        }
    }

    public void onBuildingReceived(BuildingResponseDTO building) {
        buildingCache.put(building._id(), building);

        // Notify waiting listeners
        Consumer<BuildingResponseDTO> listener = buildingListeners.remove(building._id());
        if (listener != null) {
            listener.accept(building);
        }
    }

    public void handleResponse(CreateBuildingDTO dto) {
        HashMap<String, Integer> buildings = inGameService.getPlayer().getRemainingBuildings();
        buildings.computeIfPresent(dto.type(), (k, v) -> v - 1);
        inGameService.getPlayer().setRemainingBuildings(buildings);
    }
    /* ------------------ Handler-Methods --------------------------------------------------------------------------- */
}
