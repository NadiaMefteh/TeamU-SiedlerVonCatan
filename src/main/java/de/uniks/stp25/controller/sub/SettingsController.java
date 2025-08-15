package de.uniks.stp25.controller.sub;

import de.uniks.stp25.App;
import de.uniks.stp25.model.GameMemberVM;
import de.uniks.stp25.model.GameSettings;
import de.uniks.stp25.model.Sprite;
import de.uniks.stp25.model.dto.rx.MapTemplateResponseDTO;
import de.uniks.stp25.service.HostGameLobbyService;
import de.uniks.stp25.util.ImageCache;
import de.uniks.stp25.util.NotificationHelper;
import jakarta.inject.Inject;
import javafx.beans.value.ChangeListener;
import javafx.event.ActionEvent;
import javafx.event.Event;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import org.fulib.fx.annotation.controller.Component;
import org.fulib.fx.annotation.param.Param;

import javax.inject.Provider;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;

import static de.uniks.stp25.controller.util.DialogNav.showDialog;
import static de.uniks.stp25.util.ImageCreation.paintImageInColor;

@Component(view = "Settings.fxml")
public class SettingsController extends VBox {
    @FXML
    public ColorPicker colorPicker;
    @FXML
    public ImageView imageInColor;
    @FXML
    public Button confirmButton;
    @FXML
    public Slider mapRadiusSlider;
    @FXML
    public TextField mapRadiusField;
    @FXML
    public Slider victoryPointsSlider;
    @FXML
    public TextField victoryPointsField;
    @FXML
    public ImageView mapSelectorImageView;
    @FXML
    public Label mapSelectorLabel;
    @FXML
    public VBox mapSelectorVBox;
    @Inject
    NotificationHelper notificationHelper;
    @Inject
    GameSettings gameSettings;
    @Inject
    HostGameLobbyService hostGameLobbyService;
    @Inject
    Provider<MapSelectorWelcomeController> mapSelectorWelcomeControllerProvider;
    @Param("OverlayHBox")
    HBox overlayHBox;
    @Inject
    App app;

    public boolean isHost;
    public boolean isSpectator = false;
    private Consumer<String> onColorSelected;
    private final Set<String> blockedColors = new HashSet<>();
    private final ChangeListener<Number> mapRadiusChangeListener = (obs, oldVal, newVal) -> {
        mapRadiusSlider.setValue(newVal.intValue());
        mapRadiusField.setText(String.valueOf(newVal.intValue()));
    };
    private final ChangeListener<Number> victoryPointsChangeListener = (obs, oldVal, newVal) -> {
        victoryPointsSlider.setValue(newVal.intValue());
        victoryPointsField.setText(String.valueOf(newVal.intValue()));
    };
    private final ChangeListener<Number> hostMapRadiusChangeListener = (obs, oldVal, newVal) -> {
        mapRadiusField.setText(String.valueOf(newVal.intValue()));
        gameSettings.setMapRadius(newVal.intValue());
        gameSettings.setVictoryPoints((int) victoryPointsSlider.getValue());
        if (gameSettings.getOnSettingsSelected() != null) {
            gameSettings.getOnSettingsSelected().accept(gameSettings);
        }
    };
    private final ChangeListener<Number> hostVictoryPointsChangeListener = (obs, oldVal, newVal) -> {
        victoryPointsField.setText(String.valueOf(newVal.intValue()));
        gameSettings.setMapRadius((int) mapRadiusSlider.getValue());
        gameSettings.setVictoryPoints(newVal.intValue());
        if (gameSettings.getOnSettingsSelected() != null) {
            gameSettings.getOnSettingsSelected().accept(gameSettings);
        }
    };
    private final ChangeListener<MapTemplateResponseDTO> mapTemplateChangeListener = (obs, oldVal, newVal) -> {
        if (newVal != null) {
            mapRadiusSlider.setDisable(true);
        }
    };

    @Inject
    public SettingsController() {
    }

