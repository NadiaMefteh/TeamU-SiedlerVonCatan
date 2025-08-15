package de.uniks.stp25.service;

import de.uniks.stp25.App;
import de.uniks.stp25.controller.sub.*;
import de.uniks.stp25.controller.sub.map.MapController;
import de.uniks.stp25.model.InGamePlayer;
import de.uniks.stp25.model.User;
import de.uniks.stp25.model.dto.FieldSelectTargetDTO;
import de.uniks.stp25.model.dto.rx.MoveResponseDTO;
import de.uniks.stp25.model.dto.rx.PlayerResponseDTO;
import de.uniks.stp25.model.dto.rx.StateResponseDTO;
import de.uniks.stp25.network.ws.Event;
import de.uniks.stp25.network.ws.EventListener;
import de.uniks.stp25.util.NotificationHelper;
import jakarta.inject.Provider;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableMap;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;

import javax.inject.Inject;
import java.util.List;
import java.util.Map;

import static de.uniks.stp25.util.Constants.*;

public class GameEventService {

    @Inject
    NotificationHelper notificationHelper;
    @Inject
    InGameService inGameService;
    @Inject
    EventListener eventListener;
    @Inject
    BuildingsService buildingsService;
    @Inject
    User user;


    @Inject
    public GameEventService(EventListener eventListener, InGameService inGameService, BuildingsService buildingsService, User user, NotificationHelper notificationHelper) {
        this.eventListener = eventListener;
        this.inGameService = inGameService;
        this.buildingsService = buildingsService;
        this.user = user;
        this.notificationHelper = notificationHelper;

    }

    public void handleGameStateUpdated(Event<StateResponseDTO> event, boolean isSpectator, MapController mapController, BuildingsController buildingsController, DiscardCardSubComponent discardCardSubComponent, Map<String, Boolean> conditionMap, HBox victoryHBoxContainer, Provider<InGameVictoryController> inGameVictoryControllerProvider, App app, Label gameStatusText, ImageView diceButton1, ImageView diceButton2) {
        if (checkWinner(event, isSpectator, app, gameStatusText, victoryHBoxContainer, inGameVictoryControllerProvider))
            return;

        String currentAction = event.data().expectedMoves().getFirst().action();
        if (inGameService.getInGameController().isKnightCardActionInProgress() && !currentAction.equals("rob")) {
            Platform.runLater(() -> inGameService.getInGameController().closeDialog());
        }
        if (checkWinner(event, isSpectator, app, gameStatusText, victoryHBoxContainer, inGameVictoryControllerProvider)) {
            return;
        }
        if (event.data().robber() != null) {
            mapController.updateRobber(
                    new FieldSelectTargetDTO(
                            event.data().robber().x(),
                            event.data().robber().y(),
                            event.data().robber().z(),
                            null
                    )
            );
        }
        if (currentAction.equals("roll")) {
            inGameService.startNewTurn();
        }
        inGameService.currentActionProperty().set(currentAction);
        List<String> activePlayersIds = event.data().expectedMoves().getFirst().players();
        inGameService.setCurrentPlayers(FXCollections.observableArrayList(activePlayersIds));

        if ((currentAction.equals("roll") || currentAction.equals("founding-roll"))
                && activePlayersIds.contains(user.getUserID())) {
            diceButton1.setStyle("-fx-effect: dropshadow(gaussian, #f5f5dc, 8, 0.4, 0, 0);");
            diceButton2.setStyle("-fx-effect: dropshadow(gaussian, #f5f5dc, 8, 0.4, 0, 0);");
        } else {
            diceButton1.setStyle("");
            diceButton2.setStyle("");
        }
        inGameService.updatePlayerStatesAndSetCurrentPlayer(activePlayersIds, currentAction);

        if (activePlayersIds.contains(user.getUserID())) {
            conditionMap.put("isTurn", true);
            conditionMap.put("isRoll", currentAction.equals("roll") || currentAction.equals("founding-roll"));
            conditionMap.put("isFoundingRoad", currentAction.equals("founding-road-1") || currentAction.equals("founding-road-2"));
            conditionMap.put("isFoundingSettlement", currentAction.equals("founding-settlement-1") || currentAction.equals("founding-settlement-2"));

            if (currentAction.equals("rob")) {
                inGameService.getInGameController().startRobberProcess();
            } else {
                mapController.clearHighlights();
            }
            if (currentAction.equals("drop")) {
                discardCardSubComponent.update();
                discardCardSubComponent.getParent().setVisible(true);
            }
            if (currentAction.equals("build")) {
                mapController.activateHarborInteraction();
            } else {
                mapController.deactivateHarborInteraction();
            }
        } else {
            conditionMap.put("isTurn", false);
            mapController.deactivateHarborInteraction();
        }

        buildingsController.updateImages();

        if (currentAction.equals("roll") && isSpectator) {
            Platform.runLater(() -> gameStatusText.setText("The game begins!"));
        }
    }

