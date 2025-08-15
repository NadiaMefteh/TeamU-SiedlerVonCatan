package de.uniks.stp25.controller.sub;

import jakarta.inject.Inject;
import javafx.scene.layout.StackPane;
import org.fulib.fx.annotation.controller.Component;

@Component(view = "hoverLongestRoad.fxml")
public class HoverCardRoad extends StackPane {
    @Inject
    public HoverCardRoad() {

    }
}
