package de.uniks.stp25.service;

import de.uniks.stp25.controller.InGameController;
import de.uniks.stp25.model.InGamePlayer;
import de.uniks.stp25.model.User;
import de.uniks.stp25.model.dto.FieldSelectTargetDTO;
import de.uniks.stp25.model.dto.rx.*;
import de.uniks.stp25.model.dto.tx.CreateMoveDTO;
import de.uniks.stp25.model.map.GraphNode;
import de.uniks.stp25.network.REST.GameApiService;
import de.uniks.stp25.network.REST.PioneersApiService;
import de.uniks.stp25.util.NotificationHelper;
import io.reactivex.rxjava3.core.Observable;
import javafx.application.Platform;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Point2D;
import org.fulib.fx.controller.Subscriber;
import org.jetbrains.annotations.NotNull;

import javax.inject.Inject;
import javax.inject.Provider;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static de.uniks.stp25.util.Constants.*;

public class InGameService {
    @Inject
    User user;

    @Inject
    UserService userService;
    @Inject
    PioneersApiService pioneersApiService;
    @Inject
    GameApiService gameApiService;
    private final Provider<KnightCardService> knightCardServiceProvider;
    GraphService graphService;
    NotificationHelper notificationHelper;

    protected GameResponseDTO gameResponseDTO;
    private final Map<String, List<HarborResponseDTO>> playerHarbors = new HashMap<>();
    private final List<HarborResponseDTO> newlyBuiltHarbors = new ArrayList<>();
    private InGamePlayer player;
    private final InGamePlayer ownPlayer = new InGamePlayer();
    ObservableList<String> currentPlayerIds = FXCollections.observableArrayList();
    StringProperty currentAction = new SimpleStringProperty("");
    protected final ObservableList<InGamePlayer> inGamePlayers = FXCollections.observableArrayList();
    private InGamePlayer currentPlayer;
    private InGameController inGameController;
    private final ObjectProperty<InGamePlayer> largestArmyHolder = new SimpleObjectProperty<>(null);
    private int armySizeToBeat = 2;
    private boolean developmentCardPlayedThisTurn = false;


    @Inject
    public InGameService(User user, UserService userService, PioneersApiService pioneersApiService, GameApiService gameApiService, GraphService graphService, NotificationHelper notificationHelper, Provider<KnightCardService> knightCardServiceProvider) {
        this.user = user;
        this.userService = userService;
        this.pioneersApiService = pioneersApiService;
        this.gameApiService = gameApiService;
        this.graphService = graphService;
        this.notificationHelper = notificationHelper;
        this.knightCardServiceProvider = knightCardServiceProvider; // NEUE ZUWEISUNG
    }

    public void setController(InGameController inGameController) {
        this.inGameController = inGameController;
    }

    public void setGame(GameResponseDTO gameResponseDTO) {
        this.gameResponseDTO = gameResponseDTO;
    }

    public String getGameID() {
        return gameResponseDTO._id();
    }

    public InGamePlayer getPlayerById(String userId) {
        return inGamePlayers.stream().filter(p -> p.getUserId().equals(userId)).findFirst().orElse(null);
    }

    public boolean isNotCurrentPlayer() {
        if ((getCurrentPlayerIds().contains(user.getUserID().trim()))) return false;
        System.out.println("You are not the current player.");
        return true;
    }

    public boolean isInvalidAction(String action, @NotNull List<String> validActions) {
        if (validActions.contains(action)) return false;
        System.out.println("Not a legal move!");
        return true;
    }

    public ObservableList<InGamePlayer> getInGamePlayers() {
        return inGamePlayers;
    }

    public Map<String, List<HarborResponseDTO>> getPlayerHarbors() {
        return playerHarbors;
    }