    public boolean checkWinner(Event<StateResponseDTO> event, boolean isSpectator, App app, Label gameStatusText, HBox victoryHBoxContainer, Provider<InGameVictoryController> inGameVictoryControllerProvider) {
        String winnerID = event.data().winner();
        List<InGamePlayer> players = inGameService.getInGamePlayers();
        InGamePlayer winner = players.stream().filter(p -> p.getUserId().equals(winnerID)).findFirst().orElse(null);

        if (winnerID != null && winner != null) {
            notificationHelper.showInfo(winner.getUsername() + " has reached " + winner.getVictoryPoints() + " points and won the game!");


            if (isSpectator) {
                Platform.runLater(() -> gameStatusText.setText(winner.getUsername() + " has won the game!"));
            }

            victoryHBoxContainer.setMouseTransparent(false);

            InGameVictoryController victoryController = inGameVictoryControllerProvider.get();
            Node victoryView = app.initAndRender(victoryController, Map.of(
                    "winnerID", winnerID,
                    "players", players
            ));

            Platform.runLater(() -> victoryHBoxContainer.getChildren().add(victoryView));

            return true;
        }

        return false;
    }

    public void handleMoveCreated(Event<MoveResponseDTO> event, MapController mapController, BuildingsService buildingsService, Label gameStatusText, TradingSubComponent tradingSubComponent, TradeMenuPtPChooseOfferService tradeMenuPtPChooseOfferService, TradePtPAcceptOfferService tradePtPAcceptOfferService) {
        MoveResponseDTO move = event.data();
        String playerName = inGameService.getPlayerById(move.userId()).getUsername();

        String action = move.action();

        if (action.startsWith("founding-settlement")) {
            updateGameStatus(gameStatusText, playerName + " placed a settlement.");
        } else if (action.startsWith("founding-road")) {
            updateGameStatus(gameStatusText, playerName + " placed a road.");
        } else if (action.equals("founding-roll")) {
            updateGameStatus(gameStatusText, playerName + " rolled the dice.");
        }

        if (action.equals(ACTION_ROB)) {
            mapController.updateRobber(move.rob());
            updateGameStatus(gameStatusText, playerName + " moved the robber.");
        }

        if (move.userId().equals(user.getUserID())) return;

        switch (action) {
            case ACTION_BUILD -> {
                if (move.building() != null && !move.building().isBlank()) {
                    String raw = move.building().trim();

                    buildingsService.whenBuildingAvailable(raw, building -> !building.type().equals("settlement"),
                            building -> {
                                switch (building.type()) {
                                    case "road" -> updateGameStatus(gameStatusText, playerName + " built a road.");
                                    case "settlement" ->
                                            updateGameStatus(gameStatusText, playerName + " built a settlement.");
                                    case "city" -> updateGameStatus(gameStatusText, playerName + " built a city.");
                                    default -> updateGameStatus(gameStatusText, playerName + " built something.");
                                }
                            }
                    );
                }
                if (move.building() == null && move.resources() != null && !BANK_PLAYER_ID.equals(move.partner())) {
                    tradingSubComponent.handleOfferReceived(move);
                }
            }

            case ACTION_OFFER -> {
                tradeMenuPtPChooseOfferService.addTradeOption(move);
                updateGameStatus(gameStatusText, playerName + " has accepted a trade.");
            }
            //Würfelanimation läuft lokal beim Spieler daher hier weglassen
            case ACTION_ROLL -> updateGameStatus(gameStatusText, playerName + " rolled the dice.");


            case ACTION_ACCEPT -> {
                if (move.building() == null) {
                    if (move.partner() != null && move.partner().equals(user.getUserID())) {
                        return;
                    }
                    if (move.userId().equals(user.getUserID())) {
                        return;
                    }
                    tradePtPAcceptOfferService.cancelTrade();
                }
            }
        }
    }

