package de.uniks.stp25.controller.sub;

import de.uniks.stp25.App;
import de.uniks.stp25.model.GameMemberVM;
import de.uniks.stp25.model.GameSettings;
import de.uniks.stp25.model.dto.rx.MemberResponseDTO;
import de.uniks.stp25.model.dto.rx.UserResponseDTO;
import de.uniks.stp25.util.NotificationHelper;
import javafx.application.Platform;
import javafx.embed.swing.JFXPanel;
import javafx.scene.control.Button;
import javafx.scene.control.ColorPicker;
import javafx.scene.control.Slider;
import javafx.scene.control.TextField;
import javafx.scene.image.ImageView;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import org.fulib.fx.controller.Subscriber;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.testfx.util.WaitForAsyncUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class SettingsControllerTest { // only logic. UI-Tests have to follow...

    private SettingsController controller;
    private NotificationHelper notificationHelper;
    private GameSettings gameSettings;
    private App app;
    private Subscriber subscriber;

    // JavaFX initialization for headless testing
    static {
        new JFXPanel();
    }

    @BeforeEach
    public void setUp() {
        app = mock(App.class);
        notificationHelper = mock(NotificationHelper.class);
        gameSettings = new GameSettings();

        if(subscriber != null) subscriber.dispose();
        subscriber = new Subscriber();
        controller = new SettingsController();
        controller.notificationHelper = notificationHelper;
        controller.gameSettings = gameSettings;

        controller.colorPicker = new ColorPicker();
        controller.imageInColor = new ImageView();
        controller.confirmButton = new Button();
        controller.mapRadiusSlider = new Slider(2, 10, 2);
        controller.mapRadiusField = new TextField();
        controller.victoryPointsSlider = new Slider(2, 20, 10);
        controller.victoryPointsField = new TextField();
        controller.mapSelectorImageView = new ImageView();
        controller.mapSelectorVBox = new VBox();
    }

    @Test
    public void testHostColorSelectionAndConfirmation() {
        controller.isHost = true;
        AtomicReference<String> selectedColor = new AtomicReference<>();
        AtomicReference<GameSettings> selectedSettings = new AtomicReference<>();
        controller.setOnColorSelected(selectedColor::set);
        gameSettings.setOnSettingsSelected(selectedSettings::set);

        controller.initialize();

        // Simulate picking a valid color
        Color validColor = Color.web("#ff0000");
        controller.colorPicker.setValue(validColor);
        controller.colorPicker.getOnAction().handle(null);

        assertFalse(controller.confirmButton.isDisable());

        // Simulate clicking confirm
        controller.confirmButton.getOnAction().handle(null);

        assertEquals("#ff0000", selectedColor.get());
        assertEquals(gameSettings, selectedSettings.get());
        assertTrue(controller.confirmButton.isDisable());
    }

    @Test
    public void testMemberReceivesHostSettingsUpdates() {
        controller.isHost = false;
        controller.gameSettings = gameSettings;
        controller.mapRadiusSlider.setValue(2);
        controller.victoryPointsSlider.setValue(10);
        controller.mapRadiusField.setText("2");
        controller.victoryPointsField.setText("10");

        controller.initialize();

        // Simulate changes from host
        gameSettings.setMapRadius(5);
        gameSettings.setVictoryPoints(15);

        assertEquals(5, controller.mapRadiusSlider.getValue());
        assertEquals("5", controller.mapRadiusField.getText());
        assertEquals(15, controller.victoryPointsSlider.getValue());
        assertEquals("15", controller.victoryPointsField.getText());
        assertTrue(controller.mapRadiusSlider.isDisable());
        assertTrue(controller.victoryPointsSlider.isDisable());
    }

    @Test
    public void testSpectatorControlsAreDisabled() {
        controller.isSpectator = true;
        controller.initialize();

        assertTrue(controller.colorPicker.isDisable());
        assertTrue(controller.confirmButton.isDisable());
        assertTrue(controller.mapRadiusSlider.isDisable());
        assertTrue(controller.mapRadiusField.isDisable());
        assertTrue(controller.victoryPointsSlider.isDisable());
        assertTrue(controller.victoryPointsField.isDisable());
    }

    @Test
    public void testReservedGrayColorSelection() {
        controller.isHost = true;
        controller.initialize();

        controller.colorPicker.setValue(Color.web("#808080"));
        controller.colorPicker.getOnAction().handle(null);

        assertTrue(controller.confirmButton.isDisable());
        verify(notificationHelper).showError(contains("gray is reserved"));
    }

    @Test
    public void testTooSimilarColorSelection() {
        controller.isHost = true;
        controller.setMembers(List.of(makeMember("#ff0000")));
        controller.initialize();

        // Color very close to #ff0000
        Color similarColor = Color.web("#ff0010");
        controller.colorPicker.setValue(similarColor);
        controller.colorPicker.getOnAction().handle(null);

        assertTrue(controller.confirmButton.isDisable());
        verify(notificationHelper).showError(contains("too similar"));
    }

    @Test
    public void testHostConfirmWithInvalidMapRadius() {
        controller.isHost = true;
        controller.initialize();

        controller.colorPicker.setValue(Color.web("#00ff00"));
        controller.colorPicker.getOnAction().handle(null);

        controller.gameSettings.setMapRadius(1); // invalid
        controller.confirmButton.getOnAction().handle(null);

        assertTrue(controller.confirmButton.isDisable());
        verify(notificationHelper).showError(contains("Map radius must be greater than 2"));
    }

    @Test
    public void testBlockedColorsUpdatedOnSetMembers() {
        List<GameMemberVM> members = new ArrayList<>();
        members.add(makeMember("#123456"));
        members.add(makeMember("#abcdef"));
        controller.setMembers(members);

        // Try to select a blocked color
        controller.isHost = true;
        controller.initialize();
        controller.colorPicker.setValue(Color.web("#123456"));
        controller.colorPicker.getOnAction().handle(null);

        controller.confirmButton.getOnAction().handle(null);

        verify(notificationHelper).showError(contains("already taken"));
        assertTrue(controller.confirmButton.isDisable());
    }

    @Test
    public void testConfirmWithNoColorSelected() {
        controller.isHost = true;
        AtomicBoolean colorCallbackCalled = new AtomicBoolean(false);
        AtomicBoolean settingsCallbackCalled = new AtomicBoolean(false);
        controller.setOnColorSelected(c -> colorCallbackCalled.set(true));
        gameSettings.setOnSettingsSelected(gs -> settingsCallbackCalled.set(true));
        controller.initialize();

        controller.colorPicker.setValue(null);
        controller.confirmButton.getOnAction().handle(null);

        assertTrue(controller.confirmButton.isDisable());
        assertFalse(colorCallbackCalled.get());
        assertFalse(settingsCallbackCalled.get());
    }

    @Test
    public void testHostSliderUpdatesTriggerSettingsCallback() {
        controller.isHost = true;
        AtomicReference<GameSettings> callbackSettings = new AtomicReference<>();
        gameSettings.setOnSettingsSelected(callbackSettings::set);
        controller.initialize();

        controller.mapRadiusSlider.setValue(4);
        controller.mapRadiusSlider.valueChangingProperty().set(false);
        controller.mapRadiusSlider.valueProperty().set(4);

        controller.victoryPointsSlider.setValue(12);
        controller.victoryPointsSlider.valueChangingProperty().set(false);
        controller.victoryPointsSlider.valueProperty().set(12);

        assertEquals(4, controller.gameSettings.getMapRadius());
        assertEquals(12, controller.gameSettings.getVictoryPoints());
        assertEquals(controller.gameSettings, callbackSettings.get());
    }

    @Test
    public void testConfirmWithBlockedColorSelection() {
        controller.isHost = true;
        controller.setMembers(List.of(makeMember("#00ff00")));
        controller.initialize();

        controller.colorPicker.setValue(Color.web("#00ff00"));
        controller.colorPicker.getOnAction().handle(null);

        controller.confirmButton.getOnAction().handle(null);

        verify(notificationHelper).showError(contains("already taken"));
        assertTrue(controller.confirmButton.isDisable());
    }

    @Test
    public void testResetBlockedListClearsBlockedColors() {
        controller.setMembers(List.of(makeMember("#123456")));
        controller.resetBlockedList();

        controller.isHost = true;
        controller.initialize();
        controller.colorPicker.setValue(Color.web("#123456"));
        controller.colorPicker.getOnAction().handle(null);

        assertFalse(controller.confirmButton.isDisable());
    }

    @Test
    public void testSetMembersIgnoresNullOrBlankColors() {
        GameMemberVM member1 = makeMember(null);
        GameMemberVM member2 = makeMember("");
        GameMemberVM member3 = makeMember("   ");
        controller.setMembers(List.of(member1, member2, member3));

        controller.isHost = true;
        controller.initialize();
        controller.colorPicker.setValue(Color.web("#ff00ff"));
        controller.colorPicker.getOnAction().handle(null);

        assertFalse(controller.confirmButton.isDisable());
    }
    @Test
    public void testUpdateSlidersFromSettings() {
        GameSettings settings = new GameSettings();
        settings.setMapRadius(5);
        settings.setVictoryPoints(12);

        Platform.runLater(() -> controller.updateSlidersFromSettings(settings));
        WaitForAsyncUtils.waitForFxEvents();
        assertEquals(5.0, controller.mapRadiusSlider.getValue(), "Der Map-Radius-Slider wurde nicht korrekt gesetzt.");
        assertEquals("5", controller.mapRadiusField.getText(), "Das Map-Radius-Feld wurde nicht korrekt gesetzt.");
        assertEquals(12.0, controller.victoryPointsSlider.getValue(), "Der Siegpunkte-Slider wurde nicht korrekt gesetzt.");
        assertEquals("12", controller.victoryPointsField.getText(), "Das Siegpunkte-Feld wurde nicht korrekt gesetzt.");
    }
    @Test
    public void testUpdateSliders_WithNullComponents() {
        controller.mapRadiusSlider = null;
        controller.victoryPointsSlider = null;
        GameSettings settings = new GameSettings();

        assertDoesNotThrow(() -> {
            Platform.runLater(() -> controller.updateSlidersFromSettings(settings));
            WaitForAsyncUtils.waitForFxEvents();
        });
    }

    private GameMemberVM makeMember(String color) {
        return new GameMemberVM(new MemberResponseDTO("createdAt", "updatedAt", "gameID",
                "user", false, color, false),
                new UserResponseDTO("createdAt", "updatedAt", "user", "username",
                        "online", "avatar"));
    }
}
