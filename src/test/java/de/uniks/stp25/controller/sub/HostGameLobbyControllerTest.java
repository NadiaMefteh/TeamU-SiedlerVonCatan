package de.uniks.stp25.controller.sub;

import de.uniks.stp25.App;
import de.uniks.stp25.ControllerTest;
import de.uniks.stp25.model.GameMemberVM;
import de.uniks.stp25.model.Sprite;
import de.uniks.stp25.model.User;
import de.uniks.stp25.model.dto.rx.GameResponseDTO;
import de.uniks.stp25.model.dto.rx.MemberResponseDTO;
import de.uniks.stp25.model.dto.rx.UserResponseDTO;
import de.uniks.stp25.service.GameLobbyService;
import de.uniks.stp25.service.HostGameLobbyService;
import de.uniks.stp25.service.UserService;
import de.uniks.stp25.util.Constants;
import de.uniks.stp25.util.ImageCache;
import de.uniks.stp25.util.NotificationHelper;
import de.uniks.stp25.utils.TestSubscriber;
import io.reactivex.rxjava3.core.Observable;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.stage.Stage;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.Spy;

import javax.inject.Inject;
import javax.inject.Provider;
import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

import static org.awaitility.Awaitility.await;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.*;
import static org.testfx.util.WaitForAsyncUtils.waitForFxEvents;

public class HostGameLobbyControllerTest extends ControllerTest {
    @Inject
    HostGameLobbyController hostGameLobbyController;
    @Inject
    App app;
    @Spy
    User user;
    @Mock
    HostGameLobbyService hostGameLobbyService;
    @Mock
    GameLobbyService gameLobbyService;
    @Mock
    UserService userService;
    @Mock
    Provider<SingleUserKickableController> singleMemberProvider;
    @Mock
    SettingsController settingsController;
    @Mock
    NotificationHelper notificationHelper;

    @Override
    public void start(Stage stage) throws Exception {
        super.start(stage);
        testComponent.inject(this);
        hostGameLobbyController.hostGameLobbyService = hostGameLobbyService;
        hostGameLobbyController.gameLobbyService = gameLobbyService;
        hostGameLobbyController.userService = userService;
        hostGameLobbyController.user = user;
        hostGameLobbyController.singleMemberProvider = singleMemberProvider;
        hostGameLobbyController.settingsController = settingsController;
        hostGameLobbyController.notificationHelper = notificationHelper;
        hostGameLobbyController.subscriber = new TestSubscriber();
        app.start(stage);
        stage.requestFocus();
    }

    @Test
    public void testRender() {
        // Testet, ob der Lobby-Controller korrekt initialisiert und die Host-Daten angezeigt werden.

        user.setName("HostPlayer");
        GameResponseDTO testGame = new GameResponseDTO(null, null, "game123", "Test Lobby", "hostId", 1, false, null);
        when(gameLobbyService.getMembersObservableHost()).thenReturn(FXCollections.observableArrayList());
        Platform.runLater(() -> app.show(hostGameLobbyController, Map.of("game", testGame)));
        waitForFxEvents();
        assertEquals("HostPlayer", hostGameLobbyController.ownerNameLabel.getText());
        assertEquals("Ready", hostGameLobbyController.setReadyButton.getText());
        String expectedImageUrl = ImageCache.get(Sprite.not_ready).getUrl();
        String actualImageUrl = hostGameLobbyController.ownerStatusImage.getImage().getUrl();
        assertEquals(expectedImageUrl, actualImageUrl);
        assertTrue(hostGameLobbyController.activeUsersListView.getItems().isEmpty());
    }

    @Test
    public void testHandleSetReadyButtonClicked() {
        // Testet, ob der "Ready"-Status durch Klick umgeschaltet wird.

        when(gameLobbyService.getMembersObservableHost()).thenReturn(FXCollections.observableArrayList());
        app.show(hostGameLobbyController);
        waitForFxEvents();
        interact(() -> hostGameLobbyController.handleSetReadyButtonClicked());
        verify(hostGameLobbyService).toggleReady(hostGameLobbyController.subscriber);
    }

