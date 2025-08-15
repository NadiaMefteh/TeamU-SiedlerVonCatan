package de.uniks.stp25.controller.sub.map;

import de.uniks.stp25.App;
import de.uniks.stp25.model.Sprite;
import de.uniks.stp25.model.dto.rx.MapTemplateResponseDTO;
import de.uniks.stp25.model.dto.tx.UpdateMapTemplateDTO;
import de.uniks.stp25.network.REST.MapTemplatesApiService;
import de.uniks.stp25.util.ImageCache;
import de.uniks.stp25.util.NotificationHelper;
import jakarta.inject.Inject;
import javafx.fxml.FXML;
import javafx.scene.control.TextField;
import javafx.scene.layout.*;
import org.fulib.fx.annotation.controller.Component;
import org.fulib.fx.annotation.event.OnRender;
import org.fulib.fx.annotation.param.Param;
import org.fulib.fx.controller.Subscriber;

import static de.uniks.stp25.controller.util.DialogNav.destroyDialog;

@Component(view = "MapRenameDialog.fxml")
public class MapRenameDialogController extends VBox {
    @FXML
    public TextField renameTextField;
    @Param("mapTemplateResponseDTO")
    MapTemplateResponseDTO mapTemplateResponseDTO;
    @Param("overlayVBox")
    VBox overlayVBox;
    @Inject
    NotificationHelper notificationHelper;
    @Inject
    Subscriber subscriber;
    @Inject
    App app;
    @Inject
    MapTemplatesApiService mapTemplatesApiService;

    @Inject
    public MapRenameDialogController() {
    }

    @OnRender
    public void render() {
        BackgroundSize backgroundSize = new BackgroundSize(100, 100, true, true, true, false);
        overlayVBox.setBackground(new Background(new BackgroundImage(ImageCache.get(Sprite.schriftrolle_background),
                BackgroundRepeat.NO_REPEAT, BackgroundRepeat.NO_REPEAT, BackgroundPosition.CENTER, backgroundSize)));
    }

    public void handleCancelClicked() {
        destroyDialog(overlayVBox, app);
    }

    public void handleConfirmClicked() {
        if (renameTextField.getText().trim().isEmpty()) {
            notificationHelper.showError("Please enter a name for your map.");
        } else {
            UpdateMapTemplateDTO updateMapTemplateDTO = new UpdateMapTemplateDTO(
                    renameTextField.getText().trim(), null, null, null, null);
            subscriber.subscribe(mapTemplatesApiService.updateMapTemplate(mapTemplateResponseDTO._id(), updateMapTemplateDTO),
                    mapTemplateResponseDTO1 -> {
                        notificationHelper.showInfo("Change confirmed.");
                        destroyDialog(overlayVBox, app);
                    },
                    throwable -> notificationHelper.showError("Error while renaming your map. Please try again " +
                            "or reopen the map editor. Error: " + throwable.getMessage())
            );
        }
    }

    public void destroy() {
        subscriber.dispose();
    }
}
