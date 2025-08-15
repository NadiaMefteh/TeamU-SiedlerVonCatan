package de.uniks.stp25.service;

import de.uniks.stp25.model.GameSettings;
import de.uniks.stp25.model.User;
import de.uniks.stp25.model.dto.rx.GameResponseDTO;
import de.uniks.stp25.model.dto.tx.UpdateGameDTO;
import de.uniks.stp25.network.REST.GameApiService;
import de.uniks.stp25.network.REST.MemberApiService;
import de.uniks.stp25.util.Constants;
import de.uniks.stp25.util.Constants.GAMES_REST_STATE;
import de.uniks.stp25.utils.TestUtils;
import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.observers.TestObserver;
import io.reactivex.rxjava3.plugins.RxJavaPlugins;
import io.reactivex.rxjava3.schedulers.TestScheduler;
import org.fulib.fx.controller.Subscriber;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.testfx.framework.junit5.ApplicationTest;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.concurrent.TimeUnit;

import static org.awaitility.Awaitility.await;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

public class HostGameLobbyServiceTest extends ApplicationTest {

    private GameApiService gameApiService;
    private MemberApiService memberApiService;
    private HostGameLobbyService hostGameLobbyService;
    private Subscriber subscriber;
    private GameResponseDTO gameResponseDTO;
    private TestScheduler testScheduler;

    @BeforeEach
    void setUpRxJavaSchedulers() {
        testScheduler = new TestScheduler();
        RxJavaPlugins.setIoSchedulerHandler(scheduler -> testScheduler);
        RxJavaPlugins.setComputationSchedulerHandler(scheduler -> testScheduler);
        RxJavaPlugins.setNewThreadSchedulerHandler(scheduler -> testScheduler);
    }

    @AfterEach
    void tearDownRxJavaSchedulers() {
        RxJavaPlugins.reset();
        if (testScheduler != null) {
            testScheduler.shutdown();
        }
    }

    @BeforeEach
    public void setUp() {
        GameSettings gameSettings = mock(GameSettings.class); // Dummy-Objekt hinzugefügt
        User user = mock(User.class);
        gameApiService = mock(GameApiService.class);
        memberApiService = mock(MemberApiService.class);
        hostGameLobbyService = spy(new HostGameLobbyService(user, gameApiService, gameSettings));
        if (subscriber != null) {
            subscriber.dispose();
        }
        subscriber = new Subscriber();
        TestUtils.injectPrivateField(hostGameLobbyService, "memberApiService", memberApiService);
        gameResponseDTO = new GameResponseDTO("2024-06-01T12:00:00Z", "2024-06-01T12:00:00Z", "game123", "TestGame", "owner123", 2, false, null);
        hostGameLobbyService.setGameResponseDTO(gameResponseDTO);
    }

    @Test
    public void testDeleteGame_EmitsSuccessState() {
        when(gameApiService.deleteGame(anyString())).thenReturn(Observable.just(gameResponseDTO));

        TestObserver<Constants.GAMES_REST_STATE> testObserver = hostGameLobbyService.deleteGame().test();
        testScheduler.triggerActions();
        testObserver.awaitDone(5, TimeUnit.SECONDS);
        testObserver.assertValue(state -> state.equals(GAMES_REST_STATE.SUCCESS));
        testObserver.assertComplete();
        verify(gameApiService).deleteGame(eq("game123"));
    }

    @Test
    public void testTryKickPlayer() {
        String playerId = "player456";
        when(memberApiService.deleteMember(anyString(), anyString())).thenReturn(Observable.just(mock(de.uniks.stp25.model.dto.rx.MemberResponseDTO.class)));

        hostGameLobbyService.tryKickPlayer(subscriber, playerId);

        verify(memberApiService).deleteMember(eq("game123"), eq(playerId));
    }

    @Test
    public void testGetGameResponseDTO_ReturnsCorrectInstance() {
        GameResponseDTO dto = hostGameLobbyService.getGameResponseDTO();

        assertNotNull(dto);
        assertEquals(gameResponseDTO, dto); // is set beforeEach
    }

    @Test
    public void testDeleteGame_EmitsErrorStateOnFailure() {
        RuntimeException error = new RuntimeException("Server error");
        when(gameApiService.deleteGame(anyString())).thenReturn(Observable.error(error));

        TestObserver<Constants.GAMES_REST_STATE> testObserver = hostGameLobbyService.deleteGame().test();
        testScheduler.triggerActions();
        testObserver.awaitDone(5, TimeUnit.SECONDS);
        testObserver.assertNoValues();// should have error
    }

    @Test
    void testStartGame() {

        when(gameApiService.updateGame(eq("game123"), any(UpdateGameDTO.class)))
                .thenReturn(Observable.just(gameResponseDTO));

        hostGameLobbyService.startGame().test().assertComplete(); // <-- Subscription

        ArgumentCaptor<UpdateGameDTO> dtoArgumentCaptor = ArgumentCaptor.forClass(UpdateGameDTO.class);
        verify(gameApiService).updateGame(eq("game123"), dtoArgumentCaptor.capture());

        UpdateGameDTO capturedDto = dtoArgumentCaptor.getValue();
        assertTrue(capturedDto.started());
    }

    @Test
    public void testTryKickPlayer_Error() {
        String playerId = "player456";
        when(memberApiService.deleteMember(anyString(), anyString()))
                .thenReturn(Observable.error(new RuntimeException("Kick failed!")));

        ByteArrayOutputStream outContent = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;
        System.setOut(new PrintStream(outContent));

        hostGameLobbyService.tryKickPlayer(subscriber, playerId);

        await().atMost(1, TimeUnit.SECONDS).untilAsserted(() -> {
            String output = outContent.toString();
            assertTrue(output.contains("Error while kicking player: Kick failed!"));
            assertTrue(output.contains("gameID:"));
            assertTrue(output.contains("playerID: " + playerId));
        });
        System.setOut(originalOut);
    }

}