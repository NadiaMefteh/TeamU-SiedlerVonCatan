package de.uniks.stp25.controller.sub;

import de.uniks.stp25.App;
import de.uniks.stp25.controller.LobbyController;
import de.uniks.stp25.model.Sprite;
import de.uniks.stp25.model.User;
import de.uniks.stp25.model.dto.rx.GroupResponseDTO;
import de.uniks.stp25.model.dto.rx.MessageResponseDTO;
import de.uniks.stp25.model.dto.rx.UserResponseDTO;
import de.uniks.stp25.network.REST.UserApiService;
import de.uniks.stp25.network.ws.Event;
import de.uniks.stp25.network.ws.EventListener;
import de.uniks.stp25.service.ChatService;
import de.uniks.stp25.service.HttpExceptionService;
import de.uniks.stp25.service.TokenStorage;
import de.uniks.stp25.service.UserService;
import de.uniks.stp25.util.ImageCache;
import de.uniks.stp25.util.NotificationHelper;
import jakarta.inject.Inject;
import javafx.application.Platform;
import javafx.beans.value.ChangeListener;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.image.ImageView;
import javafx.scene.layout.VBox;
import org.fulib.fx.annotation.controller.Component;
import org.fulib.fx.annotation.event.OnDestroy;
import org.fulib.fx.annotation.event.OnRender;
import org.fulib.fx.annotation.param.Param;
import org.fulib.fx.constructs.listview.ComponentListCell;
import org.fulib.fx.controller.Subscriber;
import retrofit2.HttpException;

import javax.inject.Provider;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static de.uniks.stp25.util.Constants.*;

@Component(view = "Users.fxml")
public class OnlineUsersController extends VBox {

    @FXML
    public ListView<UserResponseDTO> usersListView;
    @FXML
    public TextField filterTextField;
    @FXML
    ImageView sortModeImg;

    @Inject
    App app;
    @Inject
    Provider<SingleUserController> singleUserProvider;
    @Inject
    public UserApiService userApiService;
    @Inject
    public Subscriber subscriber;
    @Inject
    EventListener eventListener;
    @Inject
    UserService userService;
    @Inject
    TokenStorage tokenStorage;
    @Inject
    User currentUser;
    @Inject
    ChatService chatService;
    @Inject
    NotificationHelper notificationHelper;
    @Inject
    HttpExceptionService httpExceptionService;

    @Param("lobby")
    LobbyController lobbyController;
    @Param("currentChat")
    ChatSubComponent currentChat;

    private final ObservableList<UserResponseDTO> onlineUsers = FXCollections.observableArrayList();
    private final ObservableList<UserResponseDTO> onlineUsersShown = FXCollections.observableArrayList();
    private final HashMap<String, GroupResponseDTO> groupMap = new HashMap<>();
    private final HashMap<String, Boolean> notificationMap = new HashMap<>();
    private boolean sortAscending = true;
    private final ChangeListener<String> filterChangeListener = (observable, oldValue, newValue) -> {
        if (newValue == null || newValue.isEmpty()) {
            onlineUsersShown.clear();
            onlineUsersShown.addAll(onlineUsers);
        } else {
            onlineUsersShown.clear();
            for (UserResponseDTO user : onlineUsers) {
                if (user.name().toLowerCase().contains(newValue.toLowerCase().trim())) {
                    onlineUsersShown.add(user);
                } else {
                    onlineUsersShown.removeIf(user1 -> user1.name().equalsIgnoreCase(user.name()));
                }
            }
        }
    };

    @Inject
    public OnlineUsersController() {
    }

    @OnRender
    public void render() {
        setupListView();
        loadUsersFromRest();
        subscribeToWebSocketEvents();
        createFilter();
    }

    private void setupListView() {
        usersListView.setItems(onlineUsersShown);
        usersListView.setCellFactory(listView -> new ComponentListCell<>(app, singleUserProvider, Map.of("lobby", lobbyController, "groupMap", groupMap, "notificationMap", notificationMap)));
    }

    public void loadUsersFromRest() {
        subscriber.subscribe(userApiService.getUsers(null, ONLINE),
                userResponseDTOS -> {
                    for (UserResponseDTO user : userResponseDTOS) {
                        if (!user._id().equals(currentUser.getUserID())) {
                            if (!groupMap.containsKey(user._id())) {
                                getGroup(user);
                            }
                            if (!notificationMap.containsKey(user._id())) {
                                notificationMap.put(user._id(), false);
                            }
                        }
                    }
                },
                e -> System.err.println("REST Error: " + e.getMessage()));
    }

    private void subscribeToWebSocketEvents() {
        subscriber.subscribe(eventListener.listen(USERS + ".*." + UPDATED, UserResponseDTO.class),
                this::handleUserEvent);
    }

    public void handleUserEvent(Event<UserResponseDTO> event) {
        UserResponseDTO user = event.data();

        if (user.status().equals(ONLINE)) {
            updateOrAddUser(user);
        } else if (user.status().equals(OFFLINE)) {
            removeUser(user);
        }
    }

