package de.uniks.stp25.controller.sub;

import de.uniks.stp25.App;
import de.uniks.stp25.controller.LobbyController;
import de.uniks.stp25.model.dto.rx.GameResponseDTO;
import jakarta.inject.Inject;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import org.fulib.fx.annotation.controller.Component;
import org.fulib.fx.annotation.param.Param;
import org.fulib.fx.constructs.ReusableItemComponent;
import org.jetbrains.annotations.NotNull;

@Component(view = "SingleGame.fxml")
public class SingleGameController extends HBox implements ReusableItemComponent<GameResponseDTO> {

    @FXML
    public Label gamenameLabel;

    @Param("lobbyController")
    LobbyController lobbyController;

    App app; // nicht injected, da mittels initAndRender erstellt

    private GameResponseDTO gameResponseDTO;

    @Inject
    public SingleGameController(App app) {
        this.app = app;
    }

    public void handleJoinGameClicked() {
        if (app == null) {
            System.out.println("Could not join because app is null.");
            return;
        }
        lobbyController.hookInGameJoinScreen(gameResponseDTO);
    }

    public void setApp(App app) {   // todo finde besseren Weg
        this.app = app;
    }

    @Override
    public void setItem(@NotNull GameResponseDTO item) {
        this.gameResponseDTO = item;
        gamenameLabel.setText(item.name());
    }
}
