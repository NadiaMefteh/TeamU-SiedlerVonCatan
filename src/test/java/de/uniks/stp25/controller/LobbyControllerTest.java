package de.uniks.stp25.controller;

import de.uniks.stp25.App;
import de.uniks.stp25.ControllerTest;
import de.uniks.stp25.TestMusicService;
import de.uniks.stp25.controller.sub.*;
import de.uniks.stp25.model.User;
import de.uniks.stp25.model.dto.GameSettingsDTO;
import de.uniks.stp25.model.dto.rx.GameResponseDTO;
import de.uniks.stp25.model.dto.rx.GroupResponseDTO;
import de.uniks.stp25.model.dto.rx.UserResponseDTO;
import de.uniks.stp25.service.GameCreationService;
import de.uniks.stp25.service.GameJoinService;
import de.uniks.stp25.service.UserService;
import de.uniks.stp25.utils.TestSubscriber;
import io.reactivex.rxjava3.core.Observable;
import javafx.collections.ObservableList;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import org.fulib.fx.controller.Subscriber;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.testfx.api.FxToolkit;

import javax.inject.Provider;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.List;
import java.util.Map;

import static javafx.collections.FXCollections.observableArrayList;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.testfx.util.WaitForAsyncUtils.waitForFxEvents;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
public class LobbyControllerTest extends ControllerTest {

    @Mock
    App app;
    @Mock
    User user;
    @Mock
    UserService userService;
    @Mock
    GameCreationService gameCreationService;
    @Mock
    GameJoinService gameJoinService;
    @Mock
    Provider<GamesController> gamesControllerProvider;
    @Mock
    Provider<GameCreationController> gameCreationControllerProvider;
    @Mock
    Provider<GameJoinController> gameJoinControllerProvider;
    @Mock
    Provider<ChatSubComponent> chatSubComponentProvider;
    @Mock
    OnlineUsersController onlineUsersController;

    LobbyController lobbyController;
    MusicController musicController;
    GamesController gamesController;
    GameCreationController gameCreationController;
    GameJoinController gameJoinController;
    ChatSubComponent chatSubComponent;

    TestSubscriber subscriber;

    private AutoCloseable mocks;

    @Override
    public void start(Stage stage) throws Exception {
        super.start(stage);

        setup();
        testComponent.inject(this);
        app.start(stage);
        app.show(lobbyController);
    }

    @SuppressWarnings("unchecked")
    @BeforeEach
    public void setup() throws Exception {
        mocks = MockitoAnnotations.openMocks(this);
        subscriber = new TestSubscriber();

        lobbyController = new LobbyController(app, subscriber, onlineUsersController, chatSubComponentProvider, user, userService);

        musicController = spy(new MusicController());
        gamesController = spy(new GamesController(app, lobbyController));
        gameCreationController = spy(new GameCreationController(gameCreationService, app, subscriber));
        gameJoinController = spy(new GameJoinController(gameJoinService, app, subscriber, user));
        chatSubComponent = spy(new ChatSubComponent());

        lobbyController.app = app;
        lobbyController.subscriber = subscriber;
        lobbyController.musicController = musicController;
        lobbyController.onlineUsersController = onlineUsersController;
        lobbyController.chatSubComponentProvider = chatSubComponentProvider;
        lobbyController.GamesControllerProvider = gamesControllerProvider;
        lobbyController.gameCreationControllerProvider = gameCreationControllerProvider;
        lobbyController.user = user;
        lobbyController.gameJoinControllerProvider = gameJoinControllerProvider;
        lobbyController.userService = userService;

        gamesController.gamesListView = new ListView<>();
        gamesController.subscriber = subscriber;
        gameJoinController.gameNameLabel = new Label();
        gameCreationController.lobbyNameTextField = new TextField();
        chatSubComponent.subscriber = subscriber;
        chatSubComponent.messageBox = new ListView<>();
        musicController.musicService = new TestMusicService();

        interact(() -> {
            lobbyController.componentHBox = new HBox();
            lobbyController.rootStackPane = new StackPane();
            lobbyController.musicControllerBox = new HBox();
            gameJoinController.gameNameLabel = new Label();
            gameJoinController.cancelImageView = new ImageView();
            gameJoinController.passwordField = new javafx.scene.control.PasswordField();
            gameCreationController.lobbyNameTextField = new TextField();
            gameCreationController.gamePWTextField = new TextField();
            gameCreationController.createGameButton = new javafx.scene.control.Button();
            gameCreationController.cancelImageView = new ImageView();
            chatSubComponent.messageBox = new ListView<>();
            gamesController.filterTextField = new TextField();
        });

        when(gamesControllerProvider.get()).thenReturn(gamesController);
        when(gameCreationControllerProvider.get()).thenReturn(gameCreationController);
        when(gameJoinControllerProvider.get()).thenReturn(gameJoinController);
        when(chatSubComponentProvider.get()).thenReturn(chatSubComponent);

        doAnswer(invocation -> invocation.getArgument(0)).when(app).initAndRender(any(Node.class));
        doAnswer(invocation -> invocation.getArgument(0)).when(app).initAndRender(any(Node.class), any(Map.class));

        when(user.getUserID()).thenReturn("userId");
        when(userService.updateUser(anyString(), isNull(), eq("online"), isNull(), isNull()))
                .thenReturn(Observable.just(new UserResponseDTO(null, null, "userId", "TestUser", "online", null)));

        doNothing().when(chatSubComponent).loadMessages();
    }

