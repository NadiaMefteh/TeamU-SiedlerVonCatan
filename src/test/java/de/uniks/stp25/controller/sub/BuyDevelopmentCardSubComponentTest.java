package de.uniks.stp25.controller.sub;

import de.uniks.stp25.App;
import de.uniks.stp25.ControllerTest;
import de.uniks.stp25.model.dto.rx.MoveResponseDTO;
import de.uniks.stp25.service.InGameService;
import de.uniks.stp25.util.NotificationHelper;
import io.reactivex.rxjava3.core.Observable;
import javafx.application.Platform;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import javafx.util.Callback;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.testfx.util.WaitForAsyncUtils;

import javax.inject.Inject;
import javax.inject.Provider;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

public class BuyDevelopmentCardSubComponentTest extends ControllerTest {
    @Inject
    BuyDevelopmentCardSubComponent buyDevelopmentCardSubComponent;
    @Inject
    App app;
    @Mock
    InGameService inGameService;
    @Mock
    Provider<ObtainDevelopmentCardSubComponent> obtainDevCardProvider;
    @Mock
    NotificationHelper notificationHelper;

    @Override
    public void start(Stage stage) throws Exception {
        super.start(stage);
        testComponent.inject(this);
        buyDevelopmentCardSubComponent.inGameService = inGameService;
        buyDevelopmentCardSubComponent.obtainDevCardProvider = obtainDevCardProvider;
        buyDevelopmentCardSubComponent.notificationHelper = notificationHelper;
        buyDevelopmentCardSubComponent.app = app;
        app.start(stage);
        stage.requestFocus();
    }

    @Test
    public void testOnCancelClicked() {
        // Testet, ob der Dialog korrekt geschlossen wird, wenn der Nutzer "Nein" klickt.
        AtomicBoolean callbackCalled = new AtomicBoolean(false);
        Callback<BuyDevelopmentCardSubComponent, Void> closeCallback = component -> {
            callbackCalled.set(true);
            return null;
        };
        Platform.runLater(() -> {
            app.show(buyDevelopmentCardSubComponent, Map.of("closeCallback", closeCallback));
        });
        WaitForAsyncUtils.waitForFxEvents();
        clickOn(buyDevelopmentCardSubComponent.noButton);
        WaitForAsyncUtils.waitForFxEvents();
        assertTrue(callbackCalled.get(), "Der closeCallback sollte aufgerufen worden sein.");
    }

    @Test
    public void testOnConfirmClicked_Success() {
        // Testet den erfolgreichen Kauf einer Entwicklungskarte inklusive Anzeige des Resultatdialogs.
        AtomicBoolean callbackCalled = new AtomicBoolean(false);
        Callback<BuyDevelopmentCardSubComponent, Void> closeCallback = component -> {
            callbackCalled.set(true);
            return null;
        };
        StackPane parentPane = new StackPane();
        MoveResponseDTO moveResponse = new MoveResponseDTO(null, null, "game123", "user123", "build", 0, null, null, null, null, null);
        when(inGameService.buyDevelopmentCard(anyString())).thenReturn(Observable.just(moveResponse));
        when(inGameService.getGameID()).thenReturn("game123");
        de.uniks.stp25.model.dto.DevelopmentCardDTO devCard = new de.uniks.stp25.model.dto.DevelopmentCardDTO("knight", false, false);
        de.uniks.stp25.model.dto.rx.PlayerResponseDTO updatedPlayer = new de.uniks.stp25.model.dto.rx.PlayerResponseDTO("game123", "user123", "blue", true, 0, new HashMap<>(), new HashMap<>(), 0, 0, false, false, null, List.of(devCard), 0);
        when(inGameService.fetchOwnPlayer()).thenReturn(Observable.just(updatedPlayer));
        ObtainDevelopmentCardSubComponent obtainCardDialog = new ObtainDevelopmentCardSubComponent();
        when(obtainDevCardProvider.get()).thenReturn(obtainCardDialog);
        doReturn(obtainCardDialog).when(app).initAndRender(any(ObtainDevelopmentCardSubComponent.class), anyMap());
        Platform.runLater(() -> {
            app.show(buyDevelopmentCardSubComponent, Map.of("parent", parentPane, "closeCallback", closeCallback));
        });
        WaitForAsyncUtils.waitForFxEvents();
        clickOn(buyDevelopmentCardSubComponent.yesButton);
        WaitForAsyncUtils.waitForFxEvents();
        assertTrue(callbackCalled.get(), "Der closeCallback sollte aufgerufen worden sein.");
        verify(inGameService).buyDevelopmentCard("game123");
        verify(inGameService).fetchOwnPlayer();
        verify(app).initAndRender(eq(obtainCardDialog), argThat(map -> map.get("parent") == parentPane && "knight".equals(map.get("cardType"))));
        assertTrue(parentPane.getChildren().contains(obtainCardDialog), "Der neue Dialog sollte dem Parent-Container hinzugefügt worden sein.");
    }

    @Test
    public void testOnConfirmClicked_Failure() {
        // Testet den Fall, dass der Kartenerwerb fehlschlägt (z.B. wegen Netzwerkfehler).

        AtomicBoolean callbackCalled = new AtomicBoolean(false);
        Callback<BuyDevelopmentCardSubComponent, Void> closeCallback = component -> {
            callbackCalled.set(true);
            return null;
        };
        StackPane parentPane = new StackPane();
        RuntimeException genericError = new RuntimeException("Netzwerkfehler");
        when(inGameService.buyDevelopmentCard(anyString())).thenReturn(Observable.error(genericError));
        when(inGameService.getGameID()).thenReturn("game123");
        Platform.runLater(() -> {
            app.show(buyDevelopmentCardSubComponent, Map.of("parent", parentPane, "closeCallback", closeCallback));
        });
        WaitForAsyncUtils.waitForFxEvents();
        clickOn(buyDevelopmentCardSubComponent.yesButton);
        WaitForAsyncUtils.waitForFxEvents();
        assertTrue(callbackCalled.get(), "Der closeCallback sollte auch bei einem Fehler aufgerufen werden.");
        verify(inGameService).buyDevelopmentCard("game123");
        verify(notificationHelper).showError(contains("Couldn't buy a card"));
        verify(obtainDevCardProvider, never()).get();
        assertTrue(parentPane.getChildren().isEmpty(), "Bei einem Fehler sollte kein neuer Dialog angezeigt werden.");
    }
}
