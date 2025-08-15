package de.uniks.stp25.service;

import de.uniks.stp25.model.dto.rx.GameResponseDTO;
import de.uniks.stp25.model.dto.rx.MemberResponseDTO;
import de.uniks.stp25.model.dto.tx.CreateMemberDTO;
import de.uniks.stp25.network.REST.MemberApiService;
import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.observers.TestObserver;
import io.reactivex.rxjava3.plugins.RxJavaPlugins;
import io.reactivex.rxjava3.schedulers.TestScheduler;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.testfx.framework.junit5.ApplicationTest;
import retrofit2.HttpException;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.concurrent.TimeUnit;

import static de.uniks.stp25.util.Constants.GAME_JOIN_STATE;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class GameJoinServiceTest extends ApplicationTest {

    private MemberApiService memberApiService;
    private GameJoinService gameJoinService;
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
        RxJavaPlugins.setIoSchedulerHandler(null);
        RxJavaPlugins.setComputationSchedulerHandler(null);
        RxJavaPlugins.setNewThreadSchedulerHandler(null);
        if (testScheduler != null) {
            testScheduler.shutdown();
        }
    }

    @BeforeEach
    public void setUp() {
        memberApiService = mock(MemberApiService.class);
        gameJoinService = new GameJoinService(memberApiService);
    }

    @Test
    public void testTryJoinGame_SuccessfulJoinEmitsGameJoined() {
        String gameId = "game123";
        String password = "pw";
        GameResponseDTO game = new GameResponseDTO("created", "updated", gameId, "name", "owner", 1, false, null);
        MemberResponseDTO memberResponseDTO = mock(MemberResponseDTO.class);
        when(memberResponseDTO.gameId()).thenReturn(gameId);

        when(memberApiService.createMember(eq(gameId), any(CreateMemberDTO.class)))
                .thenReturn(Observable.just(memberResponseDTO));        // simulates successful password

        gameJoinService.setGame(game);

        TestObserver<GAME_JOIN_STATE> testObserver = gameJoinService.tryJoinGame(password).test();
        testScheduler.triggerActions();
        testObserver.awaitDone(5, TimeUnit.SECONDS);
        testObserver.assertValue(state -> state.equals(GAME_JOIN_STATE.GAME_JOINED));
    }

    @Test
    public void testSetAndGetGame() {
        GameResponseDTO game = new GameResponseDTO("created", "updated", "id", "name", "owner", 1, false, null);
        gameJoinService.setGame(game);
        assertEquals(game, gameJoinService.getGame());
    }

    @Test
    public void testTryJoinGame_CreatesNewSubjectEachCall() {
        GameResponseDTO game = new GameResponseDTO("created", "updated", "id", "name", "owner", 1, false, null);
        gameJoinService.setGame(game);

        when(memberApiService.createMember(anyString(), any(CreateMemberDTO.class)))
                .thenReturn(Observable.never());
        Observable<GAME_JOIN_STATE> subject1 = gameJoinService.tryJoinGame("pw1");
        testScheduler.triggerActions();
        Observable<GAME_JOIN_STATE> subject2 = gameJoinService.tryJoinGame("pw2");
        testScheduler.triggerActions();

        assertNotSame(subject1, subject2);
    }

    @SuppressWarnings("unused")
    @Test
    public void testTryJoinGame_ThrowsIfGameNotSet() {
        assertThrows(IllegalStateException.class, () -> gameJoinService.tryJoinGame("pw"));
    }

    @Test
    public void testTryJoinGame_EmitsCorrectStateOnHttpError() {
        int[] codes = {400, 401, 404, 409, 429, 999};
        GAME_JOIN_STATE[] expectedStates = {
                GAME_JOIN_STATE.VALIDATION_FAILED,
                GAME_JOIN_STATE.INVALID_PASSWORD,
                GAME_JOIN_STATE.GAME_NOT_FOUND,
                GAME_JOIN_STATE.USER_ALREADY_JOINED,
                GAME_JOIN_STATE.RATE_LIMIT_REACHED,
                GAME_JOIN_STATE.UNKNOWN_ERROR_CODE
        };

        GameResponseDTO game = new GameResponseDTO("created", "updated", "id", "name", "owner", 1, false, null);
        gameJoinService.setGame(game);

        for (int i = 0; i < codes.length; i++) {
            int code = codes[i];
            GAME_JOIN_STATE expected = expectedStates[i];

            HttpException httpException = mock(HttpException.class);
            when(httpException.code()).thenReturn(code);

            when(memberApiService.createMember(anyString(), any(CreateMemberDTO.class)))
                    .thenReturn(Observable.error(httpException));

            TestObserver<GAME_JOIN_STATE> testObserver = gameJoinService.tryJoinGame("pw").test();
            testScheduler.triggerActions();
            testObserver.awaitDone(5, TimeUnit.SECONDS);
            testObserver.assertValue(state -> state.equals(expected));
        }
    }

    @Test
    public void testTryJoinGame_EmitsClientErrorOnNonHttpException() {
        GameResponseDTO game = new GameResponseDTO("created", "updated", "id", "name", "owner", 1, false, null);
        gameJoinService.setGame(game);

        when(memberApiService.createMember(anyString(), any(CreateMemberDTO.class)))
                .thenReturn(Observable.error(new RuntimeException("Some error")));

        TestObserver<GAME_JOIN_STATE> testObserver = gameJoinService.tryJoinGame("pw").test();
        testScheduler.triggerActions();
        testObserver.awaitDone(5, TimeUnit.SECONDS);
        testObserver.assertValue(state -> state.equals(GAME_JOIN_STATE.CLIENT_ERROR));
    }

    @Test
    public void testTryJoinGame_Error() {
        String expectedGameId = "game123";
        String wrongGameId = "wrongGame456";
        String password = "pw";
        GameResponseDTO game = new GameResponseDTO("created", "updated", expectedGameId, "name", "owner", 1, false, null);
        MemberResponseDTO memberResponseDTO = mock(MemberResponseDTO.class);

        when(memberResponseDTO.gameId()).thenReturn(wrongGameId);

        when(memberApiService.createMember(eq(expectedGameId), any(CreateMemberDTO.class)))
                .thenReturn(Observable.just(memberResponseDTO));

        gameJoinService.setGame(game);

        ByteArrayOutputStream outContent = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;
        System.setOut(new PrintStream(outContent));

        try {
            TestObserver<GAME_JOIN_STATE> testObserver = gameJoinService.tryJoinGame(password).test();
            testScheduler.triggerActions();
            testObserver.awaitDone(5, TimeUnit.SECONDS);

            String output = outContent.toString();
            assertTrue(output.contains("Joined the wrong game. Expected: " + expectedGameId + " but got: " + wrongGameId));
        } finally {
            System.setOut(originalOut);
        }
    }
}