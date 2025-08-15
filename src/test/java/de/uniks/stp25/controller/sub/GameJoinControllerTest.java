package de.uniks.stp25.controller.sub;
/*

import de.uniks.stp25.App;
import de.uniks.stp25.controller.LobbyController;
import de.uniks.stp25.model.dto.rx.GameResponseDTO;
import de.uniks.stp25.service.GameJoinService;
import de.uniks.stp25.util.Constants;
import de.uniks.stp25.util.NotificationHelper;
import de.uniks.stp25.utils.TestSubscriber; // Unser neuer, kombinierter TestSubscriber
import io.reactivex.rxjava3.core.Observable;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.stage.Stage;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import org.testfx.api.FxToolkit;
import org.testfx.framework.junit5.ApplicationTest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
@ExtendWith(MockitoExtension.class)
public class GameJoinControllerTest extends ApplicationTest {

    @Mock
    private App app;
    @Mock
    private GameJoinService gameJoinService;
    @Mock
    private LobbyController lobbyController;
    @Mock
    private NotificationHelper notificationHelper;

    private TestSubscriber subscriber;

    private GameJoinController gameJoinController;
    private AutoCloseable mocks;

    final GameResponseDTO testGame = new GameResponseDTO(null, null, "game123", "Test Game", "owner", 1, false);

    @Override
    public void start(Stage stage) throws Exception {
        mocks = MockitoAnnotations.openMocks(this);
        subscriber = new TestSubscriber();
        gameJoinController = new GameJoinController(gameJoinService, app, subscriber);

        gameJoinController.setLobbyController(lobbyController);
        gameJoinController.notificationHelper = notificationHelper;

        FXMLLoader loader = new FXMLLoader(GameJoinController.class.getResource("GameJoinView.fxml"));

        loader.setRoot(gameJoinController);
        loader.setControllerFactory(param -> gameJoinController);

        Parent root = loader.load();

        if (root != gameJoinController) {
            throw new IllegalStateException("The loaded root is not the controller instance!");
        }

        stage.setScene(new Scene(root));
        stage.setFullScreen(true);
        stage.show();
    }

    @AfterEach
    void cleanup() throws Exception {
        FxToolkit.cleanupStages();
        if (mocks != null) {
            mocks.close();
        }
        subscriber.dispose();
    }

    @Test
    void testSetGameDisplaysName() {
        interact(() -> gameJoinController.setGame(testGame));

        verify(gameJoinService).setGame(testGame);
        Label label = lookup("#gameNameLabel").query();
        assertEquals("Test Game", label.getText());
    }

    @Test
    void testSuccessfulJoin() {
        when(gameJoinService.tryJoinGame("correct_password"))
                .thenReturn(Observable.just(Constants.GAME_JOIN_STATE.GAME_JOINED));

        when(gameJoinService.getGame()).thenReturn(testGame);

        interact(() -> gameJoinController.setGame(testGame));

        clickOn("#passwordField").write("correct_password");
        clickOn("#joinButton");

        verify(gameJoinService).tryJoinGame("correct_password");
        verify(app).show(eq("/gameLobby"), anyMap());
        verifyNoInteractions(notificationHelper);
    }

    @Test
    void testInvalidPassword() {
        when(gameJoinService.tryJoinGame("wrong_password"))
                .thenReturn(Observable.just(Constants.GAME_JOIN_STATE.INVALID_PASSWORD));
        interact(() -> gameJoinController.setGame(testGame));

        clickOn("#passwordField").write("wrong_password");
        clickOn("#joinButton");

        verify(notificationHelper).showError(Constants.GAME_JOIN_STATE.INVALID_PASSWORD.toString());
        verify(app, never()).show(anyString(), anyMap());
    }

    @Test
    void testCancelButton() {
        interact(() -> gameJoinController.setGame(testGame));
        interact(() -> gameJoinController.render());

        clickOn("#cancelImageView");

        verify(lobbyController).hookInLobbyScreen();
    }

    @Test
    void testJoinFailsWith_ValidationFailed() {
        final String password = "any_password";
        when(gameJoinService.tryJoinGame(password))
                .thenReturn(Observable.just(Constants.GAME_JOIN_STATE.VALIDATION_FAILED));
        interact(() -> gameJoinController.setGame(testGame));

        clickOn("#passwordField").write(password);
        clickOn("#joinButton");

        verify(notificationHelper).showError(Constants.GAME_JOIN_STATE.VALIDATION_FAILED.toString());
        verify(app, never()).show(anyString(), anyMap());
    }

    @Test
    void testJoinFailsWith_GameNotFound() {
        final String password = "any_password";
        when(gameJoinService.tryJoinGame(password))
                .thenReturn(Observable.just(Constants.GAME_JOIN_STATE.GAME_NOT_FOUND));
        interact(() -> gameJoinController.setGame(testGame));

        clickOn("#passwordField").write(password);
        clickOn("#joinButton");

        verify(notificationHelper).showError(Constants.GAME_JOIN_STATE.GAME_NOT_FOUND.toString());
        verify(app, never()).show(anyString(), anyMap());
    }

    @Test
    void testJoinFailsWith_UserAlreadyJoined() {
        final String password = "any_password";
        when(gameJoinService.tryJoinGame(password))
                .thenReturn(Observable.just(Constants.GAME_JOIN_STATE.USER_ALREADY_JOINED));
        interact(() -> gameJoinController.setGame(testGame));

        clickOn("#passwordField").write(password);
        clickOn("#joinButton");

        verify(notificationHelper).showError(Constants.GAME_JOIN_STATE.USER_ALREADY_JOINED.toString());
        verify(app, never()).show(anyString(), anyMap());
    }

    @Test
    void testJoinFailsWith_RateLimitReached() {
        final String password = "any_password";
        when(gameJoinService.tryJoinGame(password))
                .thenReturn(Observable.just(Constants.GAME_JOIN_STATE.RATE_LIMIT_REACHED));
        interact(() -> gameJoinController.setGame(testGame));

        clickOn("#passwordField").write(password);
        clickOn("#joinButton");

        verify(notificationHelper).showError(Constants.GAME_JOIN_STATE.RATE_LIMIT_REACHED.toString());
        verify(app, never()).show(anyString(), anyMap());
    }

    @Test
    void testJoinFailsWith_ClientError() {
        final String password = "any_password";
        when(gameJoinService.tryJoinGame(password))
                .thenReturn(Observable.just(Constants.GAME_JOIN_STATE.CLIENT_ERROR));
        interact(() -> gameJoinController.setGame(testGame));

        clickOn("#passwordField").write(password);
        clickOn("#joinButton");

        verify(notificationHelper).showError(Constants.GAME_JOIN_STATE.CLIENT_ERROR.toString());
        verify(app, never()).show(anyString(), anyMap());
    }

    @Test
    void testJoinFailsWith_UnknownError() {
        final String password = "any_password";

        when(gameJoinService.tryJoinGame(password))
                .thenReturn(Observable.just(Constants.GAME_JOIN_STATE.UNKNOWN_ERROR_CODE));
        interact(() -> gameJoinController.setGame(testGame));

        clickOn("#passwordField").write(password);
        clickOn("#joinButton");


        verify(notificationHelper).showError(String.valueOf(Constants.GAME_JOIN_STATE.UNKNOWN_ERROR_CODE));
        verify(app, never()).show(anyString(), anyMap());
    }
}

 */