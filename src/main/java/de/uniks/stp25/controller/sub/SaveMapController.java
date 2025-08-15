package de.uniks.stp25.controller.sub;

import de.uniks.stp25.App;
import de.uniks.stp25.model.Sprite;
import de.uniks.stp25.model.dto.tx.UpdateMapTemplateDTO;
import de.uniks.stp25.network.REST.MapTemplatesApiService;
import de.uniks.stp25.service.MapEditorService;
import de.uniks.stp25.util.ImageCache;
import de.uniks.stp25.util.NotificationHelper;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.layout.*;
import org.fulib.fx.annotation.controller.Component;
import org.fulib.fx.annotation.event.OnDestroy;
import org.fulib.fx.annotation.event.OnRender;
import org.fulib.fx.annotation.param.Param;
import org.fulib.fx.controller.Subscriber;

import javax.inject.Inject;

@Component(view = "map/SaveMap.fxml")
public class SaveMapController extends VBox {
    @FXML
    VBox rootVBox;
    @Inject
    App app;
    @Inject
    Subscriber subscriber;
    @Inject
    NotificationHelper notificationHelper;
    @Param("mapID")
    String mapID;
    @Param("map")
    UpdateMapTemplateDTO map;
    @Param("saveScreenBox")
    HBox saveScreenBox;
    @Param("formMapSelection")
    boolean formMapSelection;

    @Inject
    MapTemplatesApiService mapTemplatesApiService;
    @Inject
    MapEditorService mapEditorService;

    @Inject
    public SaveMapController() {
    }

    @OnRender
    public void render() {
        BackgroundSize backgroundSize = new BackgroundSize(100, 100, true, true, true, false);
        rootVBox.setBackground(new Background(new BackgroundImage(ImageCache.get(Sprite.schriftrolle_background),
                BackgroundRepeat.NO_REPEAT, BackgroundRepeat.NO_REPEAT, BackgroundPosition.DEFAULT, backgroundSize)));
    }

    @OnDestroy
    public void destroy() {
        subscriber.dispose();
    }

    public void onDiscard(ActionEvent actionEvent) {
        if (formMapSelection) {
            saveScreenBox.getChildren().clear();
            saveScreenBox.setMouseTransparent(true);
            mapEditorService.emptyTiles();
            notificationHelper.showInfo("Changes deleted");
            app.show("/mapEditorLobby");
        } else {
            subscriber.subscribe(
                    mapTemplatesApiService.deleteMapTemplateById(this.mapID),
                    response -> Platform.runLater(() -> {
                        saveScreenBox.getChildren().clear();
                        saveScreenBox.setMouseTransparent(true);
                        mapEditorService.emptyTiles();
                        notificationHelper.showInfo("Map deleted");
                        app.show("/mapEditorLobby");
                    })
            );
        }
    }

    public void onSave(ActionEvent actionEvent) {
        subscriber.subscribe(
                mapTemplatesApiService.updateMapTemplate(this.mapID , map),
                response -> Platform.runLater(() -> {
                    notificationHelper.showInfo("Map saved");
                    mapEditorService.emptyTiles();
                    app.show("/mapEditorLobby");
                })
                ,error -> {
                    notificationHelper.showInfo("Map can't be saved, Check for legal placement");
                    saveScreenBox.getChildren().clear();
                    saveScreenBox.setMouseTransparent(true);
                }
        );
    }
}

