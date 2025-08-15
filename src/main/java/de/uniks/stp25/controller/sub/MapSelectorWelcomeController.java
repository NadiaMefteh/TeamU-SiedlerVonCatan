package de.uniks.stp25.controller.sub;

import de.uniks.stp25.App;
import jakarta.inject.Inject;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.HBox;
import org.fulib.fx.annotation.controller.Component;
import org.fulib.fx.annotation.event.OnDestroy;
import org.fulib.fx.annotation.event.OnRender;
import org.fulib.fx.annotation.param.Param;
import org.fulib.fx.controller.Subscriber;

import javax.inject.Provider;

import java.util.Map;

import static de.uniks.stp25.controller.util.DialogNav.destroyDialog;
import static de.uniks.stp25.controller.util.DialogNav.showDialog;

@Component(view = "MapSelectorWelcome.fxml")
public class MapSelectorWelcomeController extends AnchorPane {

    @FXML
    public Button myMapsButton;
    @FXML
    public Button otherMapsButton;
    @FXML
    public Button cancelButton;
    @Param("overlayHBox")
    HBox overlayHBox;
    @Inject
    App app;
    @Inject
    Subscriber subscriber;
    @Inject
    Provider<MapSelectorOtherMapsController> mapSelectorOtherMapsControllerProvider;
    @Inject
    Provider<MapSelectorOwnMapsController> mapSelectorOwnMapsControllerProvider;

    @Inject
    public MapSelectorWelcomeController() {
    }

    @OnRender
    public void render() {
        overlayHBox.setVisible(true);
        overlayHBox.setDisable(false);
        myMapsButton.setDisable(false);
        otherMapsButton.setDisable(false);
        cancelButton.setDisable(false);
        cancelButton.setOnAction(this::handleCancelClicked);
        otherMapsButton.setOnAction(this::handleOtherMapsClicked);
        myMapsButton.setOnAction(this::handleMyMapsClicked);
    }

    /*------------- handler-methods ----------------------------------------------------------------------------------*/
    public void handleMyMapsClicked(ActionEvent actionEvent) {
        showDialog(overlayHBox, mapSelectorOwnMapsControllerProvider.get(), Map.of("overlayHBox", overlayHBox), app);
    }

    public void handleOtherMapsClicked(ActionEvent actionEvent) {
        showDialog(overlayHBox, mapSelectorOtherMapsControllerProvider.get(), Map.of("overlayHBox", overlayHBox), app);
    }

    public void handleCancelClicked(ActionEvent actionEvent) {
        destroyDialog(overlayHBox, app);
    }
    /*------------- handler-methods ----------------------------------------------------------------------------------*/

    @OnDestroy
    public void onDestroy() {
        subscriber.dispose();
    }
}
