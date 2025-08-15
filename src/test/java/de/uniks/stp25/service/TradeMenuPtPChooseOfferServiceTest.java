package de.uniks.stp25.service;

import de.uniks.stp25.model.InGamePlayer;
import de.uniks.stp25.model.dto.rx.MoveResponseDTO;
import de.uniks.stp25.model.dto.tx.CreateMoveDTO;
import de.uniks.stp25.network.REST.PioneersApiService;
import de.uniks.stp25.util.NotificationHelper;
import io.reactivex.rxjava3.core.Observable;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.collections.ObservableList;
import org.fulib.fx.controller.Subscriber;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.testfx.framework.junit5.ApplicationTest;

import java.time.Duration;
import java.util.HashMap;

import static de.uniks.stp25.util.Constants.ACTION_ACCEPT;
import static de.uniks.stp25.util.Constants.WOOL;
import static org.awaitility.Awaitility.await;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

public class TradeMenuPtPChooseOfferServiceTest extends ApplicationTest {

    @InjectMocks
    TradeMenuPtPChooseOfferService service;

    @Mock
    InGameService inGameService;
    @Mock
    TradeMenuPtPInitService initService;
    @Mock
    PioneersApiService pioneersApiService;
    private Subscriber subscriber;

    @SuppressWarnings("resource")
    @BeforeEach
    void setUp() {
        if (subscriber != null) subscriber.dispose();
        subscriber = new Subscriber();
        MockitoAnnotations.openMocks(this);
        service = new TradeMenuPtPChooseOfferService();
        service.inGameService = inGameService;
        service.initService = initService;
        service.pioneersApiService = pioneersApiService;
    }

    @Test
    void testAddTradeOptionAddsPartner() {
        MoveResponseDTO move = mock(MoveResponseDTO.class);
        when(move.userId()).thenReturn("user123");
        InGamePlayer player = mock(InGamePlayer.class);
        when(inGameService.getPlayerById("user123")).thenReturn(player);

        service.addTradeOption(move);

        ObservableList<InGamePlayer> partners = service.possibleTradePartners;
        assertEquals(1, partners.size());
        assertSame(player, partners.getFirst());
    }

    @Test
    void testTradeWithPartnerSuccess() {
        NotificationHelper notificationHelper = mock(NotificationHelper.class);
        SimpleIntegerProperty tradeFinished = new SimpleIntegerProperty(0);
        InGamePlayer partner = mock(InGamePlayer.class);
        when(partner.getUsername()).thenReturn("PartnerName");

        // Set up move
        HashMap<String, Integer> resources = new HashMap<>();
        resources.put("lumber", 2);
        MoveResponseDTO move = new MoveResponseDTO("createdAt", "id", "gameID", "userID",
                ACTION_ACCEPT, 0, null, null, resources, "partnerID", null); // 11. Argument hinzugefügt

        service.addTradeOption(move);

        // Mock API call
        when(inGameService.getGameID()).thenReturn("gameId");
        Observable<MoveResponseDTO> observable = Observable.just(move);
        when(pioneersApiService.createMove(anyString(), any(CreateMoveDTO.class))).thenReturn(observable);

        service.tradeWithPartner(subscriber, notificationHelper, tradeFinished, partner);

        await().atMost(Duration.ofSeconds(2)).until(() -> tradeFinished.get() == 1);
        assertEquals(1, tradeFinished.get());
        verify(notificationHelper).showInfo(contains("Trade with PartnerName completed."));
    }

    @Test
    void testResetServiceClearsState() {
        MoveResponseDTO move = mock(MoveResponseDTO.class);
        when(move.userId()).thenReturn("user123");
        InGamePlayer player = mock(InGamePlayer.class);
        when(inGameService.getPlayerById("user123")).thenReturn(player);

        service.addTradeOption(move);
        assertFalse(service.possibleTradePartners.isEmpty());

        service.resetService();

        assertTrue(service.possibleTradePartners.isEmpty());
    }

    @Test
    void testTradeWithPartnerFailure() {
        NotificationHelper notificationHelper = mock(NotificationHelper.class);
        SimpleIntegerProperty tradeFinished = new SimpleIntegerProperty(0);
        InGamePlayer partner = mock(InGamePlayer.class);
        when(partner.getUserId()).thenReturn("partnerId");
        when(partner.getUsername()).thenReturn("PartnerName");

        HashMap<String, Integer> resources = new HashMap<>();
        resources.put("ore", 1);
        MoveResponseDTO move = mock(MoveResponseDTO.class);
        when(move.resources()).thenReturn(resources);
        service.addTradeOption(move);

        when(inGameService.getGameID()).thenReturn("gameId");
        Observable<MoveResponseDTO> observable = Observable.error(new RuntimeException("Trade failed!"));
        when(pioneersApiService.createMove(anyString(), any(CreateMoveDTO.class))).thenReturn(observable);

        service.tradeWithPartner(subscriber, notificationHelper, tradeFinished, partner);

        await().atMost(Duration.ofSeconds(2)).until(() -> tradeFinished.get() == 2);
        assertEquals(2, tradeFinished.get());
        verify(notificationHelper).showError(contains("Failed to trade with PartnerName"));
    }

