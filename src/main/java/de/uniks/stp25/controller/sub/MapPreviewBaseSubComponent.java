package de.uniks.stp25.controller.sub;

import de.uniks.stp25.App;
import de.uniks.stp25.model.GameSettings;
import de.uniks.stp25.model.dto.rx.MapTemplateResponseDTO;
import de.uniks.stp25.util.NotificationHelper;
import jakarta.inject.Inject;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import org.fulib.fx.annotation.event.OnDestroy;
import org.fulib.fx.annotation.param.Param;
import org.fulib.fx.constructs.ReusableItemComponent;
import org.fulib.fx.controller.Subscriber;

import static de.uniks.stp25.controller.util.DialogNav.destroyDialog;

public abstract class MapPreviewBaseSubComponent extends VBox implements ReusableItemComponent<MapTemplateResponseDTO> {
    @FXML
    public Button selectButton;
    @FXML
    public Label nameLabel;
    @Inject
    GameSettings gameSettings;
    @Inject
    NotificationHelper notificationHelper;
    @Inject
    Subscriber subscriber;
    @Inject
    App app;
    @Param("overlayHBox")
    HBox overlayHBox;
    protected MapTemplateResponseDTO mapTemplateResponseDTO;

    public void handleSelectClicked(ActionEvent actionEvent) {
        if (mapTemplateResponseDTO == null) System.err.println("Developer has to set mapTemplateResponseDTO!");
        if (nameLabel.getText() != null && !nameLabel.getText().isEmpty()) {
            gameSettings.setMapTemplate(mapTemplateResponseDTO);
            notificationHelper.showInfo("Map " + nameLabel.getText() + " has been selected");
            destroyDialog(overlayHBox, app);
        } else {
            notificationHelper.showError("This map could not be selected, because the name was empty. Try again or select " +
                    "another map or reopen the dialog.");
        }
    }

    @OnDestroy
    public void destroy() {
        if (subscriber != null) subscriber.dispose();
    }
}
