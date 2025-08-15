package de.uniks.stp25.controller.sub;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.StackPane;
import javafx.scene.text.Text;
import javafx.util.Callback;
import org.fulib.fx.annotation.controller.Component;
import org.fulib.fx.annotation.event.OnDestroy;
import org.fulib.fx.annotation.event.OnRender;
import org.fulib.fx.annotation.param.Param;

import javax.inject.Inject;
import java.io.InputStream;

@Component(view = "DevCardObtainMenu.fxml")
public class ObtainDevelopmentCardSubComponent extends AnchorPane {

    @FXML
    public Button leaveButton;
    @FXML
    public ImageView devImage;
    @FXML
    public Text infoText;
    @Param("parent")
    StackPane parent;
    @Param("closeCallback")
    Callback<ObtainDevelopmentCardSubComponent, Void> closeCallback;
    @Param("cardType")
    String cardTypeName;

    @Inject
    public ObtainDevelopmentCardSubComponent() {
    }

    @OnRender
    public void onRender() {
        infoText.setText("YOU NOW HOLD THE " + cardTypeName.toUpperCase() + "\n YOU MAY NOT PLAY THIS CARD UNTIL YOUR NEXT ROUND");

        String path = "/de/uniks/stp25/images/InGame/Handkarten/" + cardTypeName + ".png";
        InputStream imageStream = getClass().getResourceAsStream(path);
        if (imageStream == null) {
            return;
        }
        devImage.setImage(new Image(imageStream));

    }

    @FXML
    public void leaveClicked() {
        if (closeCallback != null) {
            closeCallback.call(this);
        } else if (parent != null) {
            parent.getChildren().remove(this);
        }
    }

    @OnDestroy
    public void onDestroy() {

    }
}
