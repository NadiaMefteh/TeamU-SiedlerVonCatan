package de.uniks.stp25.controller.sub;

import de.uniks.stp25.App;
import de.uniks.stp25.controller.LobbyController;
import de.uniks.stp25.model.dto.rx.GameResponseDTO;
import de.uniks.stp25.service.GameCreationService;
import de.uniks.stp25.util.NotificationHelper;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.scene.image.ImageView;
import javafx.scene.layout.VBox;
import org.fulib.fx.annotation.controller.Component;
import org.fulib.fx.annotation.event.OnDestroy;
import org.fulib.fx.annotation.event.OnRender;
import org.fulib.fx.annotation.param.Param;
import org.fulib.fx.controller.Subscriber;

import javax.inject.Inject;
import java.util.List;
import java.util.Map;

import static de.uniks.stp25.util.Constants.*;

@Component(view = "GameCreationView.fxml")
public class GameCreationController extends VBox {
    @Inject
    public App app;
    @Inject
    public Subscriber subscriber;
    @FXML
    public TextField lobbyNameTextField;
    @FXML
    public TextField gamePWTextField;
    @FXML
    public Button createGameButton;
    @FXML
    public ImageView cancelImageView;
    @FXML
    public ImageView passwordIMG;
    @FXML
    public ImageView lobbyNameIMG;

    @Param("userID")
    String userID;

    @Inject
    NotificationHelper notificationHelper;
    @Inject
    public GameCreationService gameCreationService;
    private LobbyController lobbyController;
    private String gamePW;

    @OnDestroy
    public void destroy() {
        if (this.subscriber != null) {
            this.subscriber.dispose();
        }
    }

    @Inject
    public GameCreationController(GameCreationService gameCreationService, App app, Subscriber subscriber) {
        this.app = app;
        this.subscriber = subscriber;
        this.gameCreationService = gameCreationService;
    }

    public void setLobbyController(LobbyController lobbyController) {
        this.lobbyController = lobbyController;
    }

    @OnRender
    public void render() {
        cancelImageView.onMouseClickedProperty().set(event -> handleCancelClicked());
    }

    public void setGamesList(List<GameResponseDTO> gameList) {
        gameCreationService.setGameList(gameList);
    }

    //----------- handler-Methods -------------------------------------------------------------------------------------
    public void handleCancelClicked() {
        lobbyController.hookInLobbyScreen();
    }

    public void handleCreateClicked() {
        gamePW = gamePWTextField.getText();
        subscriber.subscribe(gameCreationService.tryCreateGame(lobbyNameTextField.getText(), gamePW),
                this::handleGameStateUpdated,
                throwable -> System.err.println("Error while creating the game: " + throwable.getMessage()));
    }

    public void handleGameStateUpdated(GAME_STATE newState) {
        switch (newState) {
            case GAME_CREATED ->
                    app.show("/gameLobby", Map.of("game", gameCreationService.getGame(), "gamePW", gamePW, "isHost", true));
            case VALIDATION_FAILED -> notificationHelper.showError(ERROR_MESSAGE_VALIDATION_FAILED);
            case TOKEN_FAILURE -> notificationHelper.showError(ERROR_MESSAGE_TOKEN_FAILURE);
            case NO_PERMISSION_TO_DELETE_GAME -> notificationHelper.showError(ERROR_MESSAGE_DELETE_GAME_NO_PERMISSION);
            case GAME_NOT_FOUND -> notificationHelper.showError(ERROR_MESSAGE_GAME_NOT_FOUND);
            case RATE_LIMIT_REACHED -> notificationHelper.showError(ERROR_MESSAGE_RATE_LIMIT_REACHED);
            case CLIENT_ERROR -> notificationHelper.showError(ERROR_MESSAGE_CLIENT_ERROR);
            case INVALID_GAMENAME -> notificationHelper.showError(ERROR_MESSAGE_INVALID_GAMENAME);
            case INVALID_PASSWORD -> notificationHelper.showError(ERROR_MESSAGE_INVALID_PASSWORD_CREATE);
            case UNKNOWN_ERROR_CODE -> notificationHelper.showError(ERROR_MESSAGE_UNKNOWN_ERROR_CODE);
        }
    }
    //----------- handler-Methods -------------------------------------------------------------------------------------
}
