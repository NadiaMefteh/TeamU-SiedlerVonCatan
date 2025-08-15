package de.uniks.stp25.controller.sub;

import de.uniks.stp25.ControllerTest;
import de.uniks.stp25.controller.LobbyController;
import de.uniks.stp25.model.dto.rx.GameResponseDTO;
import de.uniks.stp25.service.GameCreationService;
import de.uniks.stp25.util.NotificationHelper;
import de.uniks.stp25.utils.TestSubscriber;
import io.reactivex.rxjava3.core.Observable;
import javafx.stage.Stage;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.testfx.util.WaitForAsyncUtils;

import javax.inject.Inject;
import java.util.List;
import java.util.Map;

import static de.uniks.stp25.util.Constants.*;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class GameCreationControllerTest extends ControllerTest {
    @Inject
    GameCreationController gameCreationController;
    @Mock
    private GameCreationService gameCreationService;
    @Mock
    private NotificationHelper notificationHelper;
    @Mock
    private LobbyController lobbyController;

    @Override
    public void start(Stage stage) throws Exception {
        super.start(stage);
        testComponent.inject(this);
        gameCreationController.gameCreationService = gameCreationService;
        gameCreationController.notificationHelper = notificationHelper;
        gameCreationController.subscriber = new TestSubscriber();
        gameCreationController.setLobbyController(lobbyController);
        app.start(stage);
        app.show(gameCreationController);
        stage.requestFocus();
    }

    @Test
    void testGameCreationSucceedsWithValidInputs() {
        // Testet den erfolgreichen Ablauf der Spiel-Erstellung und Weiterleitung zum Game-Lobby-Screen.

        String gameName = "TestGame";
        String gamePassword = "password123";
        GameResponseDTO mockGame = new GameResponseDTO(null, null, "game123", gameName, "owner", 1, false, null);
        when(gameCreationService.tryCreateGame(gameName, gamePassword))
                .thenReturn(Observable.just(GAME_STATE.GAME_CREATED));
        when(gameCreationService.getGame()).thenReturn(mockGame);
        clickOn(gameCreationController.lobbyNameTextField).write(gameName);
        clickOn(gameCreationController.gamePWTextField).write(gamePassword);
        clickOn(gameCreationController.createGameButton);
        WaitForAsyncUtils.waitForFxEvents();
        verify(gameCreationService).tryCreateGame(gameName, gamePassword);
        verify(app).show(eq("/gameLobby"), eq(Map.of("game", mockGame, "gamePW", gamePassword, "isHost", true)));
    }

    @Test
    void testCancelButtonReturnsToLobbyScreen() {
        // Überprüft, ob der Cancel-Button korrekt zurück zum Lobby-Screen navigiert.

        clickOn(gameCreationController.cancelImageView);
        verify(lobbyController).hookInLobbyScreen();
    }

    @Test
    void testGameListIsSetCorrectlyInService() {
        // Testet, ob die übergebene Spielliste korrekt im Service gesetzt wird.

        List<GameResponseDTO> gameList = List.of(
                new GameResponseDTO(null, null, "game1", "Game1", "owner1", 1, false, null)
        );
        gameCreationController.setGamesList(gameList);
        verify(gameCreationService).setGameList(gameList);
    }

    @Test
    void testInvalidGameNameShowsErrorNotification() {
        // Validiert, ob bei leerem Spielnamen eine Fehlermeldung angezeigt wird.

        String gameName = "";
        String gamePassword = "password123";
        when(gameCreationService.tryCreateGame(gameName, gamePassword))
                .thenReturn(Observable.just(GAME_STATE.INVALID_GAMENAME));
        clickOn(gameCreationController.gamePWTextField).write(gamePassword);
        clickOn(gameCreationController.createGameButton);
        WaitForAsyncUtils.waitForFxEvents();
        verify(gameCreationService).tryCreateGame(gameName, gamePassword);
        verify(notificationHelper).showError(ERROR_MESSAGE_INVALID_GAMENAME);
    }

    @Test
    void testInvalidPasswordShowsErrorNotification() {
        // Stellt sicher, dass bei zu kurzem Passwort die passende Fehlermeldung angezeigt wird.

        String gameName = "TestGame";
        String gamePassword = "123";
        when(gameCreationService.tryCreateGame(gameName, gamePassword))
                .thenReturn(Observable.just(GAME_STATE.INVALID_PASSWORD));
        clickOn(gameCreationController.lobbyNameTextField).write(gameName);
        clickOn(gameCreationController.gamePWTextField).write(gamePassword);
        clickOn(gameCreationController.createGameButton);
        WaitForAsyncUtils.waitForFxEvents();
        verify(gameCreationService).tryCreateGame(gameName, gamePassword);
        verify(notificationHelper).showError(ERROR_MESSAGE_INVALID_PASSWORD_CREATE);
    }

    @Test
    void testNetworkErrorShowsClientErrorNotification() {
        // Testet die Behandlung eines Netzwerksfehlers mit Anzeige einer Fehlermeldung.

        String gameName = "TestGame";
        String gamePassword = "password123";
        when(gameCreationService.tryCreateGame(gameName, gamePassword))
                .thenReturn(Observable.just(GAME_STATE.CLIENT_ERROR));
        clickOn(gameCreationController.lobbyNameTextField).write(gameName);
        clickOn(gameCreationController.gamePWTextField).write(gamePassword);
        clickOn(gameCreationController.createGameButton);
        WaitForAsyncUtils.waitForFxEvents();
        verify(gameCreationService).tryCreateGame(gameName, gamePassword);
        verify(notificationHelper).showError(ERROR_MESSAGE_CLIENT_ERROR);
    }
}