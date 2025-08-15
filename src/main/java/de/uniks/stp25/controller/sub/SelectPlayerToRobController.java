package de.uniks.stp25.controller.sub;

import de.uniks.stp25.controller.InGameController;
import de.uniks.stp25.model.InGamePlayer;
import de.uniks.stp25.model.dto.rx.TileResponseDTO;
import jakarta.inject.Inject;
import javafx.fxml.FXML;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.layout.StackPane;
import org.fulib.fx.annotation.controller.Component;
import org.fulib.fx.annotation.event.OnRender;
import org.fulib.fx.annotation.param.Param;

import java.util.List;

@Component(view = "SelectPlayerToRob.fxml")
public class SelectPlayerToRobController extends StackPane {

    @FXML
    private ListView<InGamePlayer> playerListView;

    @Param("players")
    List<InGamePlayer> players;
    @Param("tile")
    TileResponseDTO tile;
    @Param("inGameController")
    InGameController inGameController;

    @Inject
    public SelectPlayerToRobController() {
    }

    @OnRender
    public void render() {
        playerListView.getItems().setAll(players);
        playerListView.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(InGamePlayer player, boolean empty) {
                super.updateItem(player, empty);
                if (empty || player == null) {
                    setText(null);
                    setOnMouseClicked(null);
                    setStyle("-fx-background-color: transparent;");
                } else {
                    setText(player.getUsername());
                    setStyle("-fx-font-family: 'Cinzel Bold'; -fx-font-size: 18px; -fx-padding: 10px;");
                    setOnMouseClicked(event -> inGameController.playerSelectedForRobbery(tile, player.getUserId()));
                }
            }
        });
    }

    @FXML
    public void onCancel() {
        inGameController.closeDialog();
    }
}