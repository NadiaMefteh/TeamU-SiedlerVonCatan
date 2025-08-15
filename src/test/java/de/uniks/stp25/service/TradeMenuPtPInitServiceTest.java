package de.uniks.stp25.service;

import de.uniks.stp25.model.InGamePlayer;
import de.uniks.stp25.model.dto.rx.MoveResponseDTO;
import de.uniks.stp25.network.REST.PioneersApiService;
import de.uniks.stp25.util.NotificationHelper;
import io.reactivex.rxjava3.core.Observable;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.collections.FXCollections;
import javafx.collections.MapChangeListener;
import javafx.collections.ObservableMap;
import org.fulib.fx.controller.Subscriber;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.testfx.framework.junit5.ApplicationTest;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.time.Duration;
import java.util.HashMap;

import static de.uniks.stp25.util.Constants.ACTION_BUILD;
import static de.uniks.stp25.util.Constants.RESOURCES_MAP;
import static de.uniks.stp25.utils.TestUtils.injectPrivateField;
import static org.awaitility.Awaitility.await;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class TradeMenuPtPInitServiceTest extends ApplicationTest {

    private Subscriber subscriber;
    private TradeMenuPtPInitService service;
    private InGameService inGameService;
    private PioneersApiService pioneersApiService;
    private NotificationHelper notificationHelper;
    private ObservableMap<String, Integer> resourceMap;
    private ObservableMap<String, Integer> possibleOfferResourceMap;
    private ObservableMap<String, Integer> selectedOfferResourceMap;
    private ObservableMap<String, Integer> selectedDemandResourceMap;
    private HashMap<String, Integer> referenceResourceMap;

    @BeforeEach
    public void setUp() {
        if (subscriber != null) subscriber.dispose();
        subscriber = new Subscriber();

        inGameService = mock(InGameService.class);
        pioneersApiService = mock(PioneersApiService.class);
        notificationHelper = mock(NotificationHelper.class);

        // Setup a fake resource map with some resources
        resourceMap = FXCollections.observableHashMap();
        for (String resource : RESOURCES_MAP.keySet()) {
            resourceMap.put(resource, 2);
        }

        // Mock getOwnPlayer().resourceProperty()
        InGamePlayer ownPlayer = mock(InGamePlayer.class);
        when(inGameService.getOwnPlayer()).thenReturn(ownPlayer);
        when(ownPlayer.resourceProperty()).thenReturn(resourceMap);

        service = new TradeMenuPtPInitService(inGameService);
        service.pioneersApiService = pioneersApiService;
        service.notificationHelper = notificationHelper;

        selectedOfferResourceMap = FXCollections.observableHashMap();
        selectedDemandResourceMap = FXCollections.observableHashMap();
        referenceResourceMap = new HashMap<>(resourceMap);
        possibleOfferResourceMap = FXCollections.observableMap(referenceResourceMap);
        injectPrivateField(service, "possibleOfferResourceMap", possibleOfferResourceMap);
        injectPrivateField(service, "selectedOfferResourceMap", selectedOfferResourceMap);
        injectPrivateField(service, "selectedDemandResourceMap", selectedDemandResourceMap);
        injectPrivateField(service, "referenceResourceMap", referenceResourceMap);
    }

    @Test
    public void testAddToOfferWithSufficientResources() {
        String resource = RESOURCES_MAP.keySet().iterator().next();
        IntegerProperty amount = new SimpleIntegerProperty(0);

        boolean result = service.addToOffer(resource, amount);

        assertTrue(result);
        assertEquals(1, amount.get());
    }

    @Test
    public void testInitiateTradeWithValidConditions() {
        // Setup: Add an offer and a demand for a resource
        String offerResource = "lumber";
        String demandResource = "brick";
        IntegerProperty offerAmount = new SimpleIntegerProperty(0);
        IntegerProperty demandAmount = new SimpleIntegerProperty(0);
        service.addToOffer(offerResource, offerAmount);
        service.addToDemand(demandResource, demandAmount);

        BooleanProperty cancelClicked = new SimpleBooleanProperty(false);
        BooleanProperty tradeClicked = new SimpleBooleanProperty(false);

        // Mock game ID
        when(inGameService.getGameID()).thenReturn("678");
        // Mock createMove to return
        MoveResponseDTO moveResponseDTO = new MoveResponseDTO("123", "456", "678",
                "111", ACTION_BUILD, 0, null, null, null, null, null); // 11. Argument hinzugefügt
        when(pioneersApiService.createMove(anyString(), any())).thenReturn(Observable.just(moveResponseDTO));

        service.initiateTrade(cancelClicked, tradeClicked, subscriber);

        await().atMost(Duration.ofSeconds(2)).until(tradeClicked::get);
        assertTrue(tradeClicked.get());
    }

    @Test
    public void testResetServiceRestoresState() {
        // Add some offers and demands
        String resource = RESOURCES_MAP.keySet().iterator().next();
        IntegerProperty offerAmount = new SimpleIntegerProperty(0); // Start bei 0
        IntegerProperty demandAmount = new SimpleIntegerProperty(0); // Start bei 0

        service.addToOffer(resource, offerAmount); // wird zu 1
        service.addToDemand(resource, demandAmount); // wird zu 1

        service.resetService();

        // After reset, selectedOfferResourceMap and selectedDemandResourceMap should be empty
        assertTrue(selectedOfferResourceMap.isEmpty());
        assertTrue(selectedDemandResourceMap.isEmpty());
        // possibleOfferResourceMap should match resourceMap
        for (String res : RESOURCES_MAP.keySet()) {
            assertEquals(resourceMap.get(res), possibleOfferResourceMap.get(res));
        }
    }

    @Test
    public void testAddToOfferWithNoAvailableResources() {
        String resource = RESOURCES_MAP.keySet().iterator().next();
        // Set resource to 0 in possibleOfferResourceMap
        possibleOfferResourceMap.put(resource, 0);
        IntegerProperty amount = new SimpleIntegerProperty(0);

        boolean result = service.addToOffer(resource, amount);

        assertFalse(result);
        assertEquals(0, amount.get());
    }

    @Test
    public void testInitiateTradeWithGiftOnly() {
        // Test case: A trade is initiated where resources are offered, but none are demanded.
        String resource = RESOURCES_MAP.keySet().iterator().next();
        IntegerProperty offerAmount = new SimpleIntegerProperty(0);
        service.addToOffer(resource, offerAmount); // Offer 1 of the resource

        BooleanProperty cancelClicked = new SimpleBooleanProperty(false);
        BooleanProperty tradeClicked = new SimpleBooleanProperty(false);

        service.initiateTrade(cancelClicked, tradeClicked, subscriber);

        // Verify that the correct error message for "no demand" is shown.
        verify(notificationHelper).showError(contains("You must demand at least one resource."));
        assertFalse(tradeClicked.get(), "Trade should not be initiated.");
    }

    @Test
    public void testInitiateTradeWithNoOffer() {
        // Test case: A trade is initiated where resources are demanded, but none are offered.
        String resource = RESOURCES_MAP.keySet().iterator().next();
        IntegerProperty demandAmount = new SimpleIntegerProperty(0);
        service.addToDemand(resource, demandAmount); // Demand 1 of the resource

        BooleanProperty cancelClicked = new SimpleBooleanProperty(false);
        BooleanProperty tradeClicked = new SimpleBooleanProperty(false);

        service.initiateTrade(cancelClicked, tradeClicked, subscriber);

        // Verify that the correct error message for "no offer" is shown.
        verify(notificationHelper).showError(contains("You must offer at least one resource."));
        assertFalse(tradeClicked.get(), "Trade should not be initiated.");
    }


    @Test
    public void testOfferAndDemandSameResource() {
        // Add both offer and demand for the same resource
        String resource = RESOURCES_MAP.keySet().iterator().next();
        IntegerProperty offerAmount = new SimpleIntegerProperty(1);
        IntegerProperty demandAmount = new SimpleIntegerProperty(1);
        selectedOfferResourceMap.put(resource, offerAmount.get());
        selectedDemandResourceMap.put(resource, demandAmount.get());

        // Capture System.err output
        PrintStream originalErr = System.err;
        ByteArrayOutputStream errContent = new ByteArrayOutputStream();
        System.setErr(new PrintStream(errContent));

        service.initiateTrade(new SimpleBooleanProperty(false), new SimpleBooleanProperty(false), subscriber);

        System.setErr(originalErr);
        String errOutput = errContent.toString();
        assertTrue(errOutput.contains("This should not happen. Please report this error to the developer."));
        assertTrue(errOutput.contains("Offer: " + resource));
        assertTrue(errOutput.contains("Demand: " + resource));
    }

    @Test
    public void testRemoveFromOfferWithAvailableResource() {
        String resource = RESOURCES_MAP.keySet().iterator().next();
        IntegerProperty amount = new SimpleIntegerProperty(2);
        selectedOfferResourceMap.put(resource, amount.get());
        possibleOfferResourceMap.put(resource, 0);

        boolean result = service.removeFromOffer(resource, amount);

        assertTrue(result);
        assertEquals(1, amount.get());
        assertEquals(1, possibleOfferResourceMap.get(resource));
    }

    @SuppressWarnings("unchecked")
    @Test
    public void testHandleResourceMapChangedRemovesNegativeResource() {
        String resource = RESOURCES_MAP.keySet().iterator().next();
        possibleOfferResourceMap.put(resource, 1);
        referenceResourceMap.put(resource, 3);
        resourceMap.put(resource, 5);

        MapChangeListener.Change<String, Integer> change = mock(MapChangeListener.Change.class);
        when(change.getKey()).thenReturn(resource);

        // Remove more than available
        referenceResourceMap.put(resource, 5);
        resourceMap.put(resource, 2);

        service.handleResourceMapChanged(change);

        assertFalse(possibleOfferResourceMap.containsKey(resource) && possibleOfferResourceMap.get(resource) < 0);
    }

    @Test
    public void testAddToDemandWithinLimit() {
        String resource = RESOURCES_MAP.keySet().iterator().next();
        IntegerProperty amount = new SimpleIntegerProperty(0);

        boolean result = service.addToDemand(resource, amount);

        assertTrue(result);
        assertEquals(1, amount.get());
        assertEquals(1, selectedDemandResourceMap.get(resource));
    }

    @Test
    public void testRemoveFromDemandWhenZero() {
        String resource = RESOURCES_MAP.keySet().iterator().next();
        IntegerProperty amount = new SimpleIntegerProperty(0);

        boolean result = service.removeFromDemand(resource, amount);

        assertFalse(result);
        assertEquals(0, amount.get());
        assertNull(selectedDemandResourceMap.get(resource));
    }

    @Test
    public void testRemoveFromDemandDecrementsAmountAndUpdatesMap() {
        String resource = RESOURCES_MAP.keySet().iterator().next();
        IntegerProperty amount = new SimpleIntegerProperty(3);
        selectedDemandResourceMap.put(resource, amount.get());

        boolean result = service.removeFromDemand(resource, amount);

        assertTrue(result);
        assertEquals(2, amount.get());
        assertEquals(2, selectedDemandResourceMap.get(resource));
    }

    @Test
    public void testRemoveFromDemandReturnsTrueOnSuccess() {
        String resource = RESOURCES_MAP.keySet().iterator().next();
        IntegerProperty amount = new SimpleIntegerProperty(1);
        selectedDemandResourceMap.put(resource, amount.get());

        boolean result = service.removeFromDemand(resource, amount);

        assertTrue(result);
    }

    @Test
    public void testRemoveFromDemandUpdatesSelectedDemandResourceMap() {
        String resource = RESOURCES_MAP.keySet().iterator().next();
        IntegerProperty amount = new SimpleIntegerProperty(5);
        selectedDemandResourceMap.put(resource, amount.get());

        service.removeFromDemand(resource, amount);

        assertEquals(amount.get(), selectedDemandResourceMap.get(resource));
    }

    @Test
    public void testRemoveFromDemandWhenAmountIsNegative() {
        String resource = RESOURCES_MAP.keySet().iterator().next();
        IntegerProperty amount = new SimpleIntegerProperty(-1);
        selectedDemandResourceMap.put(resource, amount.get());

        boolean result = service.removeFromDemand(resource, amount);

        assertFalse(result);
        assertEquals(-1, amount.get());
        assertEquals(-1, selectedDemandResourceMap.get(resource));
    }

    @Test
    public void testRemoveFromDemandWithNonexistentResource() {
        String resource = "nonexistent_resource";
        IntegerProperty amount = new SimpleIntegerProperty(0);

        boolean result = service.removeFromDemand(resource, amount);

        assertFalse(result);
        assertEquals(0, amount.get());
        assertNull(selectedDemandResourceMap.get(resource));
    }

    @SuppressWarnings("DataFlowIssue")
    @Test
    public void testRemoveFromDemandWithNullAmount() {
        String resource = RESOURCES_MAP.keySet().iterator().next();
        assertThrows(NullPointerException.class, () -> service.removeFromDemand(resource, null));
    }
}