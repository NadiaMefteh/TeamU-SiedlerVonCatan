package de.uniks.stp25.controller;

import de.uniks.stp25.App;
import de.uniks.stp25.Main;
import de.uniks.stp25.controller.sub.*;
import de.uniks.stp25.controller.sub.map.MapController;
import de.uniks.stp25.model.GameSettings;
import de.uniks.stp25.model.InGamePlayer;
import de.uniks.stp25.model.Sprite;
import de.uniks.stp25.model.User;
import de.uniks.stp25.model.dto.rx.*;
import de.uniks.stp25.network.REST.PioneersApiService;
import de.uniks.stp25.network.ws.EventListener;
import de.uniks.stp25.service.*;
import de.uniks.stp25.util.ImageCache;
import de.uniks.stp25.util.NotificationHelper;
import jakarta.inject.Inject;
import jakarta.inject.Provider;
import javafx.application.Platform;
import javafx.beans.value.ChangeListener;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableMap;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.*;
import org.fulib.fx.annotation.controller.Controller;
import org.fulib.fx.annotation.controller.Title;
import org.fulib.fx.annotation.event.OnDestroy;
import org.fulib.fx.annotation.event.OnRender;
import org.fulib.fx.annotation.param.Param;
import org.fulib.fx.controller.Subscriber;

import java.util.*;

import static de.uniks.stp25.util.Constants.*;
import static de.uniks.stp25.util.UtilMethods.scale;

@Title("InGame")
@Controller
public class InGameController extends BaseController {

    @FXML
    public StackPane rootStackPane;
    @FXML
    public ImageView optionsView;
    @FXML
    public HBox gameBoardContainer;
    @FXML
    public HBox musicControllerBox;
    @FXML
    public Button nextButton;
    @FXML
    public ImageView diceButton1;
    @FXML
    public ImageView diceButton2;
    @FXML
    public VBox diceVBox;
    @FXML
    public HBox bottomBarBuildings;
    @FXML
    public HBox playerCardContainer;
    @FXML
    public VBox tradeDialogVBox;
    @FXML
    public HBox VictoryHBoxContainer;
    @FXML
    public HBox hoverFieldContainer;
    @FXML
    public HBox hoverFieldContainerRoad;
    public VBox gameVBox;
    @FXML
    HBox resourceCardHBox;
    @FXML
    VBox optionsVBox;
    @FXML
    HBox leaveGameDialogHBox;
    @FXML
    HBox tradeSelectHbox;
    @FXML
    HBox tradeWithBankHBox;
    @FXML
    public VBox playerCardContainerVBox;
    @FXML
    HBox discardCardsBox;
    @FXML
    HBox robDialogBox;
    @FXML
    public HBox harborTradeBox;
    @FXML
    HBox topRightHBox;
    @FXML
    HBox bottomRightHBox;
    @FXML
    HBox resourceCardContainer;
    @FXML
    VBox gameStatusVbox;
    @FXML
    Label gameStatusText;
    @FXML
    private Label spectatorLabel;
    @FXML
    public HBox devCardBox;
    @FXML
    StackPane dialogContainer;

