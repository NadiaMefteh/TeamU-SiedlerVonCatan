package de.uniks.stp25.controller.sub;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.testfx.framework.junit5.ApplicationExtension;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

import de.uniks.stp25.App;
import de.uniks.stp25.service.InGameService;
import org.fulib.fx.controller.Subscriber;
import javafx.collections.ObservableMap;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.text.Text;
import jakarta.inject.Provider;
import io.reactivex.rxjava3.core.Observable;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

@ExtendWith(ApplicationExtension.class)
public class DiscardCardSubComponentTest {
    @Mock
    private App app;
    @Mock
    private Provider<ResourceCardSubComponent> resourceCardSubComponentProvider;
    @Mock
    private Subscriber subscriber;
    @Mock
    private InGameService inGameService;
    @Mock
    private ObservableMap<String, Integer> resourceMap;
    @Mock
    private HBox parent;
    private Button confirmButton;
    private Text discardText;
    private HBox resourceCardBox;
    private DiscardCardSubComponent discardCardSubComponent;

    @SuppressWarnings("resource")
    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        confirmButton = new Button();
        discardText = new Text();
        resourceCardBox = new HBox();
        discardCardSubComponent = new DiscardCardSubComponent();
        discardCardSubComponent.app = app;
        discardCardSubComponent.resourceCardSubComponentProvider = resourceCardSubComponentProvider;
        discardCardSubComponent.subscriber = subscriber;
        discardCardSubComponent.inGameService = inGameService;
        discardCardSubComponent.resourceMap = resourceMap;
        discardCardSubComponent.parent = parent;
        discardCardSubComponent.confirmButton = confirmButton;
        discardCardSubComponent.discardText = discardText;
        discardCardSubComponent.resourceCardBox = resourceCardBox;
    }
    @SuppressWarnings("unchecked")
    @Test
    void testComponentRendersResourceCardsSuccessfully() {
        // Testet, ob beim Rendern fünf ResourceCard-Komponenten korrekt erstellt und angezeigt werden.
        when(resourceCardSubComponentProvider.get()).thenAnswer(invocation -> {
            ResourceCardSubComponent realCard = new ResourceCardSubComponent();
            realCard.selectorTextField = new TextField("0");
            realCard.resourceNameLabel = new javafx.scene.control.Label();
            realCard.resourceCountLabel = new javafx.scene.control.Label();
            realCard.resourceImage = new javafx.scene.image.ImageView();
            realCard.rootPane = new javafx.scene.layout.AnchorPane();
            return realCard;
        });
        when(app.initAndRender(any(ResourceCardSubComponent.class), any(Map.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        discardCardSubComponent.onRender();
        verify(resourceCardSubComponentProvider, times(5)).get();
        verify(app, times(5)).initAndRender(any(ResourceCardSubComponent.class), any(Map.class));
        assertEquals(5, resourceCardBox.getChildren().size());
    }
    @SuppressWarnings("unchecked")
    @Test
    void testSuccessfulCardDiscardOperation() {
        // Prüft, ob das Karten-Abwerfen korrekt ausgelöst und an den Service übergeben wird.
        Observable<Object> mockObservable = Observable.just(new Object());
        when(inGameService.discardCards(any(HashMap.class))).thenReturn(mockObservable);
        discardCardSubComponent.onConfirmClick();
        verify(inGameService).discardCards(any(HashMap.class));
        verify(subscriber).subscribe(eq(mockObservable), any(), any());
    }

    @Test
    void testCorrectDiscardAmountCalculation() {
        // Validiert die Berechnung der abzuwerfenden Karten basierend auf den Ressourcen im Besitz.

        when(resourceMap.getOrDefault("grain", 0)).thenReturn(4);
        when(resourceMap.getOrDefault("brick", 0)).thenReturn(2);
        when(resourceMap.getOrDefault("ore", 0)).thenReturn(3);
        when(resourceMap.getOrDefault("lumber", 0)).thenReturn(1);
        when(resourceMap.getOrDefault("wool", 0)).thenReturn(2);
        discardCardSubComponent.update();
        assertEquals("You must discard 6 cards", discardText.getText());
    }

    @Test
    void testConfirmButtonDisabledWithIncorrectSelection() {
        // Überprüft, ob der Bestätigungs-Button deaktiviert ist, wenn die falsche Anzahl Karten ausgewählt ist.

        when(resourceMap.getOrDefault(anyString(), eq(0))).thenReturn(2);
        discardCardSubComponent.update();
        assertTrue(confirmButton.isDisabled());
    }
    @SuppressWarnings("unchecked")
    @Test
    void testHandlesDiscardServiceFailureGracefully() {
        // Testet die Fehlerbehandlung, wenn der Discard-Service einen Fehler zurückgibt.

        Observable<Object> mockObservable = Observable.error(new RuntimeException("Service failure"));
        when(inGameService.discardCards(any(HashMap.class))).thenReturn(mockObservable);
        discardCardSubComponent.onConfirmClick();
        verify(inGameService).discardCards(any(HashMap.class));
        verify(subscriber).subscribe(eq(mockObservable), any(), any());
    }
    @SuppressWarnings("unchecked")
    @Test
    void testProperCleanupWithEmptyResourceMaps() {
        // Stellt sicher, dass Ressourcen korrekt bereinigt werden (z.B. beim onDestroy).

        List<ResourceCardSubComponent> createdCards = new ArrayList<>();
        when(resourceCardSubComponentProvider.get()).thenAnswer(invocation -> {
            ResourceCardSubComponent realCard = new ResourceCardSubComponent();
            realCard.selectorTextField = new TextField("0");
            createdCards.add(realCard);
            return realCard;
        });
        when(app.initAndRender(any(ResourceCardSubComponent.class), any(Map.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        discardCardSubComponent.onRender();
        discardCardSubComponent.onDestroy();
        assertEquals(5, createdCards.size(), "Es sollten 5 ResourceCard-Komponenten erstellt worden sein.");
        for (ResourceCardSubComponent card : createdCards) {
            verify(app).destroy(card);
        }
        verify(subscriber).dispose();
    }
}
