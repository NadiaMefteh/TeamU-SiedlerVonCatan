package de.uniks.stp25.controller.sub;

import de.uniks.stp25.ControllerTest;
import javafx.application.Platform;
import javafx.stage.Stage;
import org.junit.jupiter.api.Test;
import org.testfx.util.WaitForAsyncUtils;

import javax.inject.Inject;

import static org.junit.jupiter.api.Assertions.*;

public class AutoLoginDialogSubComponentTest extends ControllerTest {

    @Inject
    AutoLoginDialogSubComponent autoLoginDialogSubComponent;

    @Override
    public void start(Stage stage) throws Exception {
        super.start(stage);
        testComponent.inject(this);
        app.start(stage);
        app.show(autoLoginDialogSubComponent);
        stage.requestFocus();
    }

    @Test
    public void testInitialState() {
        assertEquals("You are logged in automatically", autoLoginDialogSubComponent.titleText.getText());
        assertEquals("Please wait", autoLoginDialogSubComponent.subtitleText.getText());
        assertFalse(autoLoginDialogSubComponent.toLoginButton.isVisible(), "Der 'Go to login'-Button sollte anfangs unsichtbar sein.");
    }

    @Test
    public void testUpdateMethod() {
        Platform.runLater(() -> autoLoginDialogSubComponent.update());
        WaitForAsyncUtils.waitForFxEvents();
        assertEquals("Autologin failed", autoLoginDialogSubComponent.titleText.getText());
        assertEquals("Please login with your credentials.", autoLoginDialogSubComponent.subtitleText.getText());
        assertTrue(autoLoginDialogSubComponent.toLoginButton.isVisible(), "Der 'Go to login'-Button sollte nach dem Update sichtbar sein.");
    }

    @Test
    public void testOnToLoginClick() {
        assertTrue(autoLoginDialogSubComponent.isVisible(), "Die Komponente sollte anfangs sichtbar sein.");
        Platform.runLater(() -> autoLoginDialogSubComponent.update());
        WaitForAsyncUtils.waitForFxEvents();
        clickOn(autoLoginDialogSubComponent.toLoginButton);
        WaitForAsyncUtils.waitForFxEvents();
        assertFalse(autoLoginDialogSubComponent.isVisible(), "Die Komponente sollte nach dem Klick auf den Button unsichtbar sein.");
    }
}