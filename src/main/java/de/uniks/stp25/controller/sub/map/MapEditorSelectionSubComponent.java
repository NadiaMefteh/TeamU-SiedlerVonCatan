package de.uniks.stp25.controller.sub.map;

import de.uniks.stp25.App;
import de.uniks.stp25.model.dto.rx.MapTemplateResponseDTO;
import de.uniks.stp25.network.REST.MapTemplatesApiService;
import de.uniks.stp25.util.NotificationHelper;
import jakarta.inject.Inject;
import javafx.fxml.FXML;
import javafx.scene.control.TextArea;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import org.fulib.fx.annotation.controller.Component;
import org.fulib.fx.annotation.event.OnRender;
import org.fulib.fx.annotation.param.Param;
import org.fulib.fx.constructs.ReusableItemComponent;
import org.fulib.fx.controller.Subscriber;
import org.jetbrains.annotations.NotNull;

import javax.inject.Provider;
import java.util.Map;

import static de.uniks.stp25.controller.util.DialogNav.showDialog;

@Component(view = "MapEditorSelectionSubComponent.fxml")
public class MapEditorSelectionSubComponent extends HBox implements ReusableItemComponent<MapTemplateResponseDTO> {
    @FXML
    public TextArea nameTextArea;
    @FXML
    public TextArea descriptionTextArea;
    @FXML
    public HBox removeHBox;
    @FXML
    public HBox editHBox;
    @FXML
    public HBox renameHBox;
    @Param("overlayVBox")
    VBox overlayVBox;
    @Inject
    Subscriber subscriber;
    @Inject
    App app;
    @Inject
    NotificationHelper notificationHelper;
    @Inject
    MapTemplatesApiService mapTemplatesApiService;
    @Inject
    Provider<MapDeletionConfirmDialogController> mapDeletionConfirmDialogControllerProvider;
    @Inject
    Provider<MapRenameDialogController> mapRenameDialogControllerProvider;
    private MapTemplateResponseDTO mapTemplateResponseDTO;

    @Inject
    public MapEditorSelectionSubComponent() {
    }

    @OnRender
    public void render() {
        removeHBox.setOnMouseClicked(this::handleRemoveHBoxClicked);
        editHBox.setOnMouseClicked(this::handleEditHBoxClicked);
        renameHBox.setOnMouseClicked(this::handleRenameHBoxClicked);
    }


    @Override
    public void setItem(@NotNull MapTemplateResponseDTO mapTemplateResponseDTO) {
        this.mapTemplateResponseDTO = mapTemplateResponseDTO;
        nameTextArea.setText(mapTemplateResponseDTO.name());
        descriptionTextArea.setText(mapTemplateResponseDTO.description());
        nameTextArea.setEditable(false);
        descriptionTextArea.setEditable(false);
    }

    /* -------------- handler-methods -------------------------------------------------------*/
    private void handleRemoveHBoxClicked(MouseEvent mouseEvent) {
        showDialog(overlayVBox, mapDeletionConfirmDialogControllerProvider.get(),
                Map.of("overlayVBox", overlayVBox, "mapTemplateResponseDTO", mapTemplateResponseDTO), app);
    }

    private void handleEditHBoxClicked(MouseEvent mouseEvent) {
        app.show("/mapEditor", Map.of("mapID", mapTemplateResponseDTO._id(), "formMapSelection", true));
    }

    private void handleRenameHBoxClicked(MouseEvent mouseEvent) {
        showDialog(overlayVBox, mapRenameDialogControllerProvider.get(),
                Map.of("overlayVBox", overlayVBox, "mapTemplateResponseDTO", mapTemplateResponseDTO), app);
    }
    /* -------------- handler-methods -------------------------------------------------------*/
}