    public void setOnColorSelected(Consumer<String> callback) {
        this.onColorSelected = callback;
    }

    public void initialize() {
        colorPicker.setStyle("-fx-color-label-visible: false; -fx-background-color: #fcd596; -fx-background-radius: 8px");
        imageInColor.setImage(paintImageInColor(ImageCache.get(Sprite.gran), Color.web("#808080")));
        confirmButton.setDisable(true);
        if (isSpectator) {
            colorPicker.setDisable(true);
            confirmButton.setDisable(true);
            mapRadiusSlider.setDisable(true);
            mapRadiusField.setDisable(true);
            victoryPointsSlider.setDisable(true);
            victoryPointsField.setDisable(true);
            return;
        } else if (isHost) {
            mapRadiusSlider.valueProperty().addListener(hostMapRadiusChangeListener);
            victoryPointsSlider.valueProperty().addListener(hostVictoryPointsChangeListener);
            updateSlidersFromSettings(gameSettings);
            gameSettings.mapTemplateProperty().addListener(mapTemplateChangeListener);

        } else {
            if (gameSettings != null) {
                // Listeners for members to react to host updates
                gameSettings.mapRadiusProperty().addListener(mapRadiusChangeListener);
                gameSettings.victoryPointsProperty().addListener(victoryPointsChangeListener);
                updateSlidersFromSettings(gameSettings);
                disableMapRadiusSlider(true);// disable sliders for member
                disableVictoryPointsSlider(true);
            }
            mapSelectorImageView.setDisable(true);
            mapSelectorVBox.setDisable(true);
        }

        mapSelectorImageView.setOnMouseClicked(this::handleMapSelectorClicked);
        mapSelectorVBox.setOnMouseClicked(this::handleMapSelectorClicked);
        colorPicker.setOnAction(this::handleColorPickerClicked);
        confirmButton.setOnAction(this::handleConfirmButtonClicked);
    }

    /*------ Handler - Methods ---------------------------------------------------------------------- */
    private void handleMapSelectorClicked(Event event) {
        MapSelectorWelcomeController controller = mapSelectorWelcomeControllerProvider.get();
        showDialog(overlayHBox, controller, Map.of("overlayHBox", overlayHBox), app);
    }

    private void handleConfirmButtonClicked(ActionEvent actionEvent) {
        Color selectedColor = colorPicker.getValue();
        if (selectedColor == null) return;

        String hexColor = toHex(selectedColor);

        if (blockedColors.contains(hexColor)) {
            imageInColor.setImage(paintImageInColor(ImageCache.get(Sprite.gran), Color.web("#808080")));
            confirmButton.setDisable(true);
            notificationHelper.showError("The color already taken by another player. Please choose a different one.");
            return;
        }

        if (gameSettings.getMapRadius() < 2 && isHost) {
            confirmButton.setDisable(true);
            notificationHelper.showError("Map radius must be greater than 2, otherwise the color won't be set.");
            return;
        }

        blockedColors.add(hexColor);

        if (onColorSelected != null) {
            onColorSelected.accept(hexColor);
        }

        if (gameSettings.getOnSettingsSelected() != null) {
            gameSettings.getOnSettingsSelected().accept(gameSettings);
        }

        confirmButton.setDisable(true);
        confirmButton.setStyle("-fx-text-fill: #ffffff;");
        disableVictoryPointsSlider(true);// lock again after confirmation
        disableMapRadiusSlider(true);
        mapSelectorVBox.setDisable(true);
        mapSelectorImageView.setDisable(true);
    }

