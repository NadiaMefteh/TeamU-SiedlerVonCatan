package de.uniks.stp25.controller.sub;

import de.uniks.stp25.App;
import de.uniks.stp25.ControllerTest;
import de.uniks.stp25.model.InGamePlayer;
import de.uniks.stp25.service.InGameService;
import de.uniks.stp25.util.NotificationHelper;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.testfx.util.WaitForAsyncUtils;

import javax.inject.Inject;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Consumer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.mockito.Mockito.*;
public class HarborConfirmationDialogTest extends ControllerTest {
    @Inject
    HarborConfirmationDialog harborConfirmationDialog;
    @Inject
    App app;
    @Mock
    InGameService inGameService;
    @Mock
    NotificationHelper notificationHelper;
    @Override
    public void start(Stage stage) throws Exception {
        super.start(stage);
        testComponent.inject(this);
        harborConfirmationDialog.inGameService = inGameService;
        harborConfirmationDialog.notificationHelper = notificationHelper;
        app.start(stage);
        stage.requestFocus();
    }

    @SuppressWarnings("unchecked")
    @Test
    public void testOnRender() {
        // Testet, ob der Bestätigungsdialog die erwartete Textanzeige rendert.

        HBox parent = new HBox();
        String harborType = "wool";
        int tradeRate = 2;
        Consumer<Boolean> mockConsumer = mock(Consumer.class);
        app.show(harborConfirmationDialog, Map.of(
                "parent", parent,
                "harborType", harborType,
                "tradeRate", tradeRate,
                "onConfirmation", mockConsumer
        ));
        WaitForAsyncUtils.waitForFxEvents();
        String expectedText = "DO YOU WANT TO TRADE\nWITH THIS SPECIFIC\nHARBOR? YOU'LL HAVE\nTO GIVE 2 PEACOCK\nIN ORDER TO TRADE HERE";
        assertEquals(expectedText, harborConfirmationDialog.confirmationText.getText());
    }
    @Test
    public void testOnDecline() {
        // Testet, ob bei "Ablehnen" der Callback korrekt ausgelöst und das UI ausgeblendet wird.

        HBox parent = new HBox();
        parent.setVisible(true);
        AtomicReference<Boolean> callbackResult = new AtomicReference<>();
        Consumer<Boolean> onConfirmation = callbackResult::set;
        app.show(harborConfirmationDialog, Map.of(
                "parent", parent,
                "harborType", "ore",
                "tradeRate", 2,
                "onConfirmation", onConfirmation
        ));
        WaitForAsyncUtils.waitForFxEvents();
        clickOn(harborConfirmationDialog.declineButton);
        WaitForAsyncUtils.waitForFxEvents();
        assertFalse(callbackResult.get(), "Callback should be called with false.");
        assertFalse(parent.isVisible(), "Parent container should be hidden.");
        verifyNoInteractions(inGameService);
        verifyNoInteractions(notificationHelper); 
    }
    @Test
    public void testOnAcceptSuccess() {
        // Testet, ob bei ausreichenden Ressourcen der Handel akzeptiert und korrekt verarbeitet wird.

        HBox parent = new HBox();
        parent.setVisible(true);
        AtomicReference<Boolean> callbackResult = new AtomicReference<>();
        Consumer<Boolean> onConfirmation = callbackResult::set;
        InGamePlayer mockPlayer = new InGamePlayer();
        mockPlayer.resourceProperty().put("wool", 2);
        when(inGameService.getPlayer()).thenReturn(mockPlayer);
        app.show(harborConfirmationDialog, Map.of(
                "parent", parent,
                "harborType", "wool",
                "tradeRate", 2,
                "onConfirmation", onConfirmation
        ));
        WaitForAsyncUtils.waitForFxEvents();
        clickOn(harborConfirmationDialog.acceptButton);
        WaitForAsyncUtils.waitForFxEvents();
        assertEquals(true, callbackResult.get(), "Should accept the trade");
        assertFalse(parent.isVisible(), "Dialog should be closed");
    }
}