    @Test
    public void testHandleCloseGameButtonClicked_Success() {
        // Testet, ob das Spiel erfolgreich geschlossen und zur Lobby zurückgekehrt wird.
        app.show(hostGameLobbyController);
        waitForFxEvents();
        when(hostGameLobbyService.deleteGame()).thenReturn(Observable.just(Constants.GAMES_REST_STATE.SUCCESS));
        doReturn(null).when(app).show(anyString());
        interact(() -> hostGameLobbyController.handleCloseGameButtonClicked());
        waitForFxEvents();
        verify(hostGameLobbyService).deleteGame();
        verify(settingsController).resetBlockedList();
        verify(gameLobbyService).resetLists();
        verify(app).show("/lobby");
    }

    @Test
    public void testHandleCloseGameButtonClicked_Failure() {
        // Testet das Verhalten bei fehlgeschlagenem Schließen des Spiels.

        GameResponseDTO testGame = new GameResponseDTO(null, null, "game123", "Test Lobby", "hostId", 1, false, null);
        interact(() -> app.show(hostGameLobbyController, Map.of("game", testGame)));
        waitForFxEvents();
        when(hostGameLobbyService.deleteGame()).thenReturn(Observable.just(Constants.GAMES_REST_STATE.NOT_FOUND));
        interact(() -> hostGameLobbyController.handleCloseGameButtonClicked());
        waitForFxEvents();
        verify(hostGameLobbyService).deleteGame();
        verify(notificationHelper).showError(Constants.ERROR_MESSAGE_GAME_NOT_FOUND);
        verify(app, never()).show("/lobby");
    }

    @Test
    public void testHandleStartGameButtonClicked_Success() {
        // Testet, ob das Spiel gestartet wird, wenn alle Bedingungen erfüllt sind.

        GameResponseDTO testGame = new GameResponseDTO(null, null, "game123", "Lobby", "hostId", 2, false, null);
        app.show(hostGameLobbyController, Map.of("game", testGame));
        UserResponseDTO otherUserDto = new UserResponseDTO(null, null, "player2", "Player2", "online", null);
        MemberResponseDTO otherMemberDto = new MemberResponseDTO(null, null, "game123", "player2", true, "#FF0000", false);
        GameMemberVM otherPlayerVM = new GameMemberVM(otherMemberDto, otherUserDto);
        MemberResponseDTO hostMemberDto = new MemberResponseDTO(null, null, "game123", "hostId", true, "#00FF00", false);
        UserResponseDTO hostUserDto = new UserResponseDTO(null, null, "hostId", "HostPlayer", "online", null);
        GameMemberVM hostVM = new GameMemberVM(hostMemberDto, hostUserDto);
        ObservableList<GameMemberVM> allMembers = FXCollections.observableArrayList(hostVM, otherPlayerVM);
        ObservableList<GameMemberVM> hostMembers = FXCollections.observableArrayList(otherPlayerVM);
        when(gameLobbyService.getMembersObservableAll()).thenReturn(allMembers);
        when(gameLobbyService.getMembersObservableHost()).thenReturn(hostMembers);
        when(gameLobbyService.getMembersObservableHostNoSpectator()).thenReturn(hostMembers);
        HashMap<String, String> colorMap = new HashMap<>();
        user.setUserID("hostId");
        colorMap.put("hostId", "#00FF00");
        colorMap.put("player2", "#FF0000");
        when(gameLobbyService.getColorMap()).thenReturn(colorMap);
        when(hostGameLobbyService.startGame()).thenReturn(Observable.just(testGame));
        when(hostGameLobbyService.getGameResponseDTO()).thenReturn(testGame);
        interact(() -> hostGameLobbyController.handleStartGameButtonClicked());
        waitForFxEvents();
        verify(hostGameLobbyService).startGame();
        verify(app).show(eq("/InGame"), anyMap());
        verifyNoInteractions(notificationHelper);
    }

