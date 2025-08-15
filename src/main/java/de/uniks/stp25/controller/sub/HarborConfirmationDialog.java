package de.uniks.stp25.controller.sub;

import de.uniks.stp25.Main;
import de.uniks.stp25.model.InGamePlayer;
import de.uniks.stp25.service.InGameService;
import de.uniks.stp25.util.NotificationHelper;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.text.Text;
import org.fulib.fx.annotation.controller.Component;
import org.fulib.fx.annotation.event.OnRender;
import org.fulib.fx.annotation.param.Param;

import javax.inject.Inject;
import java.util.Objects;
import java.util.function.Consumer;

import static de.uniks.stp25.util.Constants.RESOURCES_MAP;

@Component(view = "HarborConfirmationDialog.fxml")
public class HarborConfirmationDialog extends StackPane {

    @FXML
    public ImageView backgroundImageView;
    @FXML
    public Text confirmationText;
    @FXML
    public Button declineButton;
    @FXML
    public Button acceptButton;

    @Inject
    InGameService inGameService;
    @Inject
    NotificationHelper notificationHelper;

    @Param("parent")
    HBox parent;

    @Param("harborType")
    String harborType;

    @Param("tradeRate")
    int tradeRate;

    @Param("onConfirmation")
    Consumer<Boolean> onConfirmation;

    @Inject
    public HarborConfirmationDialog() {
    }

    @OnRender
    public void onRender() {
        String imagePath = "/de/uniks/stp25/images/harbor/Trade_Image/Trade_Normal_Harbor.png";

        try {
            backgroundImageView.setImage(new Image(Objects.requireNonNull(Main.class.getResource(imagePath)).toExternalForm()));
        } catch (Exception e) {
            System.err.println("Error: Dialog background image not found: " + imagePath);
        }

        String displayResourceName = RESOURCES_MAP.getOrDefault(harborType, harborType).toUpperCase();

        String text = "DO YOU WANT TO TRADE\nWITH THIS SPECIFIC\nHARBOR? YOU'LL HAVE\nTO GIVE " + tradeRate + " " + displayResourceName + "\nIN ORDER TO TRADE HERE";
        confirmationText.setText(text);
    }

    @FXML
    private void onDecline() {
        closeDialog(false);
    }

    @FXML
    private void onAccept() {

        InGamePlayer currentPlayer = inGameService.getPlayer();
        if (currentPlayer == null) {
            System.err.println("Dialog: Could not find current player.");
            notificationHelper.showError("Could not verify resources. Please try again.");
            closeDialog(false);
            return;
        }

        int resourcesAvailable = currentPlayer.resourceProperty().getOrDefault(harborType, 0);

        if (resourcesAvailable < tradeRate) {
            notificationHelper.showError("Not enough resources! You need " + tradeRate + " "
                    + RESOURCES_MAP.get(harborType) + ", but you only have " + resourcesAvailable + ".");
            closeDialog(false);
        } else {
            closeDialog(true);
        }
    }

    private void closeDialog(boolean accepted) {
        if (parent != null) {
            parent.setVisible(false);
        }
        if (onConfirmation != null) {
            onConfirmation.accept(accepted);
        }
    }
}