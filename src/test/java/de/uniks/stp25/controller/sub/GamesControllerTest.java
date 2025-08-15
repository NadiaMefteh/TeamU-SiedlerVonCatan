package de.uniks.stp25.controller.sub;

import de.uniks.stp25.ControllerTest;
import de.uniks.stp25.controller.LobbyController;
import de.uniks.stp25.model.Sprite;
import de.uniks.stp25.model.dto.rx.GameResponseDTO;
import de.uniks.stp25.network.REST.GameApiService;
import de.uniks.stp25.network.ws.Event;
import de.uniks.stp25.network.ws.EventListener;
import de.uniks.stp25.utils.TestSubscriber;
import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.subjects.PublishSubject;
import javafx.application.Platform;
import javafx.stage.Stage;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;

import javax.inject.Inject;
import javax.inject.Provider;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import static de.uniks.stp25.util.Constants.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;
import static org.testfx.util.WaitForAsyncUtils.waitForFxEvents;

public class GamesControllerTest extends ControllerTest {

    @Inject
    GamesController gamesController;
    @Mock
    GameApiService gameApiService;
    @Mock
    EventListener eventListener;
    @Mock
    LobbyController lobbyController;
    @Mock
    Provider<SingleGameController> singleGameProvider;

    @Override
    public void start(Stage stage) throws Exception {
        super.start(stage);
        testComponent.inject(this);
        when(singleGameProvider.get()).thenReturn(new SingleGameController(app));
        gamesController.setGameApiService(gameApiService);
        gamesController.setEventListener(eventListener);
        gamesController.setSubscriber(new TestSubscriber());
        gamesController.singleGameProvider = singleGameProvider;

        app.start(stage);
        stage.requestFocus();
    }

    @SuppressWarnings("unchecked")
    @Test
    public void testRender() {
        // Testet, ob Spiele aus der API geladen und korrekt angezeigt werden.

        GameResponseDTO dummyGame = new GameResponseDTO(null, null, "1", "Test Game", "owner", 1, false, null);
        List<GameResponseDTO> games = Collections.singletonList(dummyGame);

        when(gameApiService.getGames()).thenReturn(Observable.just(games));
        when(eventListener.listen(anyString(), any(Class.class))).thenReturn(Observable.empty());
        Platform.runLater(() -> app.show(gamesController, Map.of("lobbyController", lobbyController)));
        waitForFxEvents();
        verify(gameApiService).getGames();
        assertEquals(1, gamesController.gameList.size());
        assertEquals(1, gamesController.gameListShown.size());
        assertEquals("Test Game", gamesController.gameListShown.getFirst().name());
    }

    @SuppressWarnings("unchecked")
    @Test
    public void testHandleNewGameClicked() {
        // Testet, ob bei Klick auf "Neues Spiel" das InGame-Erstellungs-UI geöffnet wird.

        GameResponseDTO dummyGame = new GameResponseDTO(null, null, "1", "Test Game", "owner", 1, false, null);
        when(gameApiService.getGames()).thenReturn(Observable.just(Collections.singletonList(dummyGame)));
        when(eventListener.listen(anyString(), any(Class.class))).thenReturn(Observable.empty());
        Platform.runLater(() -> app.show(gamesController, Map.of("lobbyController", lobbyController)));
        waitForFxEvents();
        gamesController.handleNewGameClicked();
        verify(lobbyController).hookInGameCreationScreen(gamesController.gameList);
    }

    @SuppressWarnings("unchecked")
    @Test
    public void testSwitchSortMode() {
        // Testet die Sortierfunktion (auf- und absteigend) der Spiel-Liste.

        GameResponseDTO gameA = new GameResponseDTO(null, null, "1", "A Game", "owner", 1, false, null);
        GameResponseDTO gameB = new GameResponseDTO(null, null, "2", "B Game", "owner", 1, false, null);
        List<GameResponseDTO> games = Arrays.asList(gameB, gameA);

        when(gameApiService.getGames()).thenReturn(Observable.just(games));
        when(eventListener.listen(anyString(), any(Class.class))).thenReturn(Observable.empty());
        Platform.runLater(() -> app.show(gamesController, Map.of("lobbyController", lobbyController)));
        waitForFxEvents();
        assertEquals("A Game", gamesController.gameListShown.get(0).name());
        assertEquals("B Game", gamesController.gameListShown.get(1).name());
        assertTrue(gamesController.sortModeImg.getImage().getUrl().endsWith(Sprite.arrow_down.getPath()));
        interact(() -> gamesController.switchSortMode());
        waitForFxEvents();
        assertEquals("B Game", gamesController.gameListShown.get(0).name());
        assertEquals("A Game", gamesController.gameListShown.get(1).name());
        assertTrue(gamesController.sortModeImg.getImage().getUrl().endsWith(Sprite.arrow_up.getPath()));
        interact(() -> gamesController.switchSortMode());
        waitForFxEvents();
        assertEquals("A Game", gamesController.gameListShown.get(0).name());
        assertEquals("B Game", gamesController.gameListShown.get(1).name());
        assertTrue(gamesController.sortModeImg.getImage().getUrl().endsWith(Sprite.arrow_down.getPath()));
    }

