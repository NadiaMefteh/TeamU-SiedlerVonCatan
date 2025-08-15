package de.uniks.stp25.controller;

import de.uniks.stp25.App;
import de.uniks.stp25.Main;
import de.uniks.stp25.controller.sub.*;
import de.uniks.stp25.model.GameMemberVM;
import de.uniks.stp25.model.GameSettings;
import de.uniks.stp25.model.User;
import de.uniks.stp25.model.dto.rx.GameResponseDTO;
import de.uniks.stp25.model.dto.rx.MemberResponseDTO;
import de.uniks.stp25.model.dto.rx.UserResponseDTO;
import de.uniks.stp25.network.ws.EventListener;
import de.uniks.stp25.service.GameLobbyService;
import de.uniks.stp25.service.HttpExceptionService;
import de.uniks.stp25.service.InGameService;
import de.uniks.stp25.service.MemberGameLobbyService;
import de.uniks.stp25.util.NotificationHelper;
import jakarta.inject.Inject;
import javafx.application.Platform;
import javafx.collections.ListChangeListener;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.image.Image;
import javafx.scene.layout.*;
import org.fulib.fx.annotation.controller.Controller;
import org.fulib.fx.annotation.controller.Title;
import org.fulib.fx.annotation.event.OnDestroy;
import org.fulib.fx.annotation.event.OnRender;
import org.fulib.fx.annotation.param.Param;
import org.fulib.fx.controller.Subscriber;
import retrofit2.HttpException;

import javax.inject.Provider;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import static de.uniks.stp25.util.Constants.*;

@Title("GameLobby")
@Controller
public class GameLobbyController extends BaseController {

    @FXML
    public HBox componentHBox;
    @FXML
    public StackPane rootStackPane;
    @FXML
    public HBox overlayHBox;
    @FXML
    HBox musicControllerBox;

    @Param("game")
    GameResponseDTO game;
    @Param("gamePW")
    String gamePW;
    @Param("isHost")
    boolean isHost;
    @Param("isSpectator")
    boolean isSpectator;

    @Inject
    User user;
    @Inject
    GameSettings gameSettings;
    @Inject
    Provider<MemberGameLobbyController> memberGameLobbyControllerProvider;
    @Inject
    Provider<HostGameLobbyController> hostGameLobbyControllerProvider;
    @Inject
    ChatSubComponent chatSubComponent;
    @Inject
    GameLobbyService gameLobbyService;
    @Inject
    EventListener eventListener;
    @Inject
    NotificationHelper notificationHelper;
    @Inject
    MusicController musicController;
    @Inject
    SettingsController settingsController;
    @Inject
    MemberGameLobbyService memberGameLobbyService;
    @Inject
    InGameService inGameService;
    @Inject
    InGameController inGameController;
    @Inject
    HttpExceptionService httpExceptionService;

    public HostGameLobbyController hostGameLobbyController;
    public MemberGameLobbyController memberGameLobbyController;
    private final List<UserResponseDTO> allUsers = new ArrayList<>();
    private final ListChangeListener<GameMemberVM> memberChangeListener = change -> settingsController.setMembers(gameLobbyService.getMembersObservableAll());

    @Inject
    public GameLobbyController(App app, Subscriber subscriber, User user) {
        super(app, subscriber);
        this.user = user;
    }

    @OnRender
    public void render() {
        gameLobbyService.resetLists();
        rootStackPane.setBackground(new Background(new BackgroundImage(
                new Image(Objects.requireNonNull(Main.class.getResource("images/lobby.png")).toExternalForm()),
                BackgroundRepeat.NO_REPEAT, BackgroundRepeat.NO_REPEAT, BackgroundPosition.CENTER,
                new BackgroundSize(BackgroundSize.AUTO, BackgroundSize.AUTO, false, false, false, true))));

        musicControllerBox.getChildren().add(app.initAndRender(musicController));

        getMembers();
        createWS();

        if (isHost) {
            this.hostGameLobbyController = app.initAndRender(hostGameLobbyControllerProvider.get());
            this.hostGameLobbyController.setGame(game);
            componentHBox.getChildren().addFirst(hostGameLobbyController);
        } else {
            this.memberGameLobbyController = app.initAndRender(memberGameLobbyControllerProvider.get());
            this.memberGameLobbyController.setGame(game);
            componentHBox.getChildren().addFirst(memberGameLobbyController);
        }

        settingsController.setIsHost(isHost);
        settingsController.setIsSpectator(isSpectator);
        inGameController.setIsSpectator(isSpectator);
        // Initialize the color controller and add it to the componentHBox
        componentHBox.getChildren().add(app.initAndRender(settingsController, Map.of("OverlayHBox", overlayHBox)));
        settingsController.setMembers(gameLobbyService.getMembersObservableAll());
        gameLobbyService.getMembersObservableAll().addListener(memberChangeListener);

        settingsController.setOnColorSelected(colorName -> {
            if (isHost) {
                this.hostGameLobbyController.setSelectedColor(colorName);
                user.setColor(colorName);
                this.hostGameLobbyController.hostGameLobbyService.updateColor(subscriber, colorName);
            } else {
                this.memberGameLobbyController.setSelectedColor(colorName);
                user.setColor(colorName);
                this.memberGameLobbyController.memberGameLobbyService.updateColor(subscriber, colorName);
            }
        });

        gameSettings.setOnSettingsSelected(gameSettings -> {
            if (!isHost) {
                settingsController.updateSlidersFromSettings(gameSettings);
            }

            if (isHost) {
                this.hostGameLobbyController.hostGameLobbyService.updateSettings(subscriber, gamePW);
            }
        });


        componentHBox.getChildren().add(app.initAndRender(chatSubComponent, Map.of("namespace", GAMES, "partners", allUsers, "parentID", game._id())));
    }