    @Inject
    TradingWithBankSubComponent tradingWithBankSubComponent;
    @Inject
    TradingSubComponent tradingSubComponent;
    @Inject
    MapController mapController;
    @Inject
    BuildingsController buildingsController;
    @Inject
    MusicController musicController;
    @Inject
    Provider<PlayerCardController> playerCardControllerProvider;
    @Inject
    HostGameLobbyService hostGameLobbyService;
    @Inject
    MemberGameLobbyService memberGameLobbyService;
    @Inject
    InGameService inGameService;
    @Inject
    BuildingsService buildingsService;
    @Inject
    PioneersApiService pioneersApiService;
    @Inject
    NotificationHelper notificationHelper;
    @Inject
    User user;
    @Inject
    Provider<ResourceCardSubComponent> resourceCardSubComponentProvider;
    @Inject
    Provider<DevelopmentCardSubComponent> developmentCardSubComponentProvider;
    @Inject
    EventListener eventListener;
    @Inject
    LeaveGameDialogSubComponent leaveGameDialogSubComponent;
    @Inject
    DiscardCardSubComponent discardCardSubComponent;
    @Inject
    RobDialogSubComponent robDialogSubComponent;
    @Inject
    Provider<InGameVictoryController> inGameVictoryControllerProvider;
    @Inject
    TradeMenuPtPChooseOfferService tradeMenuPtPChooseOfferService;
    @Inject
    TradePtPAcceptOfferService tradePtPAcceptOfferService;
    @Inject
    GameEventService gameEventService;
    @Inject
    DiceService diceService;
    @Inject
    RobberService robberService;
    @Inject
    KnightCardService knightCardService;
    @Inject
    Provider<BuyDevelopmentCardSubComponent> buyDevelopmentCardSubComponentProvider;
    @Inject
    GameSettings gameSettings;
    @Inject
    public Provider<InfoDialogController> infoDialogProvider;

    @Inject
    Provider<SelectPlayerToRobController> selectPlayerToRobProvider;
    @Inject
    Provider<NoPlayerToRobDialogController> noPlayerToRobDialogProvider;

    @Param("isSpectator")
    public boolean isSpectator;
    @Param("gameResponseDTO")
    GameResponseDTO game;
    @Param("colorMap")
    HashMap<String, String> colorMap;

    private boolean isKnightCardActionActive = false;
    private final HashMap<String, Integer> oldResourceMap = new HashMap<>();
    private final ArrayList<ResourceCardSubComponent> resourceCardSubComponents = new ArrayList<>();
    private final ArrayList<PlayerCardController> playerCardControllers = new ArrayList<>();
    private final ObservableMap<String, Integer> resourceMap;
    private ImageView leaveGameImg;
    private ImageView musicImg;
    private final HashMap<String, Boolean> conditionMap = new HashMap<>();
    private final ArrayList<Node> scaleList = new ArrayList<>();
    private final ListChangeListener<InGamePlayer> playersChangeListener = change -> Platform.runLater(() -> {
        spectatorLabel.setVisible(isSpectator);
        gameStatusVbox.setVisible(isSpectator);
        if (isSpectator) {
            updateVisibilityForSpectator();
        }
        listPlayerCards();
    });

    @Inject
    public InGameController(App app, Subscriber subscriber, InGameService inGameService, MapController mapController) {
        super(app, subscriber);
        this.inGameService = inGameService;
        resourceMap = inGameService.getOwnPlayer().resourceProperty();
        this.mapController = mapController;

    }