    @Test
    public void testHandleStartGameButtonClicked_NotAllReady() {
        // Testet, ob ein Fehler angezeigt wird, wenn nicht alle Spieler bereit sind.

        GameResponseDTO testGame = new GameResponseDTO(null, null, "game123", "Lobby", "hostId", 2, false, null);
        app.show(hostGameLobbyController, Map.of("game", testGame));
        UserResponseDTO otherUserDto = new UserResponseDTO(null, null, "player2", "Player2", "online", null);
        MemberResponseDTO otherMemberDto = new MemberResponseDTO(null, null, "game123", "player2", false, "#FF0000", false);
        GameMemberVM otherPlayerVM = new GameMemberVM(otherMemberDto, otherUserDto);
        MemberResponseDTO hostMemberDto = new MemberResponseDTO(null, null, "game123", "hostId", true, "#00FF00", false);
        UserResponseDTO hostUserDto = new UserResponseDTO(null, null, "hostId", "HostPlayer", "online", null);
        GameMemberVM hostVM = new GameMemberVM(hostMemberDto, hostUserDto);
        ObservableList<GameMemberVM> allMembers = FXCollections.observableArrayList(hostVM, otherPlayerVM);
        ObservableList<GameMemberVM> hostMembers = FXCollections.observableArrayList(otherPlayerVM);
        when(gameLobbyService.getMembersObservableAll()).thenReturn(allMembers);
        when(gameLobbyService.getMembersObservableHost()).thenReturn(hostMembers);
        when(gameLobbyService.getMembersObservableHostNoSpectator()).thenReturn(hostMembers);
        HashMap<String, String> colorMap = new HashMap<>();
        user.setUserID("hostId");
        colorMap.put("hostId", "#00FF00");
        colorMap.put("player2", "#FF0000");
        when(gameLobbyService.getColorMap()).thenReturn(colorMap);
        interact(() -> hostGameLobbyController.handleStartGameButtonClicked());
        await().atMost(Duration.ofSeconds(2)).untilAsserted(() ->
                verify(notificationHelper).showError("All players must choose ready before the game can start.")
        );
        verify(hostGameLobbyService, never()).startGame();
        verify(app, never()).show(eq("/InGame"), anyMap());
    }

    @Test
    public void testHandleStartGameButtonClicked_PlayerHasNoColor() {
        // Testet, ob ein Fehler angezeigt wird, wenn ein Spieler keine Farbe gewählt hat.

        GameLobbyService gameLobbyService = mock(GameLobbyService.class);
        NotificationHelper notificationHelper = mock(NotificationHelper.class);
        hostGameLobbyController.gameLobbyService = gameLobbyService;
        hostGameLobbyController.notificationHelper = notificationHelper;
        GameResponseDTO testGame = new GameResponseDTO(null, null, "game123", "Lobby", "hostId", 2, false, null);
        interact(() -> app.show(hostGameLobbyController, Map.of("game", testGame)));
        MemberResponseDTO playerMember = new MemberResponseDTO(null, null, "game123", "player2", true, "", false);
        UserResponseDTO playerUser = new UserResponseDTO(null, null, "player2", "Player", "online", null);
        GameMemberVM player = new GameMemberVM(playerMember, playerUser);
        when(gameLobbyService.getMembersObservableHost()).thenReturn(FXCollections.observableArrayList(player));
        when(gameLobbyService.getMembersObservableHostNoSpectator()).thenReturn(FXCollections.observableArrayList(player));
        when(gameLobbyService.getColorMap()).thenReturn(new HashMap<>() {{
            put("hostId", "#00FF00");
        }});
        interact(() -> hostGameLobbyController.handleStartGameButtonClicked());
        await().atMost(Duration.ofSeconds(2)).untilAsserted(() ->
                verify(notificationHelper).showError("All players must choose a color if they are not a spectator before the game can start.")
        );

    }

    @Test
    public void testHandleStartGameButtonClicked_NotEnoughPlayers() {
        // Testet, ob ein Fehler angezeigt wird, wenn zu wenige Spieler vorhanden sind.

        GameLobbyService gameLobbyService = mock(GameLobbyService.class);
        NotificationHelper notificationHelper = mock(NotificationHelper.class);
        hostGameLobbyController.gameLobbyService = gameLobbyService;
        hostGameLobbyController.notificationHelper = notificationHelper;
        GameResponseDTO testGame = new GameResponseDTO(null, null, "game123", "Lobby", "hostId", 1, false, null);
        interact(() -> app.show(hostGameLobbyController, Map.of("game", testGame)));
        when(gameLobbyService.getMembersObservableHostNoSpectator()).thenReturn(FXCollections.observableArrayList());
        interact(() -> hostGameLobbyController.handleStartGameButtonClicked());
        verify(notificationHelper).showError(
                "Not enough players.\n" +
                        "Please wait for at least one more player to join before starting the game."
        );
    }
}