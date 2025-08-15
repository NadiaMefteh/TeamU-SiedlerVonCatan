package de.uniks.stp25.service;

import de.uniks.stp25.model.InGamePlayer;
import de.uniks.stp25.model.User;
import de.uniks.stp25.model.dto.rx.*;
import de.uniks.stp25.model.dto.tx.CreateMoveDTO;
import de.uniks.stp25.model.map.Point3D;
import de.uniks.stp25.network.REST.GameApiService;
import de.uniks.stp25.network.REST.PioneersApiService;
import de.uniks.stp25.util.NotificationHelper;
import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.plugins.RxJavaPlugins;
import io.reactivex.rxjava3.schedulers.Schedulers;
import javafx.collections.ObservableList;
import javafx.embed.swing.JFXPanel;
import org.fulib.fx.controller.Subscriber;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import javax.inject.Provider;
import java.time.Duration;
import java.util.HashMap;
import java.util.List;

import static org.awaitility.Awaitility.await;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.testfx.util.WaitForAsyncUtils.waitForFxEvents;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@ExtendWith(MockitoExtension.class)
public class InGameServiceTest {

    @Mock
    PioneersApiService pioneersApiService;
    @Mock
    UserService userService;
    @Mock
    User user;
    @Mock
    GameApiService gameApiService;
    @Mock
    GraphService graphService;
    @Mock
    NotificationHelper notificationHelper;
    @Mock // NEUES MOCK HINZUFÜGEN
    Provider<KnightCardService> knightCardServiceProvider;

    final GameResponseDTO testGame = new GameResponseDTO(
            null, null, "game123", "TestGame", "owner", 4, false, null
    );

    InGameService inGameService;
    // @Spy Annotation entfernen, da sie Probleme verursachen kann.
    Subscriber subscriber = new Subscriber();

    @BeforeAll
    static void initJfx() {
        new JFXPanel();
    }

    @BeforeEach
    void setUp() {
        // KORRIGIERTER KONSTRUKTORAUFRUF
        inGameService = new InGameService(user, userService, pioneersApiService, gameApiService, graphService, notificationHelper, knightCardServiceProvider);
    }

    @BeforeAll
    void initRxJavaSchedulers() {
        RxJavaPlugins.setIoSchedulerHandler(scheduler -> Schedulers.trampoline());
        RxJavaPlugins.setComputationSchedulerHandler(scheduler -> Schedulers.trampoline());
        RxJavaPlugins.setNewThreadSchedulerHandler(scheduler -> Schedulers.trampoline());
    }

    @AfterEach
    void resetRxJavaSchedulers() {
        RxJavaPlugins.reset();
    }

    @Test
    void testSetAndGetGameID() {
        inGameService.setGame(testGame);
        assertEquals("game123", inGameService.getGameID());
    }

    @Test
    void testGetInGamePlayers() {
        ObservableList<InGamePlayer> players = inGameService.getInGamePlayers();
        assertNotNull(players);
        assertTrue(players.isEmpty());
    }

    @Test
    void testSetCurrentUsersAndAction() {
        inGameService.setGame(testGame);
        ExpectedMoveResponseDTO move = new ExpectedMoveResponseDTO("build", List.of("p1", "p2"));
        StateResponseDTO stateDto = new StateResponseDTO(null, "game123", List.of(move), new Point3D(0, 0, 0), null);
        when(pioneersApiService.getState("game123")).thenReturn(Observable.just(stateDto));

        inGameService.setCurrentUsersAndAction(subscriber);

        await().atMost(Duration.ofSeconds(1))
                .until(() -> inGameService.currentActionProperty().get() != null && !inGameService.currentActionProperty().get().isEmpty());

        assertEquals("build", inGameService.currentActionProperty().get());
        assertEquals(List.of("p1", "p2"), inGameService.getCurrentPlayerIds());
    }

