package de.uniks.stp25.controller.sub;

import de.uniks.stp25.App;
import de.uniks.stp25.controller.LobbyController;
import de.uniks.stp25.model.Sprite;
import de.uniks.stp25.model.dto.rx.GameResponseDTO;
import de.uniks.stp25.network.REST.GameApiService;
import de.uniks.stp25.network.ws.EventListener;
import de.uniks.stp25.util.ImageCache;
import jakarta.inject.Inject;
import javafx.beans.value.ChangeListener;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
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

import javax.inject.Provider;
import java.util.HashMap;

import static de.uniks.stp25.util.Constants.*;

@Component(view = "Games.fxml")
public class GamesController extends VBox {

    @FXML
    public ListView<GameResponseDTO> gamesListView;
    @FXML
    public TextField filterTextField;
    @FXML
    public Button newGameButton;
    @FXML
    ImageView sortModeImg;

    @Inject
    public App app;
    @Inject
    public Subscriber subscriber;
    @Inject
    public GameApiService gameApiService;
    @Inject
    Provider<SingleGameController> singleGameProvider;
    @Inject
    EventListener eventListener;

    @Param("lobbyController")
    LobbyController lobbyController;

    public final ObservableList<GameResponseDTO> gameList = FXCollections.observableArrayList();
    public final ObservableList<GameResponseDTO> gameListShown = FXCollections.observableArrayList();
    private boolean sortAscending = true;
    private final ChangeListener<String> filterChangeListener = (observable, oldValue, newValue) -> {
        if (newValue == null || newValue.isEmpty()) {
            gameListShown.clear();
            gameListShown.addAll(gameList);
        } else {
            gameListShown.clear();
            for (GameResponseDTO game : gameList) {
                if (game.name().toLowerCase().contains(newValue.toLowerCase().trim())) {
                    gameListShown.add(game);
                } else {
                    gameListShown.removeIf(game1 -> game1.name().equalsIgnoreCase(game.name()));
                }
            }
        }
    };

    @Inject
    public GamesController(App app, LobbyController lobbyController) {
        this.app = app;
        this.lobbyController = lobbyController;
    }

    @OnRender
    public void render() {
        gamesListView.setItems(gameListShown);
        gamesListView.setCellFactory(param -> new ComponentListCell<>(app, singleGameProvider,
                new HashMap<>() {{
                    put("lobbyController", lobbyController);
                }}));
        createFilter();
        getGames();
        createWS();
    }

    public void handleNewGameClicked() {
        lobbyController.hookInGameCreationScreen(gameList);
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

    public void getGames() {
        subscriber.subscribe(gameApiService.getGames(),
                gameResponseDTOS -> {
                    gameList.addAll(gameResponseDTOS);
                    gameListShown.addAll(gameResponseDTOS);
                    sortList();
                },
                throwable -> System.err.println("Error during initial loading: " + throwable.getMessage())
        );
    }

    public void createWS() {
        subscriber.subscribe(eventListener.listen(GAMES + ".*." + CREATED, GameResponseDTO.class),
                event -> {
                    gameList.add(event.data());
                    if (event.data().name().toLowerCase().contains(filterTextField.getText().toLowerCase().trim())) {
                        gameListShown.add(event.data());
                    }
                    sortList();
                }
        );
        subscriber.subscribe(eventListener.listen(GAMES + ".*." + UPDATED, GameResponseDTO.class),
                event -> {
                    if (event.data().started()) {
                        gameList.removeIf(game -> event.data()._id().equals(game._id()));
                        gameListShown.removeIf(game -> event.data()._id().equals(game._id()));
                    } else {
                        for (int i = 0; i < gameList.size(); i++) {
                            if (gameList.get(i)._id().equals(event.data()._id())) {
                                gameList.set(i, event.data());
                                break;
                            }
                        }
                        if (event.data().name().toLowerCase().contains(filterTextField.getText().toLowerCase().trim())) {
                            for (int i = 0; i < gameListShown.size(); i++) {
                                if (gameListShown.get(i)._id().equals(event.data()._id())) {
                                    boolean needsSort = !gameListShown.get(i).name().equals(event.data().name());

                                    gameListShown.set(i, event.data());

                                    if (needsSort) {
                                        sortList();
                                    }
                                    break;
                                }
                            }
                        }
                    }
                }
        );
        subscriber.subscribe(eventListener.listen(GAMES + ".*." + DELETED, GameResponseDTO.class),
                event -> {
                    gameList.removeIf(game -> event.data()._id().equals(game._id()));
                    gameListShown.removeIf(game -> event.data()._id().equals(game._id()));
                }
        );
    }

    @OnDestroy
    public void destroy() {
        gamesListView.getItems().clear();
        subscriber.dispose();
        filterTextField.textProperty().removeListener(filterChangeListener);
    }

    private void sortList() {
        if (sortAscending) {
            gameListShown.sort((game1, game2) -> game1.name().compareToIgnoreCase(game2.name()));
        } else {
            gameListShown.sort((game1, game2) -> game2.name().compareToIgnoreCase(game1.name()));
        }
    }

    public void setGameApiService(GameApiService gameApiService) {
        this.gameApiService = gameApiService;
    }

    public void setSubscriber(Subscriber subscriber) {
        this.subscriber = subscriber;
    }

    public void setEventListener(EventListener eventListener) {
        this.eventListener = eventListener;
    }
}