    public void updatePlayerStatesAndSetCurrentPlayer(List<String> activePlayerIds, String currentAction) {
        // Diese Methode wird bei setCurrentUsersAndAction und subscribeToGameStatus aufgerufen.

        Platform.runLater(() -> {
            // ermitteln und setzen des neuen currentPlayer.
            InGamePlayer nextCurrentPlayer = null; // Standardmäßig null

            if (activePlayerIds.size() == 1) {
                // Wenn es nur einen currentPlayer gibt dann wird der gesetzt
                String activeId = activePlayerIds.getFirst();
                for (InGamePlayer player : inGamePlayers) {
                    if (player.getUserId().equals(activeId)) {
                        nextCurrentPlayer = player;
                        break;
                    }
                }
            }
            this.currentPlayer = nextCurrentPlayer;

            // Wenn der setIsCurrentPlayer.() geändert wird automatisch der listener in PlayerCards aufgerufen
            for (InGamePlayer player : inGamePlayers) {
                boolean isPlayerActive = activePlayerIds.contains(player.getUserId());
                player.setIsCurrentPlayer(isPlayerActive);
                if (!currentAction.isEmpty()) {
                    switch (currentAction) {
                        case "build" -> {
                            player.setHasRolled(true);
                            player.setFounding(10);
                        }
                        case "roll" -> player.setHasRolled(false);
                        case ACTION_FOUNDING_SETTLEMENT_1 -> player.setFounding(1);
                        case ACTION_FOUNDING_SETTLEMENT_2 -> player.setFounding(2);
                        case ACTION_FOUNDING_ROAD_1 -> player.setFounding(3);
                        case ACTION_FOUNDING_ROAD_2 -> player.setFounding(4);
                    }
                }
            }

            if (this.currentPlayer != null) {
                System.out.println("The current player is now: " + this.currentPlayer.getUsername());
            } else {
                System.out.println("Several or no players are active.");
            }
        });
    }

    public void setCurrentUsersAndAction(Subscriber subscriber) {
        subscriber.subscribe(
                pioneersApiService.getState(gameResponseDTO._id()),
                state -> {
                    currentAction.set(state.expectedMoves().getFirst().action());
                    List<String> activePlayerIds = state.expectedMoves().getFirst().players();
                    currentPlayerIds = FXCollections.observableArrayList(activePlayerIds);
                    updatePlayerStatesAndSetCurrentPlayer(activePlayerIds, "");
                    if (activePlayerIds.contains(user.getUserID()) && (currentAction.get().equals(ACTION_ROLL)
                            || currentAction.get().equals(ACTION_FOUNDING_ROLL))) {
                        inGameController.setDiceHighlight();
                    }
                },
                throwable -> System.err.println("API Error: " + throwable.getMessage()
                )
        );
    }

    public void setCurrentPlayers(List<String> activePlayerIds) {
        Platform.runLater(() -> {
            currentPlayerIds.clear();
            currentPlayerIds.addAll(activePlayerIds);
        });
    }

    public ObservableList<String> getCurrentPlayerIds() {
        return currentPlayerIds;
    }

    public StringProperty currentActionProperty() {
        return currentAction;
    }

    public InGamePlayer getPlayer() {
        return this.currentPlayer;
    }

    public InGamePlayer getOwnPlayer() {
        return ownPlayer;
    }

    public void loadPlayers(Subscriber subscriber) {
        inGamePlayers.clear();
        subscriber.subscribe(pioneersApiService.getPlayers(gameResponseDTO._id()),
                playerResponseDTOs -> {
                    for (PlayerResponseDTO player : playerResponseDTOs) {
                        System.out.println(player.userId());
                        subscriber.subscribe(userService.getUserByID(player.userId()),
                                user -> {
                                    InGamePlayer inGamePlayer;
                                    if (user._id().equals(this.user.getUserID())) {
                                        inGamePlayer = ownPlayer.lateInitPlayer(player, user);  // late init because we
                                        // need his resourceMap earlier
                                    } else {
                                        inGamePlayer = new InGamePlayer(player, user);
                                    }
                                    inGamePlayers.add(inGamePlayer);
                                },
                                error -> System.err.println("Error while loading a user: " + error.getMessage()));
                    }
                },
                error -> System.err.println("Error while loading members: " + error.getMessage()));
    }

    public void next(Subscriber subscriber) {
        CreateMoveDTO move = new CreateMoveDTO(ACTION_BUILD, null, null, null, null, null);
        subscriber.subscribe(
                pioneersApiService.createMove(getGameID(), move),
                m -> System.out.println("Next players turn"),
                error -> System.err.println("Error: " + error.getMessage())
        );
    }

