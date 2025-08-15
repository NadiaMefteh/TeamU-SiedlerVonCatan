package de.uniks.stp25.controller.sub.map;

import de.uniks.stp25.App;
import de.uniks.stp25.Main;
import de.uniks.stp25.network.REST.MapTemplatesApiService;
import de.uniks.stp25.service.MapEditorService;
import javafx.fxml.FXML;
import javafx.scene.image.Image;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.*;
import org.fulib.fx.annotation.controller.Component;
import org.fulib.fx.annotation.event.OnRender;
import org.fulib.fx.annotation.param.Param;

import javax.inject.Inject;
import java.util.Objects;

@Component(view = "ChooseHarbor.fxml")
public class ChooseHarborController extends VBox {
    @FXML
    VBox rootVBox;
    @Inject
    App app;
    @Param("saveScreenBox")
    HBox saveScreenBox;

    @Inject
    MapTemplatesApiService mapTemplatesApiService;
    @Inject
    MapEditorService mapEditorService;

    @Inject
    public ChooseHarborController() {
    }

    @OnRender
    public void render() {
        BackgroundSize backgroundSize = new BackgroundSize(100, 100, true, true, true, false);
        rootVBox.setBackground(new Background(new BackgroundImage(new Image(Objects.requireNonNull(Main.class.getResource("images/InGame/Tauschen/schriftrolle_handel_gedreht.png")).toExternalForm()),
                BackgroundRepeat.NO_REPEAT, BackgroundRepeat.NO_REPEAT, BackgroundPosition.DEFAULT, backgroundSize)));
    }
    public void onOlivewood(MouseEvent mouseEvent) {
        mapEditorService.setSpecificHarborType("lumber");
        saveScreenBox.getChildren().clear();
        saveScreenBox.setMouseTransparent(true);
    }

    public void onPeacock(MouseEvent mouseEvent) {
        mapEditorService.setSpecificHarborType("wool");
        saveScreenBox.getChildren().clear();
        saveScreenBox.setMouseTransparent(true);
    }

    public void onTravertine(MouseEvent mouseEvent) {
        mapEditorService.setSpecificHarborType("brick");
        saveScreenBox.getChildren().clear();
        saveScreenBox.setMouseTransparent(true);
    }

    public void onEmmer(MouseEvent mouseEvent) {
        mapEditorService.setSpecificHarborType("grain");
        saveScreenBox.getChildren().clear();
        saveScreenBox.setMouseTransparent(true);
    }

    public void onCopperOre(MouseEvent mouseEvent) {
        mapEditorService.setSpecificHarborType("ore");
        saveScreenBox.getChildren().clear();
        saveScreenBox.setMouseTransparent(true);
    }

}

