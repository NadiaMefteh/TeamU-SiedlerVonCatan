package de.uniks.stp25.controller.sub;

import de.uniks.stp25.controller.InGameController;
import jakarta.inject.Inject;
import javafx.fxml.FXML;
import javafx.scene.layout.StackPane;
import org.fulib.fx.annotation.controller.Component;
import org.fulib.fx.annotation.param.Param;

@Component(view = "NoPlayerToRob.fxml")
public class NoPlayerToRobDialogController extends StackPane {

    @Param("inGameController")
    InGameController inGameController;

    @Inject
    public NoPlayerToRobDialogController() {
    }

    @FXML
    public void onOk() {
        inGameController.closeDialog();
    }
}