    private void updateGameStatus(Label gameStatusText, String message) {
        Platform.runLater(() -> gameStatusText.setText(message));
    }

    public void handlePlayersUpdated(Event<PlayerResponseDTO> event, InGameService inGameService, User user,
                                     BuildingsController buildingsController, List<ResourceCardSubComponent> resourceCardSubComponents,
                                     Map<String, Integer> oldResourceMap, ObservableMap<String, Integer> resourceMap,
                                     List<PlayerCardController> playerCardControllers, MapController mapController, KnightCardService knightCardService) {

        PlayerResponseDTO updatedPlayerData = event.data();

        for (InGamePlayer player : inGameService.getInGamePlayers()) {
            if (player.getUserId().equals(updatedPlayerData.userId())) {

                player.setVictoryPoints(updatedPlayerData.victoryPoints());
                player.setRoadLength(updatedPlayerData.longestRoad());
                player.setResource(updatedPlayerData.resources());
                player.setDevCards(event.data().developmentCards());

                int playedKnights = 0;
                if (updatedPlayerData.developmentCards() != null) {
                    playedKnights = (int) updatedPlayerData.developmentCards().stream()
                            .filter(card -> "knight".equals(card.type()) && card.revealed())
                            .count();
                }

                if (knightCardService != null) {
                    knightCardService.checkLargestArmy(player, playedKnights);
                } else {
                    System.err.println("Error checking largest army for player: " + player.getUserId());
                }

                if (player.getUserId().equals(user.getUserID())) {
                    if (knightCardService != null) {
                        knightCardService.setPlayedKnightsCount(playedKnights);
                    }
                    player.setRemainingBuildings(event.data().remainingBuildings());
                    for (String resource : RESOURCES) {
                        int newCount = updatedPlayerData.resources().getOrDefault(resource, 0);
                        int oldCount = oldResourceMap.getOrDefault(resource, 0);

                        if (newCount != oldCount) {
                            boolean gained = newCount > oldCount;
                            for (ResourceCardSubComponent card : resourceCardSubComponents) {
                                if (card.getResourceName().equals(resource)) {
                                    card.shake(gained);
                                    break;
                                }
                            }
                        }

                        oldResourceMap.put(resource, newCount);
                        resourceMap.put(resource, newCount);
                    }

                    for (ResourceCardSubComponent card : resourceCardSubComponents) {
                        card.updateCardCount();
                    }

                    buildingsController.updateImages();
                }

                break;
            }
        }

        for (PlayerCardController playerCardController : playerCardControllers) {
            Platform.runLater(() -> {
                playerCardController.updateCardCount();
                playerCardController.setLongestRoadIcon();
            });
        }

        if (updatedPlayerData.userId().equals(user.getUserID())) {
            Platform.runLater(() -> {
                String currentAction = inGameService.currentActionProperty().get();
                if (inGameService.getCurrentPlayerIds().contains(user.getUserID()) && currentAction.equals(ACTION_BUILD)) {
                    mapController.activateHarborInteraction();
                }
            });
        }
    }


}