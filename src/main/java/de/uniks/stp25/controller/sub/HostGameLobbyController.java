package de.uniks.stp25.controller.sub;

import de.uniks.stp25.App;
import de.uniks.stp25.model.GameMemberVM;
import de.uniks.stp25.model.GameSettings;
import de.uniks.stp25.model.Sprite;
import de.uniks.stp25.model.dto.rx.GameResponseDTO;
import de.uniks.stp25.service.HostGameLobbyService;
import de.uniks.stp25.service.InGameService;
import de.uniks.stp25.service.UserService;
import de.uniks.stp25.util.ImageCache;
import de.uniks.stp25.util.NotificationHelper;
import jakarta.inject.Inject;
import javafx.beans.value.ChangeListener;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundFill;
import javafx.scene.paint.Color;
import org.fulib.fx.annotation.controller.Component;
import org.fulib.fx.annotation.event.OnRender;
import org.fulib.fx.constructs.listview.ComponentListCell;
import org.fulib.fx.controller.Subscriber;

import javax.inject.Provider;
import java.util.HashMap;
import java.util.Map;

import static de.uniks.stp25.util.Constants.*;

@Component(view = "HostGameLobby.fxml")
public class HostGameLobbyController extends BaseGameLobbyController {

    @FXML
    public Button setReadyButton;
    @FXML
    public ListView<GameMemberVM> activeUsersListView;
    @FXML
    public Label ownerNameLabel;
    @FXML
    public ImageView ownerStatusImage;
    @Inject
    GameSettings gameSettings;
    @Inject
    UserService userService;
    @Inject
    Provider<SingleUserKickableController> singleMemberProvider;
    @Inject
    public HostGameLobbyService hostGameLobbyService;
    @Inject
    NotificationHelper notificationHelper;
    @Inject
    InGameService inGameService;

    private final ChangeListener<Boolean> readyChangeListener = (obs, oldValue, newValue) -> readyChanged(newValue);
    private final ChangeListener<String> colorChangeListener = (obs, oldValue, newValue) -> setSelectedColor(newValue);

    @Inject
    public HostGameLobbyController(App app, Subscriber subscriber, HostGameLobbyService hostGameLobbyService,
                                   UserService userService) {
        super(app, subscriber);
        this.hostGameLobbyService = hostGameLobbyService;
        this.userService = userService;
    }

    @OnRender
    public void render() {
        activeUsersListView.setBackground(new Background(new BackgroundFill(Color.TRANSPARENT, null, null)));

        // show the owner of the game
        ownerNameLabel.setText(user.getName());

        user.readyProperty().addListener(readyChangeListener);
        user.setReady(false);
        readyChanged(user.isReady());

        user.colorProperty().addListener(colorChangeListener);
        user.setColor("");
        setSelectedColor(user.getColor());

        // show the members
        activeUsersListView.setItems(gameLobbyService.getMembersObservableHost());
        activeUsersListView.setCellFactory(param -> new ComponentListCell<>(app, singleMemberProvider,
                new HashMap<>() {{
                    put("gameResponseDTO", hostGameLobbyService.getGameResponseDTO());
                }}));
    }

    @Override
    public void destroy() {
        subscriber.dispose();
        super.destroy();
        activeUsersListView.getItems().clear();
        app.destroy(settingsController);
        user.readyProperty().removeListener(readyChangeListener);
        user.colorProperty().removeListener(colorChangeListener);
    }

    //----------- handler-Methods -------------------------------------------------------------------------------------
    public void handleSetReadyButtonClicked() {
        hostGameLobbyService.toggleReady(subscriber);
    }

    public void handleStartGameButtonClicked() {

        // Prüfen, ob genug Spieler vorhanden sind
        if (gameLobbyService.getMembersObservableHostNoSpectator().isEmpty()) {
            notificationHelper.showError("Not enough players.\n" +
                    "Please wait for at least one more player to join before starting the game.");
            return;
        }

        // Prüfen, ob jeder Spieler eine Farbe hat
        if (!checkAllColoredOrSpectator()) {
            notificationHelper.showError("All players must choose a color if they are not a spectator before the game can start.");
            return;
        }

        if (checkAllReady()) return;

        // weiterleitung des DTOs
        inGameService.setGame(hostGameLobbyService.getGameResponseDTO());
        subscriber.subscribe(hostGameLobbyService.startGame(),
                updatedGame -> {
                    settingsController.resetBlockedList();
                    System.out.println("Starting Game! ID: " + updatedGame._id());
                    app.show("/InGame", Map.of("gameResponseDTO", hostGameLobbyService.getGameResponseDTO(), "colorMap", gameLobbyService.getColorMap()));
                },
                error -> System.err.println("Failed to start the game: " + error.getMessage())
        );

    }

    private boolean checkAllReady() {
        // Prüfen ob jeder ready gesetzt hat
        for (GameMemberVM gameMemberVM : gameLobbyService.getMembersObservableAll()) {
            if (!gameMemberVM.isReady()) {
                notificationHelper.showError("All players must choose ready before the game can start.");
                return true;
            }
        }
        return false;
    }

    private boolean checkAllColoredOrSpectator() {
        HashMap<String, String> colors = gameLobbyService.getColorMap();

        for (GameMemberVM gameMemberVM : gameLobbyService.getMembersObservableHost()) {
            if (!gameMemberVM.isSpectator()) {
                String color = colors.get(gameMemberVM.getUserId());
                if (color == null || color.isEmpty()) {
                    return false;
                }
            }
        }
        String hostColor = colors.get(user.getUserID()); // check owner color selected as he is not in the list
        return hostColor != null && !hostColor.isEmpty();
    }

    public void handleCloseGameButtonClicked() {
        subscriber.subscribe(hostGameLobbyService.deleteGame(),
                state -> {
                    if (state == GAMES_REST_STATE.SUCCESS) {
                        settingsController.resetBlockedList();
                        gameLobbyService.resetLists();
                        app.show("/lobby");
                    } else {
                        handleHttpError(state);
                    }
                }
        );
    }

    private void handleHttpError(GAMES_REST_STATE state) {
        System.err.println("Error: " + state.name()); // maybe further error handling
        switch (state) {
            case VALIDATION_FAILED -> notificationHelper.showError(ERROR_MESSAGE_VALIDATION_FAILED);
            case TOKEN_FAILURE -> notificationHelper.showError(ERROR_MESSAGE_TOKEN_FAILURE);
            case NOT_FOUND -> notificationHelper.showError(ERROR_MESSAGE_GAME_NOT_FOUND);
            case RATE_LIMIT_REACHED -> notificationHelper.showError(ERROR_MESSAGE_RATE_LIMIT_REACHED);
            case CLIENT_ERROR -> notificationHelper.showError(ERROR_MESSAGE_CLIENT_ERROR);
            case NO_PERMISSION -> notificationHelper.showError(ERROR_MESSAGE_DELETE_GAME_NO_PERMISSION);
            default -> notificationHelper.showError(ERROR_MESSAGE_UNKNOWN_ERROR_CODE);
        }
    }

    public void setGame(GameResponseDTO gameResponseDTO) {
        hostGameLobbyService.setGameResponseDTO(gameResponseDTO);
    }

    private void readyChanged(Boolean isReady) {
        if (isReady) {
            ownerStatusImage.setImage(ImageCache.get(Sprite.ready));
            setReadyButton.setText(NOT_READY);
        } else {
            ownerStatusImage.setImage(ImageCache.get(Sprite.not_ready));
            setReadyButton.setText(READY);
        }
    }
    //----------- handler-Methods -------------------------------------------------------------------------------------
}