    private void handleColorPickerClicked(ActionEvent actionEvent) {
        boolean templateExists = gameSettings.getMapTemplate() != null;
        if (isHost) {
            if (!templateExists) {
                disableMapRadiusSlider(false); // enable map radius slider
            }
            disableVictoryPointsSlider(false); // enable victory slider
            mapSelectorVBox.setDisable(false);
            mapSelectorImageView.setDisable(false);
        }

        Color selectedColor = colorPicker.getValue();
        if (selectedColor == null) {
            confirmButton.setDisable(true);
            return;
        }

        String hexColor = toHex(selectedColor);
        if (hexColor.equalsIgnoreCase("#808080")) {
            imageInColor.setImage(paintImageInColor(ImageCache.get(Sprite.gran), Color.web("#808080")));
            confirmButton.setDisable(true);
            notificationHelper.showError("The color gray is reserved. Please choose another color.");
            return;
        }

        if (isTooSimilar(selectedColor, blockedColors)) {
            imageInColor.setImage(paintImageInColor(ImageCache.get(Sprite.gran), Color.web("#808080")));
            confirmButton.setDisable(true);
            notificationHelper.showError("The color is too similar to one already chosen by another player. Please choose another color.");
            return;
        }

        imageInColor.setImage(paintImageInColor(ImageCache.get(Sprite.gran), Color.web(hexColor)));
        confirmButton.setStyle("-fx-background-color: #fcd596; -fx-text-fill: #040303;");
        confirmButton.setDisable(false);
    }

    public void disableMapRadiusSlider(boolean value) {
        mapRadiusSlider.setDisable(value);
        mapRadiusField.setDisable(value);
    }

    public void disableVictoryPointsSlider(boolean value) {
        victoryPointsSlider.setDisable(value);
        victoryPointsField.setDisable(value);
    }
    /*------ Handler - Methods ---------------------------------------------------------------------- */
    /*------ Helper - Methods ---------------------------------------------------------------------- */

    public void updateSlidersFromSettings(GameSettings settings) {
        if (mapRadiusSlider == null || victoryPointsSlider == null) {
            return;
        }
        mapRadiusSlider.setValue(settings.getMapRadius());
        mapRadiusField.setText(String.valueOf(settings.getMapRadius()));
        victoryPointsSlider.setValue(settings.getVictoryPoints());
        victoryPointsField.setText(String.valueOf(settings.getVictoryPoints()));
    }

    private boolean isTooSimilar(Color newColor, Set<String> existingColors) {
        for (String hex : existingColors) {
            Color existingColor = Color.web(hex);
            int rDiff = (int) Math.abs((newColor.getRed() - existingColor.getRed()) * 255);
            int gDiff = (int) Math.abs((newColor.getGreen() - existingColor.getGreen()) * 255);
            int bDiff = (int) Math.abs((newColor.getBlue() - existingColor.getBlue()) * 255);
            if ((rDiff + gDiff + bDiff) < 120) {
                return true;
            }
        }
        return false;
    }

    public void setMembers(List<GameMemberVM> members) {
        blockedColors.clear();
        for (GameMemberVM member : members) {
            String color = member.getColor();
            if (color != null && !color.isBlank()) {
                blockedColors.add(color);
            }
        }
    }

    private String toHex(Color color) {
        int r = (int) Math.round(color.getRed() * 255);
        int g = (int) Math.round(color.getGreen() * 255);
        int b = (int) Math.round(color.getBlue() * 255);
        return String.format("#%02x%02x%02x", r, g, b);
    }

    public void resetBlockedList() {
        blockedColors.clear();
    }

    public void setIsHost(boolean isHost) {
        this.isHost = isHost;
    }

    public void setIsSpectator(boolean isSpectator) {
        this.isSpectator = isSpectator;
    }
    /*------ Helper - Methods ---------------------------------------------------------------------- */

    public void destroy() {
        gameSettings.mapTemplateProperty().removeListener(mapTemplateChangeListener);
        gameSettings.mapRadiusProperty().removeListener(mapRadiusChangeListener);
        gameSettings.victoryPointsProperty().removeListener(victoryPointsChangeListener);
        mapRadiusSlider.valueProperty().removeListener(hostMapRadiusChangeListener);
        victoryPointsSlider.valueProperty().removeListener(hostVictoryPointsChangeListener);
    }

}