    public Boolean checkEnoughBuildings(String type, NotificationHelper notificationHelper) {
        if (player == null) {
            List<InGamePlayer> players = getInGamePlayers();
            for (InGamePlayer p : players) {
                if (p.getUserId().equals(user.getUserID())) {
                    player = p;
                }
            }
        }
        if (player.getRemainingBuildings().get(type) <= 0) {
            notificationHelper.showInfo("no " + type + "s left");
            return false;
        }
        System.out.println("Amount of " + type + ": " + player.getRemainingBuildings().get(type));
        return true;
    }

    public Observable<MoveResponseDTO> discardCards(HashMap<String, Integer> discardCards) {
        CreateMoveDTO move = new CreateMoveDTO(ACTION_DROP, null, discardCards, null, null, null);
        return pioneersApiService.createMove(getGameID(), move);
    }

    public Observable<MoveResponseDTO> rob(TileResponseDTO tile, String targetUserId) {
        FieldSelectTargetDTO rob = new FieldSelectTargetDTO(tile.x(), tile.y(), tile.z(), targetUserId);
        CreateMoveDTO move = new CreateMoveDTO(ACTION_ROB, rob, null, null, null, null);
        return pioneersApiService.createMove(getGameID(), move);
    }

    public ArrayList<InGamePlayer> checkTouchingNodes(TileResponseDTO tile, GraphService graphService) {
        ArrayList<InGamePlayer> touchingPlayers = new ArrayList<>();
        for (GraphNode graphNode : graphService.getNodes()) {
            if (graphNode.getTouchingTiles().contains(tile)) {
                for (InGamePlayer player : inGamePlayers) {
                    if (player.getUserId().equals(graphService.getNodeUserId(graphNode)) && player.resourceProperty().getOrDefault(UNKNOWN, 0) > 0 && !touchingPlayers.contains(player)) {
                        touchingPlayers.add(player);
                    }
                }
            }
        }
        return touchingPlayers;
    }

    public Observable<GameResponseDTO> deleteGame() {
        return gameApiService.deleteGame(gameResponseDTO._id());
    }

    public void resetLists() {
        ownPlayer.reset();
        inGamePlayers.clear();
        playerHarbors.clear();
        newlyBuiltHarbors.clear();
        currentPlayer = null;
        if (currentPlayerIds != null) {
            currentPlayerIds.clear();
        }
        largestArmyHolder.set(null);
        armySizeToBeat = 2;
        graphService.resetLists();
        knightCardServiceProvider.get().reset();

    }


    public InGamePlayer getUserWithLongestRoad() {
        int maxLength = 0;
        for (InGamePlayer player : inGamePlayers) {
            if (player.getRoadLength() > maxLength) {
                maxLength = player.getRoadLength();
            }
        }
        if (maxLength < 5) {
            return null;
        }

        List<InGamePlayer> candidates = new ArrayList<>();
        for (InGamePlayer player : inGamePlayers) {
            if (player.getRoadLength() == maxLength) {
                candidates.add(player);
            }
        }
        if (candidates.size() == 1) {
            return candidates.getFirst();
        } else {
            return null;
        }
    }


    public void checkForHarborUnlock(BuildingResponseDTO building) {

        //only notification on settlement or city, not road
        if (!building.type().equals(SETTLEMENT) && !building.type().equals(CITY)) {
            return;
        }

        // Get the exact position of the node
        Point2D buildingPosition = graphService.getCornerPosition(building.x(), building.z(), building.side())
                .add(graphService.getMapController().getTileContainerWidth() / 2.0,
                        graphService.getMapController().getTileContainerHeight() / 2.0);

        // search for this node's position
        GraphNode builtOnNode = graphService.getNodes().stream().filter(node -> node.getPosition().distance(buildingPosition) < 1.0).findFirst().orElse(null);

        if (builtOnNode != null && builtOnNode.getHarborInfo() != null) {
            String ownerId = building.owner();
            List<HarborResponseDTO> harbors = playerHarbors.computeIfAbsent(ownerId, k -> new ArrayList<>());

            if (harbors.stream().noneMatch(h -> h.equals(builtOnNode.getHarborInfo()))) {
                harbors.add(builtOnNode.getHarborInfo());

                newlyBuiltHarbors.add(builtOnNode.getHarborInfo());

                if (ownerId.equals(user.getUserID())) {
                    String harborTypeMessage;
                    String serverResourceName = builtOnNode.getHarborInfo().type();

                    if (serverResourceName == null) {
                        harborTypeMessage = "3:1 general";
                    } else {
                        String frontendResourceName = RESOURCES_MAP.getOrDefault(serverResourceName, serverResourceName);
                        harborTypeMessage = "2:1 " + frontendResourceName;
                    }
                    notificationHelper.showInfo("You unlocked the " + harborTypeMessage + " harbor!");
                }
            }
        }
    }

