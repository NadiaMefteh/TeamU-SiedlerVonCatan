package de.uniks.stp25.controller.sub;

import de.uniks.stp25.App;
import de.uniks.stp25.ControllerTest;
import de.uniks.stp25.utils.TestSubscriber;
import javafx.application.Platform;
import javafx.scene.image.ImageView;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.testfx.util.WaitForAsyncUtils;

import javax.inject.Inject;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

import static org.junit.jupiter.api.Assertions.*;

public class BaseGameLobbyControllerTest extends ControllerTest {
    BaseGameLobbyController baseGameLobbyController;

    @Inject
    App app;
    TestSubscriber subscriber;

    @BeforeEach
    void setUp() {
        subscriber = new TestSubscriber();
        baseGameLobbyController = new BaseGameLobbyController(app, subscriber);
        baseGameLobbyController.colorImageView = new ImageView();
    }
    @Test
    public void testSetSelectedColor_WithValidColor() {
        Platform.runLater(() -> baseGameLobbyController.setSelectedColor("#FF0000"));
        WaitForAsyncUtils.waitForFxEvents();

        assertNotNull(baseGameLobbyController.colorImageView.getImage(), "Das Bild sollte nach dem Setzen einer gültigen Farbe nicht null sein.");
    }

    @Test
    public void testSetSelectedColor_WithNullColor() {
        Platform.runLater(() -> baseGameLobbyController.setSelectedColor("#00FF00"));
        WaitForAsyncUtils.waitForFxEvents();
        assertNotNull(baseGameLobbyController.colorImageView.getImage());
        Platform.runLater(() -> baseGameLobbyController.setSelectedColor(null));
        WaitForAsyncUtils.waitForFxEvents();
        assertNull(baseGameLobbyController.colorImageView.getImage(), "Das Bild sollte nach dem Setzen von null als Farbe null sein.");
    }
    @Test
    public void testSetSelectedColor_WithInvalidColor() {
        PrintStream originalErr = System.err;
        ByteArrayOutputStream errContent = new ByteArrayOutputStream();
        System.setErr(new PrintStream(errContent));
        Platform.runLater(() -> baseGameLobbyController.setSelectedColor("dies-ist-keine-farbe"));
        WaitForAsyncUtils.waitForFxEvents();
        assertNull(baseGameLobbyController.colorImageView.getImage(), "Das Bild sollte bei einer ungültigen Farbe null sein.");
        assertTrue(errContent.toString().contains("Invalid color"), "Es sollte eine Fehlermeldung für die ungültige Farbe ausgegeben werden.");
        System.setErr(originalErr);
    }
    @Test
    public void testSetSelectedColor_WithNullImageView() {
        baseGameLobbyController.colorImageView = null;
        assertDoesNotThrow(() -> {
            Platform.runLater(() -> baseGameLobbyController.setSelectedColor("#0000FF"));
            WaitForAsyncUtils.waitForFxEvents();
        });
    }
    @Test
    public void testDestroy() {
        assertFalse(subscriber.isDisposed());

        baseGameLobbyController.destroy();

        assertTrue(subscriber.isDisposed(), "Der Subscriber sollte nach dem Aufruf von destroy() beendet sein.");
    }
}