    @Test
    void testLoadPlayers_Success() {
        inGameService.setGame(testGame);

        HashMap<String, Integer> resources1 = new HashMap<>() {{
            put("lumber", 2);
            put("brick", 1);
        }};
        HashMap<String, Integer> buildings1 = new HashMap<>() {{
            put("settlement", 5);
            put("city", 4);
        }};
        HashMap<String, Integer> resources2 = new HashMap<>() {{
            put("grain", 3);
            put("wool", 1);
        }};
        HashMap<String, Integer> buildings2 = new HashMap<>() {{
            put("settlement", 4);
            put("city", 3);
        }};

        // PlayerResponseDTO now takes 14 arguments
        PlayerResponseDTO player1 = new PlayerResponseDTO("game123", "user1", "#FF0000", true, 6, resources1, buildings1, 0, 0, false, false, null, List.of(), 0);
        PlayerResponseDTO player2 = new PlayerResponseDTO("game123", "user2", "#0000FF", false, 4, resources2, buildings2, 0, 0, false, false, null, List.of(), 0);
        List<PlayerResponseDTO> playerList = List.of(player1, player2);

        UserResponseDTO user1 = new UserResponseDTO(null, null, "user1", "Lana", "online", "avatar1");
        UserResponseDTO user2 = new UserResponseDTO(null, null, "user2", "YouKnow", "offline", "avatar2");

        when(pioneersApiService.getPlayers("game123")).thenReturn(Observable.just(playerList));
        when(userService.getUserByID("user1")).thenReturn(Observable.just(user1));
        when(userService.getUserByID("user2")).thenReturn(Observable.just(user2));
        when(user.getUserID()).thenReturn("user1");

        inGameService.loadPlayers(subscriber);
        await().atMost(Duration.ofSeconds(2))
                .until(() -> inGameService.getInGamePlayers().size() == 2);

        ObservableList<InGamePlayer> loadedPlayers = inGameService.getInGamePlayers();
        assertEquals(2, loadedPlayers.size());

        InGamePlayer loadedPlayer1 = loadedPlayers.stream().filter(p -> p.getUserId().equals("user1")).findFirst().orElseThrow();
        assertEquals("user1", loadedPlayer1.getUserId());
        assertEquals("Lana", loadedPlayer1.getUsername());
        assertEquals(2, loadedPlayer1.resourceProperty().get("lumber"));
        assertEquals(5, loadedPlayer1.getRemainingBuildings().get("settlement"));
    }

    @Test
    void testNextTurn() {
        inGameService.setGame(testGame);
        // MoveResponseDTO now takes 11 arguments
        MoveResponseDTO dummyResponse = new MoveResponseDTO(null, "move1", "game123", "p1", "build", 0, null, null, null, null, null);
        when(pioneersApiService.createMove(eq("game123"), any(CreateMoveDTO.class)))
                .thenReturn(Observable.just(dummyResponse));

        inGameService.next(subscriber);

        ArgumentCaptor<CreateMoveDTO> moveCaptor = ArgumentCaptor.forClass(CreateMoveDTO.class);
        verify(pioneersApiService).createMove(eq("game123"), moveCaptor.capture());

        CreateMoveDTO capturedMove = moveCaptor.getValue();
        assertEquals("build", capturedMove.action());
        assertNull(capturedMove.building());
    }

    @Test
    void testUpdatePlayerStates() {
        // PlayerResponseDTO now takes 14 arguments
        PlayerResponseDTO pr1 = new PlayerResponseDTO("g", "user1", "c", true, 0, new HashMap<>(), new HashMap<>(), 0, 0, false, false, null, List.of(), 0);
        UserResponseDTO ur1 = new UserResponseDTO(null, null, "user1", "Alice", null, null);
        InGamePlayer player1 = spy(new InGamePlayer(pr1, ur1));

        PlayerResponseDTO pr2 = new PlayerResponseDTO("g", "user2", "c", true, 0, new HashMap<>(), new HashMap<>(), 0, 0, false, false, null, List.of(), 0);
        UserResponseDTO ur2 = new UserResponseDTO(null, null, "user2", "Bob", null, null);
        InGamePlayer player2 = spy(new InGamePlayer(pr2, ur2));

        inGameService.getInGamePlayers().addAll(player1, player2);

        List<String> activeIds = List.of("user2");
        inGameService.updatePlayerStatesAndSetCurrentPlayer(activeIds, "");

        waitForFxEvents();

        verify(player1).setIsCurrentPlayer(false);
        verify(player2).setIsCurrentPlayer(true);
        assertEquals(player2, inGameService.getPlayer());
    }

    @Test
    void testTradeWithBank() {
        inGameService.setGame(testGame);

        HashMap<String, Integer> tradingCards = new HashMap<>();
        tradingCards.put("lumber", -4);
        tradingCards.put("brick", 1);

        // MoveResponseDTO now takes 11 arguments
        MoveResponseDTO expectedResponse = new MoveResponseDTO(null, "move1", "game123", "user1", "build", 0, null, null, tradingCards, "684072366f72202b72406465", null);
        when(pioneersApiService.createMove(eq("game123"), any(CreateMoveDTO.class)))
                .thenReturn(Observable.just(expectedResponse));

        Observable<MoveResponseDTO> result = inGameService.tradeWithBank(tradingCards);

        assertNotNull(result);

        ArgumentCaptor<CreateMoveDTO> moveCaptor = ArgumentCaptor.forClass(CreateMoveDTO.class);
        verify(pioneersApiService).createMove(eq("game123"), moveCaptor.capture());

        CreateMoveDTO capturedMove = moveCaptor.getValue();
        assertEquals("build", capturedMove.action());
        assertNull(capturedMove.building());
        assertEquals(tradingCards, capturedMove.resources());
        assertEquals("684072366f72202b72406465", capturedMove.partner());
    }
}