    @OnRender
    public void render() {
        inGameService.setController(this);
        inGameService.setCurrentUsersAndAction(subscriber);
        inGameService.setGame(game);
        robberService.init(this, mapController);
        knightCardService.init(this);
        rootStackPane.setBackground(new Background(new BackgroundImage(
                new Image(Objects.requireNonNull(Main.class.getResource("images/InGame/Hintergruende/Hintergrund.jpeg")).toExternalForm()),
                BackgroundRepeat.NO_REPEAT, BackgroundRepeat.NO_REPEAT, BackgroundPosition.CENTER,
                new BackgroundSize(BackgroundSize.AUTO, BackgroundSize.AUTO, false, false, false, true))));

        inGameService.loadPlayers(subscriber);
        createWS();

        gameBoardContainer.getChildren().add(app.initAndRender(mapController, Map.of("gameResponseDTO", game, "buildingsController", buildingsController, "colorMap", colorMap, "inGameController", this)));
        bottomBarBuildings.getChildren().add(app.initAndRender(buildingsController, Map.of("gameResponseDTO", game, "mapController", mapController, "resourceMap", resourceMap, "colorMap", colorMap, "conditionMap", conditionMap, "hoverFieldContainer", hoverFieldContainer)));
        inGameService.getInGamePlayers().addListener(playersChangeListener);
        inGameService.currentActionProperty().addListener((obs, oldVal, newVal) -> updateNextButtonState());
        inGameService.getCurrentPlayerIds().addListener((ListChangeListener<String>) c -> updateNextButtonState());

        if (!isSpectator) {
            tradeSelectHbox.getChildren().add(app.initAndRender(tradingSubComponent, Map.of("tradeDialogVBox", tradeDialogVBox)));
        }

        diceVBox.setOnMouseClicked(event -> diceService.handleDiceClick(diceButton1, diceButton2, subscriber));
        diceButton1.setImage(new Image(Objects.requireNonNull(Main.class.getResource("images/InGame/Wuerfel/1.png")).toExternalForm()));
        optionsView.setOnMouseClicked(this::handleOptionsClick);
        nextButton.setOnMouseClicked(this::handleNextClick);

        renderResourceCards();
        renderDevelopmentCards();
        createMusicImg();
        createLeaveImg();
        boolean isHost = game.owner().equals(user.getUserID());
        leaveGameDialogHBox.getChildren().add(app.initAndRender(leaveGameDialogSubComponent, Map.of("isHost", isHost, "parent", leaveGameDialogHBox)));
        musicControllerBox.getChildren().add(app.initAndRender(musicController));
        discardCardsBox.getChildren().add(app.initAndRender(discardCardSubComponent, Map.of("resourceMap", resourceMap, "parent", discardCardsBox)));
        VictoryHBoxContainer.setMouseTransparent(true);

        createScaling();
        updateNextButtonState();
    }

    public void updateVisibilityForSpectator() {

        bottomBarBuildings.setVisible(!isSpectator);
        bottomBarBuildings.setManaged(!isSpectator);

        tradeDialogVBox.setVisible(!isSpectator);
        tradeDialogVBox.setManaged(!isSpectator);

        tradeSelectHbox.setVisible(!isSpectator);
        tradeSelectHbox.setManaged(!isSpectator);

        leaveGameDialogHBox.setVisible(!isSpectator);
        leaveGameDialogHBox.setManaged(!isSpectator);

        discardCardsBox.setVisible(!isSpectator);
        discardCardsBox.setManaged(!isSpectator);

        VictoryHBoxContainer.setVisible(!isSpectator);
        VictoryHBoxContainer.setManaged(!isSpectator);

        resourceCardContainer.setVisible(!isSpectator);
        resourceCardContainer.setManaged(!isSpectator);

        harborTradeBox.setVisible(!isSpectator);
        harborTradeBox.setManaged(!isSpectator);
    }

    public void setDiceHighlight() {
        diceButton1.setStyle("-fx-effect: dropshadow(gaussian, #f5f5dc, 8, 0.4, 0, 0);");
        diceButton2.setStyle("-fx-effect: dropshadow(gaussian, #f5f5dc, 8, 0.4, 0, 0);");
    }

    @OnDestroy
    public void onDestroy() {
        subscriber.dispose();
        for (PlayerCardController playerCardController : playerCardControllers) {
            app.destroy(playerCardController);
        }
        for (ResourceCardSubComponent resourceCardSubComponent : resourceCardSubComponents) {
            app.destroy(resourceCardSubComponent);
        }
        app.destroy(leaveGameDialogSubComponent);
        app.destroy(musicController);
        app.destroy(buildingsController);
        app.destroy(mapController);
        app.destroy(discardCardSubComponent);
        app.destroy(robDialogSubComponent);
        inGameService.getInGamePlayers().removeListener(playersChangeListener);
        app.stage().heightProperty().removeListener(heightChangeListener);
        app.stage().maximizedProperty().removeListener(maximizedChangeListener);
    }