    public void executeTrade(Subscriber subscriber, String resourceToGive, int amountToGive, String resourceToReceive) {
        // Map for resource changes
        // negative for what the player loses
        // positive for what the player gets
        HashMap<String, Integer> resourceChange = new HashMap<>();
        resourceChange.put(resourceToGive, -amountToGive);
        resourceChange.put(resourceToReceive, 1);

        // new MoveDTO
        // resource is build, and we give it the bank
        // building field stays null because of trade
        CreateMoveDTO tradeMove = new CreateMoveDTO(ACTION_BUILD, null, resourceChange, BANK_PLAYER_ID, null, null);

        // send request to API
        subscriber.subscribe(
                pioneersApiService.createMove(getGameID(), tradeMove),
                response -> notificationHelper.showInfo("Trade successful!"),
                error -> notificationHelper.showError("Trade failed: " + error.getMessage())
        );
    }

    public void startNewTurn() {
        developmentCardPlayedThisTurn = false;
        newlyBuiltHarbors.clear();
    }

    public boolean isHarborNewlyBuilt(HarborResponseDTO harbor) {
        return newlyBuiltHarbors.contains(harbor);
    }

    public Observable<MoveResponseDTO> tradeWithBank(HashMap<String, Integer> tradingCards) {
        CreateMoveDTO move = new CreateMoveDTO("build", null, tradingCards, "684072366f72202b72406465", null, null);
        return pioneersApiService.createMove(getGameID(), move);
    }

    public void setFoundingRollFinished() {
    }

    public Observable<MoveResponseDTO> playDevCard(String developmentCardType) {
        CreateMoveDTO move = new CreateMoveDTO(ACTION_BUILD, null, null, null, developmentCardType, null);

        return pioneersApiService.createMove(getGameID(), move)
                .doOnNext(response -> setDevelopmentCardPlayedThisTurn(true));

    }

    public Observable<MoveResponseDTO> buyDevelopmentCard(String gameId) {
        CreateMoveDTO move = new CreateMoveDTO(
                "build",
                null,
                null,
                null,
                "new",
                null
        );
        return pioneersApiService.createMove(gameId, move);
    }

    public Observable<PlayerResponseDTO> fetchOwnPlayer() {
        return pioneersApiService.getPlayerById(getGameID(), getOwnPlayer().getUserId());
    }

    public Observable<MoveResponseDTO> playKnightCard() {
        CreateMoveDTO move = new CreateMoveDTO("build", null, null, null, "knight", null);
        return pioneersApiService.createMove(getGameID(), move)
                .doOnNext(response -> setDevelopmentCardPlayedThisTurn(true));
    }

    public InGameController getInGameController() {
        return this.inGameController;
    }

    public ObjectProperty<InGamePlayer> largestArmyHolderProperty() {
        return largestArmyHolder;
    }

    public InGamePlayer getLargestArmyHolder() {
        return largestArmyHolder.get();
    }

    public void setLargestArmyHolder(InGamePlayer player) {
        this.largestArmyHolder.set(player);
    }

    public int getArmySizeToBeat() {
        return armySizeToBeat;
    }

    public void setArmySizeToBeat(int size) {
        this.armySizeToBeat = size;
    }

    public boolean hasPlayedDevelopmentCardThisTurn() {
        return developmentCardPlayedThisTurn;
    }

    public void setDevelopmentCardPlayedThisTurn(boolean played) {
        this.developmentCardPlayedThisTurn = played;
    }
}