    @SuppressWarnings("unchecked")
    @Test
    public void testFilter() {
        // Testet die Filterfunktion für Spielnamen in der Liste.

        GameResponseDTO gameA = new GameResponseDTO(null, null, "1", "Alpha Centauri", "owner", 1, false, null);
        GameResponseDTO gameB = new GameResponseDTO(null, null, "2", "Beta Test", "owner", 1, false, null);
        GameResponseDTO gameC = new GameResponseDTO(null, null, "3", "Alpha Prime", "owner", 1, false, null);
        List<GameResponseDTO> games = Arrays.asList(gameA, gameB, gameC);

        when(gameApiService.getGames()).thenReturn(Observable.just(games));
        when(eventListener.listen(anyString(), any(Class.class))).thenReturn(Observable.empty());
        Platform.runLater(() -> app.show(gamesController, Map.of("lobbyController", lobbyController)));
        waitForFxEvents();

        assertEquals(3, gamesController.gameListShown.size());
        interact(() -> gamesController.filterTextField.setText("Alpha"));
        waitForFxEvents();
        assertEquals(2, gamesController.gameListShown.size());
        assertTrue(gamesController.gameListShown.stream().allMatch(g -> g.name().contains("Alpha")));
        interact(() -> gamesController.filterTextField.setText(""));
        waitForFxEvents();
        assertEquals(3, gamesController.gameListShown.size());
    }

    @SuppressWarnings("unchecked")
    @Test
    public void testWebSocketEvents_GameUpdated() {
        // Testet, ob ein Spiel korrekt aktualisiert wird, wenn ein WebSocket-Update empfangen wird.

        GameResponseDTO gameA = new GameResponseDTO(null, null, "1", "A Game", "owner", 1, false, null);
        GameResponseDTO gameC = new GameResponseDTO(null, null, "3", "C Game", "owner", 1, false, null);
        List<GameResponseDTO> initialGames = Arrays.asList(gameA, gameC);

        PublishSubject<Event<GameResponseDTO>> updatedSubject = PublishSubject.create();

        when(gameApiService.getGames()).thenReturn(Observable.just(initialGames));
        when(eventListener.listen(eq(GAMES + ".*." + CREATED), any(Class.class))).thenReturn(Observable.empty());
        when(eventListener.listen(eq(GAMES + ".*." + UPDATED), any(Class.class))).thenReturn(updatedSubject);
        when(eventListener.listen(eq(GAMES + ".*." + DELETED), any(Class.class))).thenReturn(Observable.empty());

        Platform.runLater(() -> app.show(gamesController, Map.of("lobbyController", lobbyController)));
        waitForFxEvents();
        assertEquals(2, gamesController.gameListShown.size());
        assertEquals("A Game", gamesController.gameListShown.get(0).name());
        assertEquals("C Game", gamesController.gameListShown.get(1).name());
        GameResponseDTO updatedGame = new GameResponseDTO(null, null, "1", "B Game", "owner", 1, false, null);
        Event<GameResponseDTO> updatedEvent = new Event<>(GAMES + ".1." + UPDATED, updatedGame);

        interact(() -> updatedSubject.onNext(updatedEvent));
        waitForFxEvents();
        assertEquals(2, gamesController.gameList.size());
        assertEquals(2, gamesController.gameListShown.size());
        assertEquals("B Game", gamesController.gameListShown.get(0).name());
        assertEquals("C Game", gamesController.gameListShown.get(1).name());
    }

    @SuppressWarnings("unchecked")
    @Test
    public void testDestroy() {
        // Testet, ob bei Zerstörung des Controllers alle Ressourcen aufgeräumt werden.

        GameResponseDTO gameA = new GameResponseDTO(null, null, "1", "Apple Game", "owner", 1, false, null);
        GameResponseDTO gameB = new GameResponseDTO(null, null, "2", "Banana Game", "owner", 1, false, null);
        List<GameResponseDTO> games = Arrays.asList(gameA, gameB);

        when(gameApiService.getGames()).thenReturn(Observable.just(games));
        when(eventListener.listen(anyString(), any(Class.class))).thenReturn(Observable.empty());
        Platform.runLater(() -> app.show(gamesController, Map.of("lobbyController", lobbyController)));
        waitForFxEvents();
        assertEquals(2, gamesController.gameListShown.size());
        assertFalse(gamesController.subscriber.isDisposed());
        interact(() -> gamesController.filterTextField.setText("Apple"));
        waitForFxEvents();
        assertEquals(1, gamesController.gameListShown.size());
        interact(() -> gamesController.destroy());
        waitForFxEvents();
        assertTrue(gamesController.gameListShown.isEmpty());
        assertTrue(gamesController.subscriber.isDisposed());
        interact(() -> gamesController.filterTextField.setText("Banana"));
        waitForFxEvents();
        assertTrue(gamesController.gameListShown.isEmpty(), "List should remain empty after destroy, proving the listener was removed.");
    }
}