    @OnDestroy
    public void onDestroy() {
        for (var node : componentHBox.getChildren()) {      // destroy all controllers in the HBox
            destroyIfController(node);
            app.destroy(node);
        }
        app.destroy(musicController);
        subscriber.dispose();
        gameLobbyService.getMembersObservableAll().removeListener(memberChangeListener);
        gameSettings.setOnSettingsSelected(null);
        super.destroy();
    }

    public void onOptionsClick() {
        musicControllerBox.setVisible(!musicControllerBox.isVisible());
    }

    private void destroyIfController(Node node) {
        switch (node) {
            case HostGameLobbyController ignored -> this.hostGameLobbyController.destroy();
            case MemberGameLobbyController ignored -> this.memberGameLobbyController.destroy();
            case SettingsController ignored -> this.settingsController.destroy();
            case ChatSubComponent ignored -> chatSubComponent.onDestroy();
            default -> System.out.println("Expected a controller in LobbyController.destroyIfController() but got: " +
                    node + " instead.");
        }
    }

    private void getMembers() {
        subscriber.subscribe(gameLobbyService.getMembers(game._id()),
                memberResponseDTOS -> {
                    for (MemberResponseDTO memberResponseDTO : memberResponseDTOS) {
                        addMemberToList(memberResponseDTO);
                    }
                },
                throwable -> {
                    System.err.println("Failed to fetch messages: " + throwable.getMessage());
                    if (throwable instanceof HttpException httpException) {
                        httpExceptionService.handleHttpException(httpException.code(), notificationHelper);
                    }
                });
    }

    private void createWS() {
        subscriber.subscribe(eventListener.listen(GAMES + "." + game._id() + "." + MEMBERS + ".*." + CREATED, MemberResponseDTO.class),
                event -> addMemberToList(event.data()));

        subscriber.subscribe(eventListener.listen(GAMES + "." + game._id() + "." + MEMBERS + ".*." + UPDATED, MemberResponseDTO.class),
                event -> subscriber.subscribe(gameLobbyService.getUserByID(event.data().userId()),
                        userResponseDTO -> gameLobbyService.updateMember(event.data(), userResponseDTO),
                        this::handleErrors
                )
        );

        subscriber.subscribe(eventListener.listen(GAMES + "." + game._id() + "." + MEMBERS + ".*." + DELETED, MemberResponseDTO.class),
                event -> {
                    if (event.data().userId().equals(user.getUserID())) {
                        gameLobbyService.resetLists();
                        settingsController.resetBlockedList();
                        user.setReady(false);
                        app.show("/lobby");
                    } else {
                        gameLobbyService.removeMember(event.data().userId());
                    }
                }
        );

        subscriber.subscribe(eventListener.listen(GAMES + "." + game._id() + ".*", GameResponseDTO.class),
                event -> {
                    switch (event.suffix()) {
                        case UPDATED -> Platform.runLater(() -> {
                            memberGameLobbyService.setGameResponseDTO(event.data());
                            if (event.data().started()) {
                                inGameService.resetLists();
                                Platform.runLater(() -> {
                                    inGameService.setGame(event.data());
                                    settingsController.resetBlockedList();
                                    app.show("/InGame", Map.of("gameResponseDTO", event.data(), "colorMap", gameLobbyService.getColorMap(), "isSpectator", isSpectator));
                                });
                            }
                        });
                        case DELETED -> {
                            settingsController.resetBlockedList();
                            gameLobbyService.resetLists();
                            user.setReady(false);
                            app.show("/lobby");
                        }
                    }
                }
        );
    }

    private void addMemberToList(MemberResponseDTO member) {
        subscriber.subscribe(gameLobbyService.getUserByID(member.userId()),
                userResponseDTO -> {
                    boolean alreadySet = false;
                    for (UserResponseDTO user : allUsers) {
                        if (user._id().equals(member.userId())) {
                            alreadySet = true;
                            break;
                        }
                    }
                    if (!alreadySet) {
                        allUsers.add(userResponseDTO);
                    }

                    alreadySet = false;
                    for (GameMemberVM gameMember : gameLobbyService.getMembersObservableAll()) {
                        if (gameMember.getUserId().equals(member.userId())) {
                            alreadySet = true;
                            break;
                        }
                    }
                    if (!alreadySet) {
                        gameLobbyService.addMember(new GameMemberVM(member, userResponseDTO));
                    }
                },
                this::handleErrors
        );
    }

    private void handleErrors(Throwable throwable) {
        System.err.println("Failed to fetch messages: " + throwable.getMessage());
        if (throwable instanceof HttpException httpException) {
            switch (httpException.code()) {
                case 400 -> notificationHelper.showError(ERROR_MESSAGE_VALIDATION_FAILED);
                case 401 -> notificationHelper.showError(ERROR_MESSAGE_TOKEN_FAILURE);
                case 404 -> notificationHelper.showError(ERROR_MESSAGE_MESSAGE_NOT_FOUND);
                case 429 -> notificationHelper.showError(ERROR_MESSAGE_RATE_LIMIT_REACHED);
                default -> notificationHelper.showError(ERROR_MESSAGE_UNKNOWN_ERROR_CODE);
            }
        }
    }

}
