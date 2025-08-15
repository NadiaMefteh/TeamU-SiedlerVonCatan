package de.uniks.stp25.controller.sub.map;

import de.uniks.stp25.App;
import de.uniks.stp25.controller.MapEditorLobbyController;
import de.uniks.stp25.model.dto.tx.CreateMapTemplateDTO;
import de.uniks.stp25.network.REST.MapTemplatesApiService;
import de.uniks.stp25.util.NotificationHelper;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import org.fulib.fx.annotation.controller.Component;
import org.fulib.fx.annotation.event.OnDestroy;
import org.fulib.fx.annotation.event.OnInit;
import org.fulib.fx.annotation.param.Param;
import org.fulib.fx.controller.Subscriber;

import javax.inject.Inject;
import java.util.ArrayList;
import java.util.Map;

@Component(view = "MapCreation.fxml")
public class MapCreationController extends VBox {
    @FXML
    public TextField nameField;
    @FXML
    public TextArea descriptionField;
    @Inject
    App app;
    @Inject
    NotificationHelper notificationHelper;
    @Inject
    Subscriber subscriber;
    @Inject
    MapTemplatesApiService mapTemplatesApiService;
    @Param("lobby")
    MapEditorLobbyController mapEditorLobbyController;
    @Inject
    public MapCreationController() {
    }
    @OnInit
    public void initialize() {
        Platform.runLater(() -> {
            ScrollPane scrollPane = (ScrollPane) descriptionField.lookup(".scroll-pane");
            if (scrollPane != null) {
                scrollPane.setStyle(
                        "-fx-background-color: transparent;" +
                                "-fx-border-color: transparent;" +
                                "-fx-padding: 0;" +
                                "-fx-background-insets: 0;" +
                                "-fx-border-width: 0;"
                );
            }
        });
    }

    public void onCancel() {
        mapEditorLobbyController.cancel();
    }

    public void onStart() {
        if (nameField.getText().trim().isEmpty()) {
            notificationHelper.showInfo("Map must have a name");
        } else if (!(descriptionField.getText().length() <= 1024)) {
            notificationHelper.showInfo("Description is too long");
        } else if (descriptionField.getText().trim().isEmpty()) {
            notificationHelper.showInfo("Please enter a description");
        } else {
            subscriber.subscribe(
                    mapTemplatesApiService.createMapTemplate(new CreateMapTemplateDTO(nameField.getText().trim(), null, descriptionField.getText().trim(), new ArrayList<>(), new ArrayList<>())),
                    response -> Platform.runLater(() -> {
                        app.show("/mapEditor", Map.of("mapID", response._id()));
                    })
                    ,error -> System.err.println("Map Error: " + error.getMessage())
            );
        }
    }
    @OnDestroy
    public void destroy() {
        subscriber.dispose();
    }
}
