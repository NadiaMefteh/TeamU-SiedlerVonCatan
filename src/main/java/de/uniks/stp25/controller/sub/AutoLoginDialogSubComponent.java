package de.uniks.stp25.controller.sub;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.layout.AnchorPane;
import javafx.scene.text.Text;
import org.fulib.fx.annotation.controller.Component;
import org.fulib.fx.annotation.event.OnRender;

import javax.inject.Inject;

@Component(view = "AutoLoginDialog.fxml")
public class AutoLoginDialogSubComponent extends AnchorPane {

    @FXML
    AnchorPane rootPane;
    @FXML
    Text titleText;
    @FXML
    Text subtitleText;
    @FXML
    Button toLoginButton;

    @Inject
    public AutoLoginDialogSubComponent() {}

    @OnRender
    public void onRender() {
        toLoginButton.setVisible(false);
    }

    @FXML
    public void onToLoginClick() {
        if (rootPane.getParent() != null) {
            rootPane.getParent().setVisible(false);
        } else {
            rootPane.setVisible(false);
        }
    }


    public void update() {
        titleText.setText("Autologin failed");
        subtitleText.setText("Please login with your credentials.");
        toLoginButton.setVisible(true);
    }

}
