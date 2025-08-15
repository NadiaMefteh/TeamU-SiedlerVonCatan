package de.uniks.stp25.controller.sub;

import de.uniks.stp25.App;
import de.uniks.stp25.Main;
import de.uniks.stp25.model.InGamePlayer;
import de.uniks.stp25.model.User;
import de.uniks.stp25.service.InGameService;
import jakarta.inject.Inject;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.image.Image;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.*;
import org.fulib.fx.annotation.controller.Component;
import org.fulib.fx.annotation.event.OnDestroy;
import org.fulib.fx.annotation.event.OnRender;
import org.fulib.fx.annotation.param.Param;
import org.fulib.fx.controller.Subscriber;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;


@Component(view = "InGameVictory.fxml")
public class InGameVictoryController extends StackPane {

    @FXML
    public Label winnerLabel;
    @FXML
    public Button backToLobbyButton;
    @FXML
    public StackPane victoryPane;
    @FXML
    public ListView<HBox> listView;
    @Param("players")
    ObservableList<InGamePlayer> players;
    @Param("winnerID")
    String winnerID;
    @Inject
    Subscriber subscriber;
    @Inject
    InGameService inGameService;
    @Inject
    App app;
    @Inject
    User user;

    @Inject
    public InGameVictoryController() {

    }

    @OnRender
    public void render() {
        victoryPane.setBackground(new Background(new BackgroundImage(
                new Image(Objects.requireNonNull(Main.class.getResource("images/InGame/Sonstiges/victoryBackground.png")).toExternalForm()),
                BackgroundRepeat.NO_REPEAT, BackgroundRepeat.NO_REPEAT, BackgroundPosition.CENTER,
                new BackgroundSize(BackgroundSize.AUTO, BackgroundSize.AUTO, false, false, false, true))));

        renderWinnerLabel();

        backToLobbyButton.setOnMouseClicked(this::handelBackToLobbyButton);

    }
    @OnDestroy
    public void onDestroy() {
        subscriber.dispose();
    }

    private void handelBackToLobbyButton(MouseEvent mouseEvent) {
        user.setReady(false);
        user.setSpectator(false);
        backToLobbyButton.setDisable(true);
        subscriber.subscribe(
                inGameService.deleteGame(),
                gameResponse -> {
                    inGameService.resetLists();
                    app.show("/lobby");
                },
                error -> {
                    System.err.println("Failed to delete game: " + error.getMessage());
                    inGameService.resetLists();
                    app.show("/lobby");
                }
        );
    }

    private void renderWinnerLabel() {
        List<InGamePlayer> sortedPlayers = new ArrayList<>(players);
        sortedPlayers.sort((p1, p2) -> Integer.compare(p2.getVictoryPoints(), p1.getVictoryPoints()));

        winnerLabel.setText(sortedPlayers.getFirst().getUsername() + " won the game!");
        winnerLabel.getStyleClass().add("cinzel-subtitle");

        listView.getItems().clear();

        for (InGamePlayer player : sortedPlayers) {
            Label nameLabel = new Label(player.getUsername());
            nameLabel.getStyleClass().add("victory-label-left");
            nameLabel.setPrefWidth(200.0);
            nameLabel.setAlignment(Pos.CENTER_LEFT);
            Label pointsLabel = new Label(String.valueOf(player.getVictoryPoints()));
            pointsLabel.getStyleClass().add("victory-label-right");
            HBox row = new HBox(nameLabel, pointsLabel);
            row.setSpacing(50);
            row.setAlignment(Pos.CENTER);
            listView.getItems().add(row);
        }
    }
}