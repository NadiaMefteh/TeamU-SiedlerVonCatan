package de.uniks.stp25.controller.sub;

import de.uniks.stp25.App;
import de.uniks.stp25.ControllerTest;
import de.uniks.stp25.controller.LobbyController;
import de.uniks.stp25.model.User;
import de.uniks.stp25.model.dto.rx.GroupResponseDTO;
import de.uniks.stp25.model.dto.rx.MessageResponseDTO;
import de.uniks.stp25.model.dto.rx.UserResponseDTO;
import de.uniks.stp25.network.REST.UserApiService;
import de.uniks.stp25.network.ws.Event;
import de.uniks.stp25.network.ws.EventListener;
import de.uniks.stp25.service.ChatService;
import de.uniks.stp25.service.HttpExceptionService;
import de.uniks.stp25.service.UserService;
import de.uniks.stp25.util.NotificationHelper;
import de.uniks.stp25.utils.TestSubscriber;
import io.reactivex.rxjava3.core.Observable;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.image.ImageView;
import javafx.stage.Stage;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.Spy;
import org.testfx.util.WaitForAsyncUtils;

import javax.inject.Provider;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

public class OnlineUsersControllerTest extends ControllerTest {
    @Spy
    App app;
    @Mock
    Provider<SingleUserController> singleUserProvider;
    @Mock
    UserApiService userApiService;
    @Mock
    EventListener eventListener;
    @Mock
    UserService userService;
    @Mock
    User currentUser;
    @Mock
    ChatService chatService;
    @Mock
    NotificationHelper notificationHelper;
    @Mock
    HttpExceptionService httpExceptionService;
    @Mock
    LobbyController lobbyController;
    @Mock
    ChatSubComponent currentChat;
    OnlineUsersController onlineUsersController;

    @Override
    public void start(Stage stage) throws Exception {
        super.start(stage);
        testComponent.inject(this);
        onlineUsersController = new OnlineUsersController();
        onlineUsersController.app = app;
        onlineUsersController.singleUserProvider = singleUserProvider;
        onlineUsersController.userApiService = userApiService;
        onlineUsersController.subscriber = new TestSubscriber();
        onlineUsersController.eventListener = eventListener;
        onlineUsersController.userService = userService;
        onlineUsersController.currentUser = currentUser;
        onlineUsersController.chatService = chatService;
        onlineUsersController.notificationHelper = notificationHelper;
        onlineUsersController.httpExceptionService = httpExceptionService;
        onlineUsersController.usersListView = new ListView<>();
        onlineUsersController.filterTextField = new TextField();
        onlineUsersController.sortModeImg = new ImageView();
        when(singleUserProvider.get()).thenAnswer(invocation -> {
            SingleUserController cellController = new SingleUserController();
            cellController.subscriber = new TestSubscriber();
            return cellController;
        });
        app.start(stage);
        stage.requestFocus();
    }

    @Test
    public void testUserGoesOfflineViaWebSocket() {
        // Testet, ob ein Nutzer korrekt aus der Liste entfernt wird, wenn er offline geht.

        when(currentUser.getUserID()).thenReturn("myUserId");
        UserResponseDTO alice = new UserResponseDTO(null, null, "aliceId", "Alice", "online", null);
        when(userApiService.getUsers(null, "online")).thenReturn(Observable.just(List.of(alice)));
        when(eventListener.listen(anyString(), any())).thenReturn(Observable.empty());
        when(chatService.getGroup(anyList())).thenReturn(Observable.just(List.of(new GroupResponseDTO(null, null, "groupId", "group", null))));
        interact(() -> app.show(onlineUsersController, Map.of(
                "lobby", lobbyController,
                "currentChat", currentChat
        )));
        WaitForAsyncUtils.waitForFxEvents();
        assertEquals(1, onlineUsersController.usersListView.getItems().size());
        UserResponseDTO aliceOffline = new UserResponseDTO(null, null, "aliceId", "Alice", "offline", null);
        Event<UserResponseDTO> offlineEvent = new Event<>("users.aliceId.updated", aliceOffline);
        interact(() -> onlineUsersController.handleUserEvent(offlineEvent));
        WaitForAsyncUtils.waitForFxEvents();
        assertEquals(0, onlineUsersController.usersListView.getItems().size());
    }

    @Test
    public void testRenderLoadsAndDisplaysOnlineUsers() {
        // Testet, ob die Online-Nutzer beim Rendern korrekt geladen und angezeigt werden.

        UserResponseDTO userAlice = new UserResponseDTO(null, null, "aliceId", "Alice", "online", null);
        UserResponseDTO userBob = new UserResponseDTO(null, null, "bobId", "Bob", "online", null);
        List<UserResponseDTO> onlineUsersList = List.of(userAlice, userBob);
        when(currentUser.getUserID()).thenReturn("myUserId");
        when(userApiService.getUsers(null, "online")).thenReturn(Observable.just(onlineUsersList));
        when(chatService.getGroup(anyList())).thenReturn(Observable.just(List.of(new GroupResponseDTO(null, null, "groupId", "group", null))));
        when(eventListener.listen(anyString(), any())).thenReturn(Observable.empty());
        SingleUserController dummyCellController = new SingleUserController();
        dummyCellController.subscriber = new TestSubscriber();
        when(singleUserProvider.get()).thenReturn(dummyCellController);
        interact(() -> app.show(onlineUsersController, Map.of(
                "lobby", lobbyController,
                "currentChat", currentChat
        )));
        WaitForAsyncUtils.waitForFxEvents();
        verify(userApiService).getUsers(null, "online");
        verify(chatService, times(2)).getGroup(anyList());
        assertEquals(2, onlineUsersController.usersListView.getItems().size());
        assertTrue(onlineUsersController.usersListView.getItems().stream().anyMatch(u -> u.name().equals("Alice")));
        assertTrue(onlineUsersController.usersListView.getItems().stream().anyMatch(u -> u.name().equals("Bob")));
    }