    @AfterEach
    public void tearDown() throws Exception {
        FxToolkit.cleanupStages();
        subscriber.dispose();
        if (mocks != null) {
            mocks.close();
        }
    }

    @Test
    void testInit() {

        interact(() -> lobbyController.init());
        verify(userService, times(1)).updateUser("userId", null, "online", null, null);
    }


    @Test
    void testRemoveHookedInGameScreen_Error() {


        ByteArrayOutputStream outContent = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;
        System.setOut(new PrintStream(outContent));

        try {

            interact(() -> {
                lobbyController.componentHBox.getChildren().clear();
                lobbyController.componentHBox.getChildren().add(new VBox());
                lobbyController.componentHBox.getChildren().add(new VBox());
                lobbyController.componentHBox.getChildren().add(new VBox());
                lobbyController.componentHBox.getChildren().add(new VBox());
                assertEquals(4, lobbyController.componentHBox.getChildren().size());
            });


            interact(() -> lobbyController.hookInLobbyScreen());
            waitForFxEvents();


            String expectedOutput = "Expected 3 views in LobbyController but got 4 instead.";
            assertTrue(outContent.toString().contains(expectedOutput));

        } finally {
            System.setOut(originalOut);
        }
    }


    @Test
    void testDestroyIfController_dc() {

        ByteArrayOutputStream outContent = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;
        System.setOut(new PrintStream(outContent));

        Label unexpectedNode = new Label("Unexpected");

        interact(() -> {
            lobbyController.componentHBox.getChildren().clear();
            lobbyController.componentHBox.getChildren().add(unexpectedNode);
        });

        try {
            interact(() -> lobbyController.onDestroy());
            assertTrue(outContent.toString().contains("Expected a controller in LobbyController.destroyIfController() but got: Label"));
        } finally {
            System.setOut(originalOut);
        }
    }


    @Test
    void testDestroyIfController_GameCreation() {
        lobbyController.destroyIfController(gameCreationController);
        verify(gameCreationController).destroy();
        verify(app).destroy(gameCreationController);
    }

    @Test
    void testDestroyIfController_GameJoin() {
        lobbyController.destroyIfController(gameJoinController);
        verify(gameJoinController).destroy();
        verify(app).destroy(gameJoinController);
    }

    @Test
    void testDestroyIfController_Games() {
        //doReturn(new TextField()).when(gamesController.filterTextField);
        lobbyController.destroyIfController(gamesController);
        verify(gamesController).destroy();
        verify(app).destroy(gamesController);
    }

    @Test
    void testDestroyIfController_OnlineUsers() {
        lobbyController.destroyIfController(onlineUsersController);
        verify(onlineUsersController).destroy();
        verify(app).destroy(onlineUsersController);
    }

    @Test
    void testDestroyIfController_Chat() {
        lobbyController.chatSubComponent = chatSubComponent;

        lobbyController.destroyIfController(chatSubComponent);

        verify(chatSubComponent).onDestroy();
        verify(app).destroy(chatSubComponent);
    }