    private void updateOrAddUser(UserResponseDTO user) {
        onlineUsers.removeIf(oldUser -> oldUser._id().equals(user._id()));
        onlineUsersShown.removeIf(oldUser -> oldUser._id().equals(user._id()));
        if (groupMap.get(user._id()) == null) {
            getGroup(user);
        } else {
            onlineUsers.add(user);
            if (user.name().toLowerCase().contains(filterTextField.getText().toLowerCase().trim())) {
                onlineUsersShown.add(user);
                sortList();
            }
        }
        notificationMap.putIfAbsent(user._id(), false);
    }

    private void removeUser(UserResponseDTO user) {
        onlineUsers.removeIf(oldUser -> oldUser._id().equals(user._id()));
        onlineUsersShown.removeIf(oldUser -> oldUser._id().equals(user._id()));
        groupMap.remove(user._id());
    }

    @OnDestroy
    public void destroy() {
        usersListView.getItems().clear();
        subscriber.dispose();
        filterTextField.textProperty().removeListener(filterChangeListener);
    }

    public void logoutHandler() {
        subscriber.subscribe(userService.updateUser(currentUser.getUserID(), null, OFFLINE, null, null),
                user -> {
                    System.out.println("User is now offline: " + user.name());
                    if (!currentUser.isAutologin()) {
                        subscriber.subscribe(userService.logout());
                    }
                    app.show("/login", Map.of("logout", true));
                },
                throwable -> {
                    System.err.println("Error while setting the status: " + throwable.getMessage());
                    if (throwable instanceof HttpException httpException) {
                        httpExceptionService.handleHttpException(httpException.code(), notificationHelper);
                    }
                    app.show("/login", Map.of("logout", true));
                }
        );
    }

    public void switchSortMode() {
        sortAscending = !sortAscending;
        if (sortAscending) {
            sortModeImg.setImage(ImageCache.get(Sprite.arrow_down));
        } else {
            sortModeImg.setImage(ImageCache.get(Sprite.arrow_up));
        }
        sortList();
    }

    private void createFilter() {
        filterTextField.textProperty().addListener(filterChangeListener);
    }

    private void getGroup(UserResponseDTO user) {
        subscriber.subscribe(chatService.getGroup(List.of(currentUser.getUserID(), user._id())),
                groupResponseDTOS -> {
                    groupMap.put(user._id(), groupResponseDTOS.getFirst());
                    onlineUsers.add(user);
                    if (user.name().toLowerCase().contains(filterTextField.getText().toLowerCase().trim()) || filterTextField.getText().isEmpty()) {
                        onlineUsersShown.add(user);
                    }
                    sortList();
                    createMessageWS(groupResponseDTOS.getFirst()._id(), user);
                },
                throwable -> {
                    System.err.println("Failed to fetch group: " + throwable.getMessage());
                    createGroup(user);
                }
        );
    }

    private void createGroup(UserResponseDTO user) {
        subscriber.subscribe(chatService.createGroup(null, List.of(currentUser.getUserID(), user._id())),
                groupResponseDTO -> {
                    groupMap.put(user._id(), groupResponseDTO);
                    onlineUsers.add(user);
                    if (user.name().toLowerCase().contains(filterTextField.getText().toLowerCase().trim()) || filterTextField.getText().isEmpty()) {
                        onlineUsersShown.add(user);
                    }
                    sortList();
                    createMessageWS(groupResponseDTO._id(), user);
                },
                throwable -> System.err.println("Failed to create group: " + throwable.getMessage()));
    }

    private void createMessageWS(String groupId, UserResponseDTO user) {
        subscriber.subscribe(eventListener.listen(GROUPS + "." + groupId + "." + MESSAGES + ".*." + CREATED, MessageResponseDTO.class),
                event -> {
                    if (event.data().sender().equals(user._id())) {
                        Platform.runLater(() -> {
                            notificationMap.put(user._id(), true);
                            usersListView.refresh();
                            notificationHelper.showCustomInfo("New Message", user.name() + ": " + event.data().body());

                            System.out.println(currentChat.getChatID());
                            if (currentChat.getChatID() != null && currentChat.getChatID().equals(groupId)) {
                                currentChat.addMessage(event.data());
                            }
                        });
                    }
                });
    }

    private void sortList() {
        if (sortAscending) {
            onlineUsersShown.sort((user1, user2) -> user1.name().compareToIgnoreCase(user2.name()));
        } else {
            onlineUsersShown.sort((user1, user2) -> user2.name().compareToIgnoreCase(user1.name()));
        }
    }

    public void setEventListener(EventListener eventListener) {
        this.eventListener = eventListener;
    }

    public void setSubscriber(Subscriber subscriber) {
        this.subscriber = subscriber;
    }

    public void setApp(App app) {
        this.app = app;
    }

    public void setUserService(UserService userService) {
        this.userService = userService;
    }

    public void setTokenStorage(TokenStorage tokenStorage) {
        this.tokenStorage = tokenStorage;
    }

}
