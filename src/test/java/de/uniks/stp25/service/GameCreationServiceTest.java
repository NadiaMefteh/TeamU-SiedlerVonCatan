package de.uniks.stp25.service;

import de.uniks.stp25.model.GameSettings;
import de.uniks.stp25.model.dto.rx.GameResponseDTO;
import de.uniks.stp25.model.dto.tx.CreateGameDTO;
import de.uniks.stp25.network.REST.GameApiService;
import de.uniks.stp25.util.Constants;
import de.uniks.stp25.util.Constants.GAME_STATE;
import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.observers.TestObserver;
import io.reactivex.rxjava3.plugins.RxJavaPlugins;
import io.reactivex.rxjava3.schedulers.TestScheduler;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.testfx.framework.junit5.ApplicationTest;
import retrofit2.HttpException;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class GameCreationServiceTest extends ApplicationTest {

    private GameApiService gameApiService;
    private GameCreationService gameCreationService;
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
        gameApiService = mock(GameApiService.class);
        GameSettings gameSettings = mock(GameSettings.class);
        gameCreationService = new GameCreationService(gameApiService, gameSettings);
    }


    @Test
    public void testTryCreateGame_SuccessfulCreation() {
        String gameName = "UniqueGame";

        String password = "StrongPass123!";
        GameResponseDTO responseDTO = new GameResponseDTO("2025-05-28T13:28:10.753Z", "2025-05-28T13:28:10.753Z", "id1", gameName, "owner", 1, false, null);

        when(gameApiService.createGame(any(CreateGameDTO.class)))
                .thenReturn(Observable.just(responseDTO));

        gameCreationService.setGameList(new ArrayList<>());

        TestObserver<Constants.GAME_STATE> testObserver = gameCreationService.tryCreateGame(gameName, password).test();
        testScheduler.triggerActions();
        testObserver.awaitDone(5, TimeUnit.SECONDS);
        testObserver.assertValue(state -> state.equals(Constants.GAME_STATE.GAME_CREATED));
    }


    @Test
    public void testTryCreateGame_InvalidPassword() {
        String gameName = "UniqueGame";
        String password = "zuKurz";
        GameResponseDTO responseDTO = new GameResponseDTO("2025-05-28T13:28:10.753Z", "2025-05-28T13:28:10.753Z", "id1", gameName, "owner", 1, false, null);

        when(gameApiService.createGame(any(CreateGameDTO.class)))
                .thenReturn(Observable.just(responseDTO));

        gameCreationService.setGameList(new ArrayList<>());

        TestObserver<Constants.GAME_STATE> testObserver = gameCreationService.tryCreateGame(gameName, password).test();
        testScheduler.triggerActions();
        testObserver.awaitDone(5, TimeUnit.SECONDS);
        testObserver.assertValue(state -> state.equals(GAME_STATE.INVALID_PASSWORD));

        testObserver = gameCreationService.tryCreateGame(gameName, "   ").test();
        testScheduler.triggerActions();
        testObserver.awaitDone(5, TimeUnit.SECONDS);
        testObserver.assertValue(state -> state.equals(GAME_STATE.INVALID_PASSWORD));
    }

    @Test
    public void testGetGame_ReturnsCreatedGame() {
        String gameName = "GameX";
        String password = "StrongPass123!";
        GameResponseDTO responseDTO = new GameResponseDTO("2025-05-28T13:28:10.753Z", "2025-05-28T13:28:10.753Z", "id2", gameName, "owner", 1, false, null);

        when(gameApiService.createGame(any(CreateGameDTO.class)))
                .thenReturn(Observable.just(responseDTO));

        gameCreationService.setGameList(new ArrayList<>());

        TestObserver<Constants.GAME_STATE> testObserver = gameCreationService.tryCreateGame(gameName, password).test();
        testScheduler.triggerActions();
        testObserver.awaitDone(5, TimeUnit.SECONDS);
        testObserver.assertValue(state -> state.equals(GAME_STATE.GAME_CREATED));
        GameResponseDTO dto = gameCreationService.getGame();
        assertNotNull(dto);
        assertEquals(gameName, dto.name());
    }

    @Test
    public void testTryCreateGame_InvalidOrDuplicateGameName() {
        gameCreationService.setGameList(new ArrayList<>());

        TestObserver<Constants.GAME_STATE> testObserver = gameCreationService.tryCreateGame("   ", "StrongPass123!").test();
        testScheduler.triggerActions();
        testObserver.awaitDone(5, TimeUnit.SECONDS);
        testObserver.assertValue(state -> state.equals(GAME_STATE.INVALID_GAMENAME));

        // Test duplicate name
        String duplicateName = "ExistingGame";
        List<GameResponseDTO> games = new ArrayList<>();
        games.add(new GameResponseDTO("2025-05-28T13:28:10.753Z", "2025-05-28T13:28:10.753Z", "id4", duplicateName, "owner", 1, false, null));
        gameCreationService.setGameList(games);

        testObserver = gameCreationService.tryCreateGame(duplicateName, "StrongPass123!").test();
        testScheduler.triggerActions();
        testObserver.awaitDone(5, TimeUnit.SECONDS);
        testObserver.assertValue(state -> state.equals(GAME_STATE.INVALID_GAMENAME));
    }

    @Test
    public void testGetGame_ThrowsIfNotSet() {
        assertThrows(RuntimeException.class, () -> gameCreationService.getGame());
    }

    @Test
    public void testTryCreateGame_EmitsClientErrorOnNonHttpException() {
        String gameName = "ErrorGame";
        String password = "StrongPass123!";

        when(gameApiService.createGame(any(CreateGameDTO.class)))
                .thenReturn(Observable.error(new RuntimeException("Some client error")));

        gameCreationService.setGameList(new ArrayList<>());

        TestObserver<Constants.GAME_STATE> testObserver = gameCreationService.tryCreateGame(gameName, password).test();
        testScheduler.triggerActions();
        testObserver.awaitDone(5, TimeUnit.SECONDS);
        testObserver.assertValue(state -> state.equals(GAME_STATE.CLIENT_ERROR));
    }

    @Test
    public void testTryCreateGame_EmitsCorrectGameStateForHttpErrors() {
        String gameName = "HttpErrorGame";
        String password = "StrongPass123!";

        int[] codes = {400, 401, 403, 404, 429, 999};
        GAME_STATE[] expectedStates = {
                GAME_STATE.VALIDATION_FAILED,
                GAME_STATE.TOKEN_FAILURE,
                GAME_STATE.NO_PERMISSION_TO_DELETE_GAME,
                GAME_STATE.GAME_NOT_FOUND,
                GAME_STATE.RATE_LIMIT_REACHED,
                GAME_STATE.UNKNOWN_ERROR_CODE
        };

        for (int i = 0; i < codes.length; i++) {
            int code = codes[i];
            GAME_STATE expected = expectedStates[i];

            HttpException httpException = mock(HttpException.class);
            when(httpException.code()).thenReturn(code);

            when(gameApiService.createGame(any(CreateGameDTO.class)))
                    .thenReturn(Observable.error(httpException));

            gameCreationService.setGameList(new ArrayList<>());

            TestObserver<Constants.GAME_STATE> testObserver = gameCreationService.tryCreateGame(gameName + code, password).test();
            testScheduler.triggerActions();
            testObserver.awaitDone(5, TimeUnit.SECONDS);
            testObserver.assertValue(state -> state.equals(expected));
        }
    }

    @Test
    public void testTryCreateGame_MultipleConsecutiveCreations() {
        List<GameResponseDTO> gameList = new ArrayList<>();
        gameCreationService.setGameList(gameList);

        String[] names = {"GameA", "GameB", "GameC"};
        String[] passwords = {"PasswordA1!", "PasswordB2@", "PasswordC3#"};

        for (int i = 0; i < names.length; i++) {
            String name = names[i];
            String pw = passwords[i];
            GameResponseDTO responseDTO = new GameResponseDTO("2025-05-28T13:28:10.753Z", "2025-05-28T13:28:10.753Z", "id" + i, name, "owner", 1, false, null);

            when(gameApiService.createGame(any(CreateGameDTO.class)))
                    .thenReturn(Observable.just(responseDTO));

            TestObserver<Constants.GAME_STATE> testObserver = gameCreationService.tryCreateGame(name, pw).test();
            testScheduler.triggerActions();
            testObserver.awaitDone(5, TimeUnit.SECONDS);
            testObserver.assertValue(state -> state.equals(GAME_STATE.GAME_CREATED));
            GameResponseDTO dto = gameCreationService.getGame();
            assertEquals(name, dto.name());
        }
    }

    @Test
    public void testTryCreateGame_NullGameListHandling() throws Exception {
        String gameName = "NullListGame";
        String password = "StrongPass123!";

        Field field = GameCreationService.class.getDeclaredField("gameList");
        field.setAccessible(true);
        field.set(gameCreationService, null);

        GameResponseDTO responseDTO = new GameResponseDTO("2025-05-28T13:28:10.753Z", "2025-05-28T13:28:10.753Z", "idNull", gameName, "owner", 1, false, null);
        when(gameApiService.createGame(any(CreateGameDTO.class)))
                .thenReturn(Observable.just(responseDTO));

        TestObserver<Constants.GAME_STATE> testObserver = gameCreationService.tryCreateGame(gameName, password).test();
        testScheduler.triggerActions();
        testObserver.awaitDone(5, TimeUnit.SECONDS);
        testObserver.assertValue(state -> state.equals(GAME_STATE.GAME_CREATED));
    }
}