    private void handleNextClick(MouseEvent mouseEvent) {
        if (inGameService.currentActionProperty().get().equals(ACTION_ROB)) {
            notificationHelper.showInfo("You have to move the robber!");
        } else {
            inGameService.next(subscriber);
        }
    }

    private void listPlayerCards() {
        playerCardContainer.getChildren().clear();
        for (InGamePlayer player : inGameService.getInGamePlayers()) {
            PlayerCardController playerCardController = playerCardControllerProvider.get();
            Node card = app.initAndRender(playerCardController, Map.of("player", player, "colorMap", colorMap, "hoverFieldContainerRoad", hoverFieldContainerRoad));
            playerCardContainer.getChildren().add(card);
            playerCardControllers.add(playerCardController);
        }
    }

    private void handleOptionsClick(MouseEvent mouseEvent) {
        if (optionsVBox.getChildren().size() == 1) {
            optionsVBox.getChildren().add(musicImg);
            optionsVBox.getChildren().add(leaveGameImg);
        } else {
            optionsVBox.getChildren().remove(musicImg);
            optionsVBox.getChildren().remove(leaveGameImg);
            musicControllerBox.setVisible(false);
            leaveGameDialogHBox.setVisible(false);
        }
    }

    private void createMusicImg() {
        musicImg = new ImageView(ImageCache.get(Sprite.music_options));
        musicImg.setFitHeight(88);
        musicImg.setFitWidth(88);
        musicImg.setOnMouseClicked(event -> {
            musicControllerBox.setVisible(!musicControllerBox.isVisible());
            if (leaveGameDialogHBox.isVisible()) {
                leaveGameDialogHBox.setVisible(false);
            }
        });
    }

    private void createLeaveImg() {
        leaveGameImg = new ImageView(ImageCache.get(Sprite.leave_game));
        leaveGameImg.setFitHeight(88);
        leaveGameImg.setFitWidth(88);
        leaveGameImg.setOnMouseClicked(event -> {
            leaveGameDialogHBox.setVisible(!leaveGameDialogHBox.isVisible());
            if (musicControllerBox.isVisible()) {
                musicControllerBox.setVisible(false);
            }
        });
    }

    private void createWS() {
        subscriber.subscribe(
                eventListener.listen(GAMES + "." + game._id() + "." + PLAYERS + ".*." + UPDATED, PlayerResponseDTO.class),
                event -> gameEventService.handlePlayersUpdated(event, inGameService, user, buildingsController, resourceCardSubComponents, oldResourceMap, resourceMap, playerCardControllers, mapController,
                        this.knightCardService));

        subscriber.subscribe(eventListener.listen(GAMES + "." + game._id() + "." + DELETED, GameResponseDTO.class),
                event -> {
                    gameSettings.reset();
                    inGameService.resetLists();
                    app.show("/lobby");
                }
        );
        subscriber.subscribe(eventListener.listen(GAMES + "." + game._id() + "." + STATE + "." + UPDATED, StateResponseDTO.class),
                event -> gameEventService.handleGameStateUpdated(event, isSpectator, mapController, buildingsController, discardCardSubComponent, conditionMap, VictoryHBoxContainer, inGameVictoryControllerProvider, app, gameStatusText, diceButton1, diceButton2),
                throwable -> System.err.println("WebSocket Error: " + throwable.getMessage())
        );
        subscriber.subscribe(
                eventListener.listen(GAMES + "." + game._id() + "." + MOVES + ".*." + CREATED, MoveResponseDTO.class),
                event -> gameEventService.handleMoveCreated(event, mapController, buildingsService, gameStatusText, tradingSubComponent, tradeMenuPtPChooseOfferService, tradePtPAcceptOfferService
                )
        );
    }

