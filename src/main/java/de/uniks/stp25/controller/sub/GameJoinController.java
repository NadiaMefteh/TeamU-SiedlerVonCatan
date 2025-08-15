package de.uniks.stp25.controller.sub;

import de.uniks.stp25.App;
import de.uniks.stp25.controller.LobbyController;
import de.uniks.stp25.model.User;
import de.uniks.stp25.model.dto.rx.GameResponseDTO;
import de.uniks.stp25.service.GameJoinService;
import de.uniks.stp25.util.Constants;
import de.uniks.stp25.util.NotificationHelper;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.image.ImageView;
import javafx.scene.layout.VBox;
import org.fulib.fx.annotation.controller.Component;
import org.fulib.fx.annotation.event.OnDestroy;
import org.fulib.fx.annotation.event.OnRender;
import org.fulib.fx.controller.Subscriber;

import javax.inject.Inject;
import java.util.Map;

import static de.uniks.stp25.util.Constants.*;

@Component(view = "GameJoinView.fxml")
public class GameJoinController extends VBox {
    @FXML
    public Label titleLabel;
    @FXML
    public PasswordField passwordField;
    @FXML
    public ImageView cancelImageView;
    @FXML
    public ImageView passwordIMG;
    @FXML
    public Label gameNameLabel;
    @FXML
    public Button joinButton;
    @FXML
    public Button watchButton;
    public Boolean spectatorBoolean = false;


    @Inject
    NotificationHelper notificationHelper;
    @Inject
    public GameJoinService gameJoinService;
    private LobbyController lobbyController;

    @Inject
    public App app;
    @Inject
    public Subscriber subscriber;
    @Inject
    public User user;

    @OnDestroy
    public void destroy() {
        if (this.subscriber != null) {
            this.subscriber.dispose();
        }
    }

    @Inject
    public GameJoinController(GameJoinService gameJoinService, App app, Subscriber subscriber, User user) {
        this.app = app;
        this.subscriber = subscriber;
        this.gameJoinService = gameJoinService;
        this.user = user;
    }

    @OnRender
    public void render() {
        cancelImageView.onMouseClickedProperty().set(event -> handleOnCancelButtonClicked());
    }

    //----------- handler-Methods -------------------------------------------------------------------------------------

    public void handleOnCancelButtonClicked() {
        lobbyController.hookInLobbyScreen();
    }

    public void handleOnJoinButtonClicked() {
        spectatorBoolean = false; // Sicherstellen, dass die lokale Variable korrekt ist
        user.setSpectator(false); // Den globalen User-Status explizit setzen
        subscriber.subscribe(gameJoinService.tryJoinGame(passwordField.getText()), this::handleJoinStateChanged);
    }

    public void handleOnWatchButtonClicked() {
        subscriber.subscribe(gameJoinService.tryJoinGameSpectator(passwordField.getText()), this::handleJoinStateChanged);
        spectatorBoolean = true;
        user.setSpectator(true);
    }

    private void handleJoinStateChanged(Constants.GAME_JOIN_STATE newState) {
        switch (newState) {
            case GAME_JOINED ->
                    app.show("/gameLobby", Map.of("game", gameJoinService.getGame(), "isHost", false, "isSpectator", spectatorBoolean));
            case VALIDATION_FAILED -> notificationHelper.showError(ERROR_MESSAGE_VALIDATION_FAILED);
            case INVALID_PASSWORD -> notificationHelper.showError(ERROR_MESSAGE_INVALID_PASSWORD_JOIN);
            case GAME_NOT_FOUND -> notificationHelper.showError(ERROR_MESSAGE_GAME_NOT_FOUND);
            case USER_ALREADY_JOINED -> notificationHelper.showError(ERROR_MESSAGE_ALREADY_JOINED);
            case RATE_LIMIT_REACHED -> notificationHelper.showError(ERROR_MESSAGE_RATE_LIMIT_REACHED);
            case CLIENT_ERROR -> notificationHelper.showError(ERROR_MESSAGE_CLIENT_ERROR);
            default -> notificationHelper.showError(ERROR_MESSAGE_UNKNOWN_ERROR_CODE);
        }
    }

    //----------- handler-Methods -------------------------------------------------------------------------------------
    public void setLobbyController(LobbyController lobbyController) {
        this.lobbyController = lobbyController;
    }

    ///  Could be optimized by compiler. LobbyController should call another Controller and not direct other
    /// controller services?!
    /// Maybe merge some services vs. one service one controller
    public void setGame(GameResponseDTO gameResponseDTO) {
        gameJoinService.setGame(gameResponseDTO);
        gameNameLabel.setText(gameResponseDTO.name());
    }
}
