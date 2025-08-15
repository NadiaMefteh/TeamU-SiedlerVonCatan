package de.uniks.stp25.controller.sub.map;

import de.uniks.stp25.App;
import de.uniks.stp25.model.Sprite;
import de.uniks.stp25.model.dto.rx.MapTemplateResponseDTO;
import de.uniks.stp25.network.REST.MapTemplatesApiService;
import de.uniks.stp25.util.ImageCache;
import de.uniks.stp25.util.NotificationHelper;
import jakarta.inject.Inject;
import javafx.scene.layout.*;
import org.fulib.fx.annotation.controller.Component;
import org.fulib.fx.annotation.event.OnDestroy;
import org.fulib.fx.annotation.event.OnRender;
import org.fulib.fx.annotation.param.Param;
import org.fulib.fx.controller.Subscriber;

import static de.uniks.stp25.controller.util.DialogNav.destroyDialog;

@Component(view = "MapDeleteConfirmDialog.fxml")
public class MapDeletionConfirmDialogController extends VBox {
    @Param("mapTemplateResponseDTO")
    MapTemplateResponseDTO mapTemplateResponseDTO;
    @Param("overlayVBox")
    VBox overlayVBox;
    @Inject
    Subscriber subscriber;
    @Inject
    NotificationHelper notificationHelper;
    @Inject
    MapTemplatesApiService mapTemplatesApiService;
    @Inject
    App app;

    @Inject
    public MapDeletionConfirmDialogController() {
    }

    @OnRender
    public void render() {
        BackgroundSize backgroundSize = new BackgroundSize(100, 100, true, true, true, false);
        overlayVBox.setBackground(new Background(new BackgroundImage(ImageCache.get(Sprite.schriftrolle_background),
                BackgroundRepeat.NO_REPEAT, BackgroundRepeat.NO_REPEAT, BackgroundPosition.CENTER, backgroundSize)));
    }
    @SuppressWarnings( "is used! See FXML and play the game.")
    public void handleCancelClicked() {
        destroyDialog(overlayVBox, app);
    }

    @SuppressWarnings( "is used! See FXML and play the game.")
    public void handleConfirmClicked() {
        subscriber.subscribe(mapTemplatesApiService.deleteMapTemplateById(mapTemplateResponseDTO._id()),
                mapTemplateResponseDTO1 -> {
                    notificationHelper.showInfo("Your map: " + mapTemplateResponseDTO1.name() + " was successfully deleted.");
                    destroyDialog(overlayVBox, app);
                },
                throwable -> notificationHelper.showError("Your map: " + mapTemplateResponseDTO.name() +
                        " was not deleted because of an error. Please, try deleting again or reopen the map editor. Error: " +
                        throwable.getMessage()));
    }

    @OnDestroy
    public void destroy() {
        subscriber.dispose();
    }
}