    private void renderResourceCards() {
        for (String resource : RESOURCES) {
            ResourceCardSubComponent resourceCardSubComponent = resourceCardSubComponentProvider.get();
            resourceCardHBox.getChildren().add(app.initAndRender(resourceCardSubComponent, Map.of("resource", resource, "resourceMap", resourceMap, "showSelector", false)));
            resourceCardSubComponents.add(resourceCardSubComponent);
        }
    }

    public void renderDevelopmentCards() {
        List<Sprite> cards = List.of(Sprite.devCard, Sprite.hiddenHandCard, Sprite.knightCounterIcon);

        for (Sprite sprite : cards) {
            DevelopmentCardSubComponent card = developmentCardSubComponentProvider.get();
            Node node = app.initAndRender(card, Map.of(
                    "dialogContainer", dialogContainer,
                    "sprite", sprite,
                    "gameResponseDto", game,
                    "inGameService", inGameService,
                    "buyDevCardProvider", buyDevelopmentCardSubComponentProvider,
                    "user", user,
                    "mapController", mapController,
                    "devCardBox", devCardBox,
                    "inGameController", this
            ));

            devCardBox.getChildren().add(node);
        }
    }


    private ChangeListener<Number> heightChangeListener;
    private ChangeListener<Boolean> maximizedChangeListener;

    private void createScaling() {
        double startSize = app.stage().getHeight();
        scaleList.addAll(
                List.of(resourceCardContainer, topRightHBox, bottomRightHBox, playerCardContainerVBox,
                        leaveGameDialogHBox, robDialogBox, discardCardsBox, harborTradeBox, VictoryHBoxContainer, tradeSelectHbox));

        heightChangeListener = (observable, oldValue, newValue) -> {
            if (newValue.doubleValue() <= startSize) {
                double scale = newValue.doubleValue() / oldValue.doubleValue();
                for (Node node : scaleList) {
                    scale(node, scale);
                }
            }
        };
        maximizedChangeListener = (observable, oldValue, newValue) -> {
            double scale = 1.0;
            if (newValue) {
                for (Node node : scaleList) {
                    scale(node, 1.0);
                }
            } else {
                if (app.stage().getHeight() < startSize) {
                    scale = app.stage().getHeight() / startSize;
                }
                for (Node node : scaleList) {
                    scale(node, scale);
                }
            }
        };
        app.stage().heightProperty().addListener(heightChangeListener);
        app.stage().maximizedProperty().addListener(maximizedChangeListener);
    }

    public void setIsSpectator(boolean isSpectator) {
        this.isSpectator = isSpectator;
    }

    public void showDialog(Node controller, Map<String, Object> params) {
        closeDialog();
        dialogContainer.getChildren().add(app.initAndRender(controller, params));
        dialogContainer.setVisible(true);
        dialogContainer.setMouseTransparent(false);
    }

    public void closeDialog() {

        if (dialogContainer != null && !dialogContainer.getChildren().isEmpty()) {
            for (Node node : new ArrayList<>(dialogContainer.getChildren())) {
                app.destroy(node);
            }
            dialogContainer.getChildren().clear();
        }

        if (dialogContainer != null) {
            dialogContainer.setVisible(false);
            dialogContainer.setMouseTransparent(true);
        }
        isKnightCardActionActive = false;
    }

    public void startRobberProcess() {
        robberService.startRobberProcess();
    }

    public boolean isKnightCardActionInProgress() {
        return isKnightCardActionActive;
    }

    public void playerSelectedForRobbery(TileResponseDTO tile, String targetPlayerId) {
        robberService.playerSelectedForRobbery(tile, targetPlayerId);
    }

    private void updateNextButtonState() {
        String currentAction = inGameService.currentActionProperty().get();
        boolean isMyTurn = inGameService.getCurrentPlayerIds().contains(user.getUserID());
        boolean isEnabled = isMyTurn && (ACTION_BUILD.equals(currentAction) || ACTION_ROBBED.equals(currentAction));
        Platform.runLater(() -> nextButton.setDisable(!isEnabled));
    }
}
