package de.uniks.stp25.service;

import de.uniks.stp25.model.InGamePlayer;
import de.uniks.stp25.model.dto.rx.MoveResponseDTO;
import de.uniks.stp25.model.dto.tx.CreateMoveDTO;
import de.uniks.stp25.network.REST.PioneersApiService;
import de.uniks.stp25.util.NotificationHelper;
import io.reactivex.rxjava3.core.Observable;
import javafx.collections.FXCollections;
import javafx.collections.ObservableMap;
import okhttp3.MediaType;
import okhttp3.ResponseBody;
import org.fulib.fx.controller.Subscriber;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.testfx.framework.junit5.ApplicationTest;
import retrofit2.HttpException;
import retrofit2.Response;

import java.time.Duration;
import java.util.HashMap;

import static de.uniks.stp25.util.Constants.*;
import static org.awaitility.Awaitility.await;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class TradePtPAcceptOfferServiceTest extends ApplicationTest {

    private TradePtPAcceptOfferService service;
    private PioneersApiService pioneersApiService;
    private NotificationHelper notificationHelper;
    private Subscriber subscriber;
    private InGamePlayer ownPlayer;

    @BeforeEach
    void setUp() {
        pioneersApiService = mock(PioneersApiService.class);
        InGameService inGameService = mock(InGameService.class);
        notificationHelper = mock(NotificationHelper.class);
        service = new TradePtPAcceptOfferService();
        service.pioneersApiService = pioneersApiService;
        service.inGameService = inGameService;
        service.notificationHelper = notificationHelper;
        if (subscriber != null) subscriber.dispose();
        subscriber = new Subscriber();
        service.subscriber = subscriber;
        ownPlayer = mock(InGamePlayer.class);
        when(inGameService.getOwnPlayer()).thenReturn(ownPlayer);
    }

    @Test
    void testAcceptTradeWithSufficientResources() {
        // Arrange
        HashMap<String, Integer> offerResources = new HashMap<>();
        offerResources.put("lumber", 2); // Player offers 2 lumber
        offerResources.put("brick", 1);  // Player offers 1 brick

        ObservableMap<String, Integer> playerResources = FXCollections.observableHashMap();
        playerResources.put("lumber", 3);
        playerResources.put("brick", 2);

        when(ownPlayer.resourceProperty()).thenReturn(playerResources);

        MoveResponseDTO move = new MoveResponseDTO(
                "createdAt", "id", "gameId", "userId", ACTION_OFFER, 0, null, null, offerResources, null, null // 11. Argument hinzugefügt
        );

        when(pioneersApiService.createMove(anyString(), any(CreateMoveDTO.class))).thenReturn(Observable.just(move));

        // Act
        service.acceptTrade(move);

        await().atMost(Duration.ofSeconds(2)).until(() -> service.tradeFinished.get() == 1);
        // Assert
        assertEquals(1, service.tradeFinished.get());
        verify(notificationHelper, never()).showError(anyString());
    }

    @Test
    void testCancelTradeSetsTradeCanceled() {
        // Act
        service.cancelTrade();

        await().atMost(Duration.ofSeconds(2)).until(() -> service.tradeCanceled.get());
        // Assert
        assertTrue(service.tradeCanceled.get());
    }

    @Test
    void testResetServiceRestoresInitialState() {
        // Arrange
        service.tradeFinished.set(2);
        service.tradeCanceled.set(true);
        service.partner = mock(InGamePlayer.class);

        // Act
        service.resetService();

        // Assert
        assertEquals(0, service.tradeFinished.get());
        assertFalse(service.tradeCanceled.get());
        assertNull(service.partner);
    }

    @Test
    void testAcceptTradeWithInsufficientResources() {
        // Arrange
        HashMap<String, Integer> offerResources = new HashMap<>();
        offerResources.put("lumber", 2); // Player needs to offer 2 lumber

        ObservableMap<String, Integer> playerResources = FXCollections.observableHashMap();
        playerResources.put("lumber", 1); // Player only has 1 lumber

        when(ownPlayer.resourceProperty()).thenReturn(playerResources);

        MoveResponseDTO move = new MoveResponseDTO(
                "createdAt", "id", "gameId", "userId", ACTION_OFFER, 0, null, null, offerResources, null, null // 11. Argument hinzugefügt
        );

        // Act
        service.acceptTrade(move);

        // Assert
        await().atMost(Duration.ofSeconds(2)).until(() -> service.tradeFinished.get() == 2);
        assertEquals(2, service.tradeFinished.get());
        verify(notificationHelper).showError(contains("You don’t have enough resources for this trade."));
    }

    @Test
    void testAcceptTradeHandlesHttpException() {
        // Arrange
        HashMap<String, Integer> offerResources = new HashMap<>();
        offerResources.put("lumber", 1);

        ObservableMap<String, Integer> playerResources = FXCollections.observableHashMap();
        playerResources.put("lumber", 2);

        when(ownPlayer.resourceProperty()).thenReturn(playerResources);

        MoveResponseDTO move = new MoveResponseDTO(
                "createdAt", "id", "gameId", "userId", ACTION_OFFER, 0, null, null, offerResources, null, null // 11. Argument hinzugefügt
        );
        ResponseBody errorBody = ResponseBody.create(
                "Some error message",
                MediaType.get("application/json")
        );
        Response<?> errorResponse = Response.error(400, errorBody);
        when(pioneersApiService.createMove(anyString(), any(CreateMoveDTO.class))).thenReturn(Observable.error(new HttpException(errorResponse)));

        // Act
        service.acceptTrade(move);

        // Assert
        await().atMost(Duration.ofSeconds(2)).until(() -> service.tradeFinished.get() == 2);
        assertEquals(2, service.tradeFinished.get());
        verify(notificationHelper).showError(contains("Internal error occurred. Please try again. Or let the other player " +
                "send the trade again\n" + "Error: "));
    }

    @Test
    void testAcceptTradeHandlesGenericException() {
        // Arrange
        HashMap<String, Integer> offerResources = new HashMap<>();
        offerResources.put("lumber", 1);

        ObservableMap<String, Integer> playerResources = FXCollections.observableHashMap();
        playerResources.put("lumber", 2);

        when(ownPlayer.resourceProperty()).thenReturn(playerResources);

        MoveResponseDTO move = new MoveResponseDTO(
                "createdAt", "id", "gameId", "userId", "offer", 0, null, null, offerResources, null, null // 11. Argument hinzugefügt
        );

        when(pioneersApiService.createMove(anyString(), any(CreateMoveDTO.class))).thenReturn(Observable.error(new RuntimeException("Some error message")));

        // Act
        service.acceptTrade(move);

        // Assert
        await().atMost(Duration.ofSeconds(2)).until(() -> service.tradeFinished.get() == 2);
        assertEquals(2, service.tradeFinished.get());
        verify(notificationHelper).showError(contains("Internal error occurred. Please try again. Or let the other player send the trade again"));
    }

    @Test
    void testAcceptTradeInvertsResources() {
        // Arrange
        HashMap<String, Integer> offerResources = new HashMap<>();
        offerResources.put(LUMBER, -2); // Player wants to receive 2 lumber
        offerResources.put(BRICK, 1);   // Player needs to give 1 brick

        ObservableMap<String, Integer> playerResources = FXCollections.observableHashMap();
        playerResources.put(LUMBER, 0);
        playerResources.put(BRICK, 1);

        when(ownPlayer.resourceProperty()).thenReturn(playerResources);

        MoveResponseDTO move = new MoveResponseDTO(
                "createdAt", "id", "gameId", "userId", "offer", 0, null, null, new HashMap<>(offerResources), null, null // 11. Argument hinzugefügt
        );

        ArgumentCaptor<CreateMoveDTO> createMoveCaptor = ArgumentCaptor.forClass(CreateMoveDTO.class);
        when(pioneersApiService.createMove(anyString(), createMoveCaptor.capture())).thenReturn(Observable.just(move));

        // Act
        service.acceptTrade(move);

        // Assert
        CreateMoveDTO sentMove = createMoveCaptor.getValue();
        assertNotNull(sentMove);
        assertNotNull(sentMove.resources());
        // The resources should be inverted (negated)
        assertEquals(2, sentMove.resources().get(LUMBER));
        assertEquals(-1, sentMove.resources().get(BRICK));
    }

    @Test
    void testAcceptTradeWithEmptyResources() {
        // Arrange
        HashMap<String, Integer> offerResources = new HashMap<>();

        ObservableMap<String, Integer> playerResources = FXCollections.observableHashMap();

        when(ownPlayer.resourceProperty()).thenReturn(playerResources);

        MoveResponseDTO move = new MoveResponseDTO(
                "createdAt", "id", "gameId", "userId", "offer", 0, null, null, offerResources, null, null // 11. Argument hinzugefügt
        );
        when(pioneersApiService.createMove(anyString(), any())).thenReturn(Observable.just(move));

        // Act
        service.acceptTrade(move);

        // Assert
        // No error should be shown
        verify(notificationHelper, never()).showError(anyString());
    }
}