    @Test
    void testOpenChatWith() {

        lobbyController.onlineUsersController = new TestOnlineUsersController(/* dependencies */);
        interact(() -> lobbyController.render());
        waitForFxEvents();

        ChatSubComponent initialChatComponent = lobbyController.chatSubComponent;
        assertNotNull(initialChatComponent);

        UserResponseDTO testPartner = new UserResponseDTO(null, null, "partnerId", "TestPartner", "online", null);
        GroupResponseDTO testGroup = new GroupResponseDTO(null, null, "groupId123", "TestGroup", List.of("userId", "partnerId"));

        TestChatSubComponent newChatComponent = new TestChatSubComponent();
        when(chatSubComponentProvider.get()).thenReturn(newChatComponent);

        @SuppressWarnings("unchecked")
        ArgumentCaptor<Map<String, Object>> mapCaptor = ArgumentCaptor.forClass(Map.class);
        when(app.initAndRender(eq(newChatComponent), mapCaptor.capture())).thenReturn(newChatComponent);

        interact(() -> lobbyController.openChatWith(testPartner, testGroup));
        waitForFxEvents();

        assertTrue(newChatComponent.destroyed || !lobbyController.componentHBox.getChildren().contains(initialChatComponent));
        assertTrue(lobbyController.componentHBox.getChildren().contains(newChatComponent));
        assertSame(newChatComponent, lobbyController.chatSubComponent);

        Map<String, Object> capturedParams = mapCaptor.getValue();
        assertEquals("groups", capturedParams.get("namespace"));
        assertEquals("groupId123", capturedParams.get("parentID"));

        @SuppressWarnings("unchecked")
        List<UserResponseDTO> partners = (List<UserResponseDTO>) capturedParams.get("partners");
        assertNotNull(partners);
        assertEquals(1, partners.size());
        assertSame(testPartner, partners.getFirst());
    }

    @Test
    void testHookInGameCreationScreen() {
        GameSettingsDTO dummySettings = mock(GameSettingsDTO.class);

        GameResponseDTO game1 = new GameResponseDTO(
                "2025-07-01T12:00:00Z",
                "2025-07-01T12:00:00Z",
                "game1id",
                "Game One",
                "owner1",
                2,
                false,
                dummySettings
        );
        GameResponseDTO game2 = new GameResponseDTO(
                "2025-07-02T13:00:00Z",
                "2025-07-02T13:30:00Z",
                "game2id",
                "Game Two",
                "owner2",
                3,
                true,
                dummySettings
        );

        ObservableList<GameResponseDTO> gameList = observableArrayList(game1, game2);

        TestGameCreationController testGameCreationController = new TestGameCreationController(
                gameCreationService, app, subscriber
        );

        when(gameCreationControllerProvider.get()).thenReturn(testGameCreationController);
        when(app.initAndRender(testGameCreationController)).thenReturn(testGameCreationController);

        lobbyController.componentHBox = new HBox();

        LobbyController spyLobby = Mockito.spy(lobbyController);
        spyLobby.gameCreationControllerProvider = gameCreationControllerProvider;
        spyLobby.app = app;

        interact(() -> spyLobby.hookInGameCreationScreen(gameList));
        waitForFxEvents();

        verify(spyLobby).removeHookedInGameScreen();

        assertSame(spyLobby, testGameCreationController.receivedLobbyController);
        assertNotNull(testGameCreationController.receivedGameList);
        assertEquals(2, testGameCreationController.receivedGameList.size());
        assertNotSame(gameList, testGameCreationController.receivedGameList);

        assertSame(testGameCreationController, spyLobby.componentHBox.getChildren().getFirst());
    }


    public static class TestChatSubComponent extends ChatSubComponent {
        public boolean destroyed = false;

        @Override
        public void onDestroy() {
            destroyed = true;
            super.onDestroy();
        }
    }

    public static class TestOnlineUsersController extends OnlineUsersController {
        public boolean destroyCalled = false;

        public TestOnlineUsersController() {
            super();
        }

        @Override
        public void destroy() {
            destroyCalled = true;
            super.destroy();
        }
    }

    public static class TestGameCreationController extends GameCreationController {
        public boolean destroyCalled = false;
        public LobbyController receivedLobbyController;
        public List<GameResponseDTO> receivedGameList;

        public TestGameCreationController(GameCreationService s, App a, Subscriber sub) {
            super(s, a, sub);
            this.lobbyNameTextField = new TextField();
            this.gamePWTextField = new TextField();
            this.cancelImageView = new ImageView();
            this.createGameButton = new Button();
        }

        @Override
        public void destroy() {
            destroyCalled = true;
        }

        @Override
        public void setLobbyController(LobbyController l) {
            this.receivedLobbyController = l;
        }

        @Override
        public void setGamesList(List<GameResponseDTO> l) {
            super.setGamesList(l);
            this.receivedGameList = l;
        }
    }
}