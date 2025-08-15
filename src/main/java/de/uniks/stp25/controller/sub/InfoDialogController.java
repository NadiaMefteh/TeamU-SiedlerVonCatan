package de.uniks.stp25.controller.sub;

import de.uniks.stp25.controller.InGameController;
import jakarta.inject.Inject;
import javafx.fxml.FXML;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.text.Text;
import org.fulib.fx.annotation.controller.Component;
import org.fulib.fx.annotation.event.OnRender;
import org.fulib.fx.annotation.param.Param;

@Component(view = "InfoDialog.fxml")
public class InfoDialogController extends StackPane {

    @FXML
    private Text titleText;
    @FXML
    private ImageView iconView;
    @FXML
    private Text messageText;

    @Param("title")
    String title;
    @Param("message")
    String message;
    @Param("image")
    Image image;
    @Param("inGameController")
    InGameController inGameController;

    @Inject
    public InfoDialogController() {
    }

    @OnRender
    public void render() {
        titleText.setText(title != null ? title : "");
        messageText.setText(message != null ? message : "");
        iconView.setImage(image);

        iconView.setVisible(image != null);
        iconView.setManaged(image != null);
    }

    @FXML
    public void onOk() {
        inGameController.closeDialog();
    }
}