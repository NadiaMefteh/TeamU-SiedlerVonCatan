package de.uniks.stp25.controller.sub;

import de.uniks.stp25.Main;
import javafx.animation.PauseTransition;
import javafx.animation.TranslateTransition;
import javafx.beans.value.ChangeListener;
import javafx.collections.ObservableMap;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.effect.ColorAdjust;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.HBox;
import javafx.scene.paint.Color;
import javafx.util.Duration;
import org.fulib.fx.annotation.controller.Component;
import org.fulib.fx.annotation.event.OnDestroy;
import org.fulib.fx.annotation.event.OnRender;
import org.fulib.fx.annotation.param.Param;

import javax.inject.Inject;
import java.util.HashMap;
import java.util.Objects;

import static de.uniks.stp25.util.Constants.RESOURCES_MAP;

@Component(view = "ResourceCard.fxml")
public class ResourceCardSubComponent extends AnchorPane {

    @Inject
    public ResourceCardSubComponent() {
    }

    @FXML
    AnchorPane rootPane;
    @FXML
    ImageView resourceImage;
    @FXML
    Label resourceNameLabel;
    @FXML
    Label resourceCountLabel;
    @FXML
    HBox selectorHBox;
    @FXML
    Button minusButton;
    @FXML
    Button plusButton;
    @FXML
    TextField selectorTextField;

    @Param("resource")
    String resource;
    @Param("resourceMap")
    ObservableMap<String, Integer> resourceMap;
    @Param("showSelector")
    boolean showSelector;
    @Param("selectMap")
    HashMap<String, Integer> selectMap;

    private final ChangeListener<String> selectorChangeListener = (observable, oldValue, newValue) -> {
        minusButton.setDisable(Integer.parseInt(newValue) == 0);
        plusButton.setDisable(Integer.parseInt(newValue) == resourceMap.getOrDefault(resource, 0));
    };

    @OnRender
    public void onRender() {
        if (resource != null) {
            resourceNameLabel.setText(RESOURCES_MAP.get(resource).toUpperCase());
            resourceNameLabel.setAlignment(Pos.CENTER);
            updateCardCount();
            resourceImage.setImage(new Image(Objects.requireNonNull(Main.class.getResource("images/InGame/Handkarten/" + resource + ".png")).toExternalForm()));
            if (!showSelector) {
                rootPane.getChildren().remove(selectorHBox);
            } else {
                selectorTextField.textProperty().addListener(selectorChangeListener);
            }
        }
    }

    public void updateCardCount() {
        resourceCountLabel.setText(resourceMap.getOrDefault(resource, 0).toString());

        if (showSelector) {
            minusButton.setDisable(selectorTextField.getText().equals("0"));
            plusButton.setDisable(selectorTextField.getText().equals(resourceMap.getOrDefault(resource, 0).toString()));
        }
    }

    public String getResourceName() {
        return resource;
    }

    public void shake(boolean gained) {
        TranslateTransition shake = new TranslateTransition(javafx.util.Duration.millis(100), this);
        shake.setFromX(-5);
        shake.setByX(10);
        shake.setCycleCount(4);
        shake.setAutoReverse(true);

        // Farbiger Glow (Grün = Wenn man Ressource bekommt, Rot = Wenn man Ressource verliert)
        javafx.scene.effect.DropShadow glow = new javafx.scene.effect.DropShadow();
        glow.setColor(gained ? Color.GREEN : Color.RED);
        glow.setRadius(20);
        glow.setSpread(0.6);
        this.setEffect(glow);

        // Glow nach 0.5s entfernen
        PauseTransition pause = new PauseTransition(Duration.seconds(0.5));
        pause.setOnFinished(e -> this.setEffect(null));

        shake.setOnFinished(e -> pause.play());
        shake.play();
    }

    @FXML
    public void onMinusClick() {
        int count = Integer.parseInt(selectorTextField.getText());
        if (count > 0) {
            count--;
            selectorTextField.setText(String.valueOf(count));
            selectMap.put(resource, count);
        }
    }

    @FXML
    public void onPlusClick() {
        int count = Integer.parseInt(selectorTextField.getText());
        if (count < resourceMap.get(resource)) {
            count++;
            selectorTextField.setText(String.valueOf(count));
            selectMap.put(resource, count);
        }
    }

    public void reset() {
        selectorTextField.setText("0");
    }

    public void setDisabledStyle(boolean disabled) {
        if (disabled) {
            ColorAdjust desaturate = new ColorAdjust();
            desaturate.setSaturation(-1.0);
            desaturate.setBrightness(-0.3);
            rootPane.setEffect(desaturate);
            rootPane.setDisable(true);
        } else {
            rootPane.setEffect(null);
            rootPane.setDisable(false);
        }
    }

    @OnDestroy
    public void onDestroy() {
        selectorTextField.textProperty().removeListener(selectorChangeListener);
    }
}
