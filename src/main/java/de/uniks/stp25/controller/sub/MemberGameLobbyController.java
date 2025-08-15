package de.uniks.stp25.controller.sub;

import de.uniks.stp25.App;
import de.uniks.stp25.model.GameMemberVM;
import de.uniks.stp25.model.dto.rx.GameResponseDTO;
import de.uniks.stp25.service.MemberGameLobbyService;
import javafx.application.Platform;
import javafx.beans.value.ChangeListener;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ListView;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundFill;
import javafx.scene.paint.Color;
import org.fulib.fx.annotation.controller.Component;
import org.fulib.fx.annotation.event.OnDestroy;
import org.fulib.fx.constructs.listview.ComponentListCell;
import org.fulib.fx.controller.Subscriber;

import javax.inject.Inject;
import javax.inject.Provider;
import java.util.HashMap;

@Component(view = "MemberGameLobby.fxml")
public class MemberGameLobbyController extends BaseGameLobbyController {

    @FXML
    public Button leaveGameButton;
    @FXML
    public Button setReadyButton;
    @FXML
    public ListView<GameMemberVM> memberListView;
    @Inject
    Provider<MemberSubComponent> memberControllerProvider;
    @Inject
    public MemberGameLobbyService memberGameLobbyService;

    private GameResponseDTO gameResponseDTO;
    private final ChangeListener<Boolean> readyChangeListener = (obs, oldValue, newValue) -> readyChanged(newValue);
    private final ChangeListener<String> colorChangeListener = (obs, oldValue, newValue) -> setSelectedColor(newValue);

    @Inject
    public MemberGameLobbyController(App app, Subscriber subscriber, MemberGameLobbyService memberGameLobbyService) {
        super(app, subscriber);
        this.memberGameLobbyService = memberGameLobbyService;
    }

    // initialize all FXML fields, so the null pointer is not possible
    @FXML
    public void initialize() {

        memberListView.setBackground(new Background(new BackgroundFill(Color.TRANSPARENT, null, null)));

        user.readyProperty().addListener(readyChangeListener);
        user.colorProperty().addListener(colorChangeListener);

        readyChanged(user.isReady());
        setSelectedColor(user.getColor());
    }

    private void setupMemberListView() {
        memberListView.setItems(gameLobbyService.getMembersObservableAll());
        memberListView.setCellFactory(param -> new ComponentListCell<>(app, memberControllerProvider, new HashMap<>() {{
            put("gameID", gameResponseDTO._id());
        }}));
    }

    public void setGame(GameResponseDTO gameResponseDTO) {
        this.gameResponseDTO = gameResponseDTO;
        memberGameLobbyService.setGameResponseDTO(gameResponseDTO);
        setupMemberListView();
        setupColorSelectionCallback();
    }

    private void setupColorSelectionCallback() {
        if (settingsController != null) {
            settingsController.setOnColorSelected(colorName -> {
                user.setColor(colorName);
                memberGameLobbyService.updateColor(subscriber, colorName);
            });
        } else {
            System.err.println("SettingsController in MemberGameLobbyController is null!");
        }
    }

    //----------- handler-Methods -------------------------------------------------------------------------------------
    @FXML
    public void handleOnLeaveGameButtonClicked() {
        subscriber.subscribe(memberGameLobbyService.leaveGame(memberGameLobbyService.getGameID()),
                response -> {
                    gameLobbyService.resetLists();
                    user.setReady(false);
                    user.setSpectator(false);
                    Platform.runLater(() -> {
                        settingsController.resetBlockedList();
                        gameLobbyService.resetLists();
                        app.show("/lobby");
                    });
                },
                error -> Platform.runLater(() -> System.err.println("Error: " + error.getMessage()))
        );
    }

    @FXML
    public void handleOnSetReadyButtonClicked() {
        memberGameLobbyService.toggleReady(subscriber);
    }


    private void readyChanged(Boolean ready) {
        if (ready) {
            setReadyButton.setText(NOT_READY);
        } else {
            setReadyButton.setText(READY);
        }
    }


    //----------- handler-Methods -------------------------------------------------------------------------------------

    @OnDestroy
    public void onDestroy() {
        subscriber.dispose();
        memberListView.getItems().clear();
        user.readyProperty().removeListener(readyChangeListener);
        user.colorProperty().removeListener(colorChangeListener);
    }

}