    @Test
    void testCancelTradeFailure() {
        NotificationHelper notificationHelper = mock(NotificationHelper.class);
        SimpleIntegerProperty cancellationState = new SimpleIntegerProperty(0);

        when(inGameService.getGameID()).thenReturn("gameId");
        Observable<MoveResponseDTO> observable = Observable.error(new RuntimeException("Cancel failed!"));
        when(pioneersApiService.createMove(anyString(), any(CreateMoveDTO.class))).thenReturn(observable);

        service.cancelTrade(subscriber, notificationHelper, cancellationState);

        await().atMost(Duration.ofSeconds(2)).until(() -> cancellationState.get() == 2);
        assertEquals(2, cancellationState.get());
        verify(notificationHelper).showError(contains("Failed to cancel trade"));
    }

    @Test
    void testAddTradeOptionWithInvalidPlayer() {
        MoveResponseDTO move = mock(MoveResponseDTO.class);
        when(move.userId()).thenReturn("nonexistent");
        when(inGameService.getPlayerById("nonexistent")).thenReturn(null);

        service.addTradeOption(move);

        assertEquals(1, service.possibleTradePartners.size());
        assertNull(service.possibleTradePartners.getFirst());
    }

    @Test
    void testCancelTradeSuccess() {
        NotificationHelper notificationHelper = mock(NotificationHelper.class);
        SimpleIntegerProperty cancellationState = new SimpleIntegerProperty(0);

        when(inGameService.getGameID()).thenReturn("gameId");
        Observable<MoveResponseDTO> observable = Observable.just(mock(MoveResponseDTO.class));
        when(pioneersApiService.createMove(anyString(), any(CreateMoveDTO.class))).thenReturn(observable);

        service.cancelTrade(subscriber, notificationHelper, cancellationState);

        await().atMost(Duration.ofSeconds(2)).until(() -> cancellationState.get() == 1);
        assertEquals(1, cancellationState.get());
        verify(notificationHelper).showInfo(contains("Trade successfully canceled."));
    }

    @Test
    void testTradeWithPartnerWithoutMove() {
        NotificationHelper notificationHelper = mock(NotificationHelper.class);
        SimpleIntegerProperty tradeFinished = new SimpleIntegerProperty(0);
        InGamePlayer partner = mock(InGamePlayer.class);
        when(partner.getUserId()).thenReturn("partnerId");
        when(partner.getUsername()).thenReturn("PartnerName");

        // move is not set (null)
        assertThrows(NullPointerException.class, () -> service.tradeWithPartner(subscriber, notificationHelper, tradeFinished, partner));
    }

    @Test
    void testTradeWithPartnerInvertsResourcesAndUsesCorrectPartner() {
        NotificationHelper notificationHelper = mock(NotificationHelper.class);
        SimpleIntegerProperty tradeFinished = new SimpleIntegerProperty(0);
        InGamePlayer partner = mock(InGamePlayer.class);
        when(partner.getUserId()).thenReturn("partnerId");
        when(partner.getUsername()).thenReturn("PartnerName");

        HashMap<String, Integer> resources = new HashMap<>();
        resources.put(WOOL, 3);
        MoveResponseDTO move = mock(MoveResponseDTO.class);
        when(move.resources()).thenReturn(resources);
        service.addTradeOption(move);

        when(inGameService.getGameID()).thenReturn("gameId");
        Observable<MoveResponseDTO> observable = Observable.just(mock(MoveResponseDTO.class));
        ArgumentCaptor<CreateMoveDTO> captor = ArgumentCaptor.forClass(CreateMoveDTO.class);
        when(pioneersApiService.createMove(anyString(), captor.capture())).thenReturn(observable);

        service.tradeWithPartner(subscriber, notificationHelper, tradeFinished, partner);

        await().atMost(Duration.ofSeconds(2)).until(() -> tradeFinished.get() == 1);
        CreateMoveDTO dto = captor.getValue();
        assertEquals(ACTION_ACCEPT, dto.action());
        assertEquals("partnerId", dto.partner());
        assertNotNull(dto.resources());
        assertEquals(-3, dto.resources().get(WOOL));
    }
}