    @Test
    public void testUserBecomesOnlineViaWebSocket() {
        // Testet, ob ein neuer Online-Nutzer korrekt über WebSocket hinzugefügt wird.

        when(currentUser.getUserID()).thenReturn("myUserId");
        when(userApiService.getUsers(null, "online")).thenReturn(Observable.just(List.of()));
        when(eventListener.listen(anyString(), eq(UserResponseDTO.class)))
                .thenReturn(Observable.never());
        when(eventListener.listen(startsWith("groups."), eq(MessageResponseDTO.class)))
                .thenReturn(Observable.never());
        GroupResponseDTO group = new GroupResponseDTO(null, null, "groupId", "TestGroup", null);
        when(chatService.getGroup(anyList())).thenReturn(Observable.just(List.of(group)));
        SingleUserController dummyCell = new SingleUserController();
        dummyCell.subscriber = new TestSubscriber();
        when(singleUserProvider.get()).thenReturn(dummyCell);
        interact(() -> app.show(onlineUsersController, Map.of(
                "lobby", lobbyController,
                "currentChat", currentChat
        )));
        WaitForAsyncUtils.waitForFxEvents();
        UserResponseDTO alice = new UserResponseDTO(null, null, "aliceId", "Alice", "online", null);
        Event<UserResponseDTO> event = new Event<>("users.updated", alice);
        onlineUsersController.handleUserEvent(event);
        WaitForAsyncUtils.waitForFxEvents();
        assertEquals(1, onlineUsersController.usersListView.getItems().size());
        assertEquals("Alice", onlineUsersController.usersListView.getItems().getFirst().name());
    }

    @Test
    public void testFilterUsersByName() {
        // Testet die Filterfunktion für Online-Nutzernamen in der Liste.

        UserResponseDTO userAlice = new UserResponseDTO(null, null, "aliceId", "Alice", "online", null);
        UserResponseDTO userBob = new UserResponseDTO(null, null, "bobId", "Bob", "online", null);
        List<UserResponseDTO> users = List.of(userAlice, userBob);
        when(currentUser.getUserID()).thenReturn("myUserId");
        when(userApiService.getUsers(null, "online")).thenReturn(Observable.just(users));
        when(chatService.getGroup(anyList())).thenReturn(Observable.just(List.of(new GroupResponseDTO(null, null, "groupId", "group", null))));
        when(eventListener.listen(anyString(), any())).thenReturn(Observable.empty());
        SingleUserController dummyCell = new SingleUserController();
        dummyCell.subscriber = new TestSubscriber();
        when(singleUserProvider.get()).thenReturn(dummyCell);
        interact(() -> app.show(onlineUsersController, Map.of(
                "lobby", lobbyController,
                "currentChat", currentChat
        )));
        WaitForAsyncUtils.waitForFxEvents();
        assertEquals(2, onlineUsersController.usersListView.getItems().size());
        interact(() -> onlineUsersController.filterTextField.setText("bob"));
        WaitForAsyncUtils.waitForFxEvents();
        assertEquals(1, onlineUsersController.usersListView.getItems().size());
        assertEquals("Bob", onlineUsersController.usersListView.getItems().getFirst().name());
    }

    @Test
    public void testUserDoesNotDuplicateOnRepeatedWebSocketEvent() {
        // Testet, ob Nutzer nicht doppelt erscheinen, wenn das gleiche Event mehrfach empfangen wird.

        when(currentUser.getUserID()).thenReturn("myUserId");
        when(userApiService.getUsers(null, "online")).thenReturn(Observable.just(List.of()));
        when(eventListener.listen(anyString(), eq(UserResponseDTO.class)))
                .thenReturn(Observable.never());
        when(eventListener.listen(startsWith("groups."), eq(MessageResponseDTO.class)))
                .thenReturn(Observable.never());
        when(chatService.getGroup(anyList()))
                .thenReturn(Observable.just(List.of(new GroupResponseDTO(null, null, "groupId", "Group", null))));
        SingleUserController dummyCell = new SingleUserController();
        dummyCell.subscriber = new TestSubscriber();
        when(singleUserProvider.get()).thenReturn(dummyCell);
        interact(() -> app.show(onlineUsersController, Map.of(
                "lobby", lobbyController,
                "currentChat", currentChat
        )));
        WaitForAsyncUtils.waitForFxEvents();
        UserResponseDTO alice = new UserResponseDTO(null, null, "aliceId", "Alice", "online", null);
        Event<UserResponseDTO> event = new Event<>("users.updated", alice);
        interact(() -> {
            onlineUsersController.handleUserEvent(event);
            onlineUsersController.handleUserEvent(event);
        });
        WaitForAsyncUtils.waitForFxEvents();
        assertEquals(1, onlineUsersController.usersListView.getItems().size());
        assertEquals("Alice", onlineUsersController.usersListView.getItems().getFirst().name());
    }
}