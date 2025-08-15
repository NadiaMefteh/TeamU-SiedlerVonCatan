package de.uniks.stp25.controller;

import de.uniks.stp25.App;
import de.uniks.stp25.Main;
import de.uniks.stp25.controller.sub.*;
import de.uniks.stp25.model.User;
import de.uniks.stp25.model.dto.rx.GameResponseDTO;
import de.uniks.stp25.model.dto.rx.GroupResponseDTO;
import de.uniks.stp25.model.dto.rx.UserResponseDTO;
import de.uniks.stp25.service.UserService;
import jakarta.inject.Inject;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.image.Image;
import javafx.scene.layout.*;
import org.fulib.fx.annotation.controller.Controller;
import org.fulib.fx.annotation.controller.Title;
import org.fulib.fx.annotation.event.OnDestroy;
import org.fulib.fx.annotation.event.OnInit;
import org.fulib.fx.annotation.event.OnRender;
import org.fulib.fx.controller.Subscriber;

import javax.inject.Provider;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import static de.uniks.stp25.util.Constants.GROUPS;
import static de.uniks.stp25.util.Constants.ONLINE;

@Title("Lobby")
@Controller
public class LobbyController extends BaseController {

    @FXML
    public HBox componentHBox;
    @FXML
    public StackPane rootStackPane;
    @FXML
    public HBox musicControllerBox;

    @Inject
    OnlineUsersController onlineUsersController;
    @Inject
    Provider<ChatSubComponent> chatSubComponentProvider;
    @Inject
    Provider<GamesController> GamesControllerProvider;
    @Inject
    Provider<GameCreationController> gameCreationControllerProvider;
    @Inject
    User user;
    @Inject
    Provider<GameJoinController> gameJoinControllerProvider;
    @Inject
    UserService userService;
    @Inject
    MusicController musicController;

    ChatSubComponent chatSubComponent;

    @Inject
    public LobbyController(App app, Subscriber subscriber, OnlineUsersController onlineUsersController,
                           Provider<ChatSubComponent> chatSubComponentProvider, User user, UserService userService) {
        super(app, subscriber);
        this.onlineUsersController = onlineUsersController;
        this.user = user;
        this.chatSubComponentProvider = chatSubComponentProvider;
        this.userService = userService;
    }

    @OnInit
    public void init() {
        subscriber.subscribe(userService.updateUser(user.getUserID(), null, ONLINE, null, null),
                user -> System.out.println("User is now online: " + user.name()),
                throwable -> System.err.println("Error while setting the status: " + throwable.getMessage())
        );
    }

    @OnRender
    public void render() {
        setBackground();
        chatSubComponent = app.initAndRender(chatSubComponentProvider.get());
        musicControllerBox.getChildren().add(app.initAndRender(musicController));
        componentHBox.getChildren().add(app.initAndRender(GamesControllerProvider.get(), Map.of("lobbyController", this)));
        componentHBox.getChildren().add(app.initAndRender(onlineUsersController, Map.of("lobby", this, "currentChat", chatSubComponent)));
        componentHBox.getChildren().add(chatSubComponent);
    }

    @OnDestroy
    public void onDestroy() {
        for (var node : componentHBox.getChildren()) {      // destroy all controllers in the HBox
            destroyIfController(node);
        }
        subscriber.dispose();
        super.destroy();
    }

    public void destroyIfController(Node node) {
        switch (node) {
            case GameCreationController creationController -> creationController.destroy();
            case GameJoinController joinController -> joinController.destroy();
            case GamesController gamesController -> gamesController.destroy();
            case OnlineUsersController ignored -> onlineUsersController.destroy();
            case ChatSubComponent ignored -> chatSubComponent.onDestroy();
            default -> System.out.println("Expected a controller in LobbyController.destroyIfController() but got: " +
                    node + " instead.");
        }
        app.destroy(node);
    }

    public void onOptionsClick() {
        musicControllerBox.setVisible(!musicControllerBox.isVisible());
    }

    /*---------- Hook in a view for the first part ---------------------------------------------------------- */

    public void hookInGameJoinScreen(GameResponseDTO gameResponseDTO) {
        removeHookedInGameScreen();

        GameJoinController gameJoinScreen = app.initAndRender(gameJoinControllerProvider.get());
        gameJoinScreen.setLobbyController(this);
        gameJoinScreen.setGame(gameResponseDTO);
        componentHBox.getChildren().addFirst(gameJoinScreen);
    }

    public void hookInGameCreationScreen(ObservableList<GameResponseDTO> gameList) {
        // gameList may get destroyed after the destruction of the controller. Therefore, use a new object
        List<GameResponseDTO> oldGameList = new LinkedList<>(gameList);// A Repository class would have been good for this use-case...
        removeHookedInGameScreen();

        GameCreationController gameCreationScreen = app.initAndRender(gameCreationControllerProvider.get());
        gameCreationScreen.setLobbyController(this);
        gameCreationScreen.setGamesList(oldGameList);
        componentHBox.getChildren().addFirst(gameCreationScreen);
    }

    /// Hooks in the list of games.
    public void hookInLobbyScreen() {
        removeHookedInGameScreen();

        setBackground();
        componentHBox.getChildren().addFirst(app.initAndRender(GamesControllerProvider.get(), Map.of("lobbyController", this)));
    }

    /// Removes and destroys the first controller.
    public void removeHookedInGameScreen() {
        if (componentHBox.getChildren().size() == 3) {          // make sure all 3 parts are viewed
            destroyIfController(componentHBox.getChildren().removeFirst()); // remove and destroy the first controller
        } else {
            System.out.println("Expected 3 views in LobbyController but got " + componentHBox.getChildren().size() + " instead.");
        }
    }
    /*---------- Hook in a view for the first part ---------------------------------------------------------- */
    /*------------------------------------------------------------------------------------------------------- */

    private void setBackground() {
        rootStackPane.setBackground(new Background(new BackgroundImage(
                new Image(Objects.requireNonNull(Main.class.getResource("images/lobby.png")).toExternalForm()),
                BackgroundRepeat.NO_REPEAT, BackgroundRepeat.NO_REPEAT, BackgroundPosition.CENTER,
                new BackgroundSize(BackgroundSize.AUTO, BackgroundSize.AUTO, false, false, false, true))));
    }

    public void openChatWith(UserResponseDTO partner, GroupResponseDTO group) {
        app.destroy(chatSubComponent);
        componentHBox.getChildren().remove(chatSubComponent);
        chatSubComponent = app.initAndRender(chatSubComponentProvider.get(), Map.of("namespace", GROUPS, "partners", List.of(partner), "parentID", group._id()));
        componentHBox.getChildren().add(chatSubComponent);
    }

    public void onMapEditorClick() {
        app.show("/mapEditorLobby");
    }
}
