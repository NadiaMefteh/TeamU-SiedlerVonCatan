package de.uniks.stp25.controller.sub;

import de.uniks.stp25.App;
import de.uniks.stp25.model.GameSettings;
import de.uniks.stp25.service.InGameService;
import jakarta.inject.Inject;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.HBox;
import javafx.scene.text.Text;
import org.fulib.fx.annotation.controller.Component;
import org.fulib.fx.annotation.event.OnDestroy;
import org.fulib.fx.annotation.event.OnKey;
import org.fulib.fx.annotation.event.OnRender;
import org.fulib.fx.annotation.param.Param;
import org.fulib.fx.controller.Subscriber;

@Component(view = "LeaveGameDialog.fxml")
public class LeaveGameDialogSubComponent extends AnchorPane {

    @Inject
    App app;

    @Inject
    LeaveGameDialogSubComponent() {
    }

    @FXML
    Button leaveButton;
    @FXML
    Text warningHost1;
    @FXML
    Text warningHost2;

    @Inject
    Subscriber subscriber;
    @Inject
    InGameService inGameService;
    @Inject
    GameSettings gameSettings;

    @Param("isHost")
    boolean isHost;
    @Param("parent")
    HBox parent;

    @OnRender
    public void onRender() {
        if (isHost) {
            warningHost1.setVisible(true);
            warningHost2.setVisible(true);
            leaveButton.setText("Delete Game");
        } else {
            warningHost1.setVisible(false);
            warningHost2.setVisible(false);
            leaveButton.setText("Leave Game");
        }
    }

    @OnDestroy
    public void onDestroy() {
        subscriber.dispose();
    }

    @OnKey(code = KeyCode.ESCAPE)
    public void onReturnClick() {
        parent.setVisible(false);
    }

    public void onLeaveClick() {
        gameSettings.reset();
        if (isHost) {
            subscriber.subscribe(inGameService.deleteGame(),
                    gameResponseDTO -> {},
                    throwable -> System.err.println("Failed to delete game: " + throwable.getMessage())
            );
        } else {
            inGameService.resetLists();
            app.show("/lobby");
        }
    }

}
