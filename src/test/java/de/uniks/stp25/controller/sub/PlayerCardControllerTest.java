package de.uniks.stp25.controller.sub;

import de.uniks.stp25.App;
import de.uniks.stp25.ControllerTest;
import de.uniks.stp25.model.InGamePlayer;
import de.uniks.stp25.model.User;
import de.uniks.stp25.service.InGameService;
import javafx.application.Platform;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.testfx.util.WaitForAsyncUtils;
import jakarta.inject.Inject;
import jakarta.inject.Provider;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;

import static de.uniks.stp25.util.Constants.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class PlayerCardControllerTest extends ControllerTest {

    PlayerCardController playerCardController;

    @Inject
    App app;
    @Mock
    InGameService inGameService;
    @Mock
    HoverCardRoad mockedHoverCard;

    User currentUser;
    InGamePlayer displayedPlayer;
    HashMap<String, String> colorMap;
    HBox hoverContainer;


    private static class TestHoverCardProvider implements Provider<HoverCardRoad> {
        private final HoverCardRoad instance;

        public TestHoverCardProvider(HoverCardRoad instance) {
            this.instance = instance;
        }

        @Override
        public HoverCardRoad get() {
            return instance;
        }
    }

    @Override
    public void start(Stage stage) throws Exception {
        super.start(stage);
        testComponent.inject(this);
        playerCardController = new PlayerCardController();
        Provider<HoverCardRoad> testProvider = new TestHoverCardProvider(mockedHoverCard);

        setPrivateField(playerCardController, "inGameService", inGameService);
        setPrivateField(playerCardController, "app", app);
        setPrivateField(playerCardController, "hoverCardRoadProvider", testProvider);

        app.start(stage);
        stage.requestFocus();
    }

    private void setPrivateField(Object target, String fieldName, Object value) throws Exception {
        Field field = target.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(target, value);
    }

    @BeforeEach
    void setUp() {
        displayedPlayer = spy(new InGamePlayer());
        when(displayedPlayer.getUserId()).thenReturn("player123");
        when(displayedPlayer.getUsername()).thenReturn("TestPlayer");
        currentUser = new User();
        colorMap = new HashMap<>();
        colorMap.put("player123", "#FF0000");
        hoverContainer = new HBox();
    }

    private void showComponent() {
        try {
            setPrivateField(playerCardController, "user", currentUser);
        } catch (Exception e) {
            fail("Konnte das User-Feld nicht setzen", e);
        }
        Map<String, Object> params = Map.of(
                "player", displayedPlayer,
                "colorMap", colorMap,
                "hoverFieldContainerRoad", hoverContainer
        );
        app.show(playerCardController, params);
        WaitForAsyncUtils.waitForFxEvents();
    }
    /*
    @Test
    public void testRenderOwnPlayerCard() {
        currentUser.setUserID("player123");
        displayedPlayer.resourceProperty().putAll(Map.of(
                LUMBER, 3,
                BRICK, 2,
                WOOL, 1,
                GRAIN, 4,
                ORE, 0
        ));

        showComponent();
        assertEquals("TestPlayer", playerCardController.playerName.getText());
        assertEquals("10", playerCardController.resourceCount.getText(), "Sollte die Summe aller Ressourcen für den eigenen Spieler anzeigen.");
        assertEquals("0", playerCardController.victoryPointsLabel.getText());
        assertNotNull(playerCardController.playerImage.getImage(), "Spieler-Avatar sollte ein farbiges Bild haben.");
    }

    @Test
    public void testRenderOtherPlayerCard() {
        currentUser.setUserID("otherUser456");
        displayedPlayer.resourceProperty().put(UNKNOWN, 7);

        showComponent();

        assertEquals("TestPlayer", playerCardController.playerName.getText());
        assertEquals("7", playerCardController.resourceCount.getText(), "Sollte die 'unknown' Ressourcenanzahl für andere Spieler anzeigen.");
    }

    @Test
    public void testCurrentPlayerStyleChange() {

        currentUser.setUserID("otherUser456");
        showComponent(); // Die Komponente wird gerendert. Der Spieler ist initial aktiv (isCurrentPlayer = true).
        String activeStyle = playerCardController.backgroundColor.getStyle();
        assertTrue(activeStyle.contains("white"), "Der Anfangsstil sollte der aktive (weiße) Stil sein.");

        interact(() -> displayedPlayer.setIsCurrentPlayer(false));
        WaitForAsyncUtils.waitForFxEvents();
        String inactiveStyle = playerCardController.backgroundColor.getStyle();

        assertNotEquals(activeStyle, inactiveStyle, "Der Stil sollte sich ändern, wenn der Spieler inaktiv wird.");
        assertTrue(inactiveStyle.contains("#6A8CAC"), "Der Stil sollte jetzt der inaktive (#6A8CAC) Stil sein.");
        interact(() -> displayedPlayer.setIsCurrentPlayer(true));
        WaitForAsyncUtils.waitForFxEvents();
        String finalActiveStyle = playerCardController.backgroundColor.getStyle();

        assertEquals(activeStyle, finalActiveStyle, "Der Stil sollte zum ursprünglichen aktiven Stil zurückkehren.");
    }

    @Test
    public void testVictoryPointsUpdate() {
        showComponent();
        assertEquals("0", playerCardController.victoryPointsLabel.getText());
        interact(() -> displayedPlayer.setVictoryPoints(5));
        WaitForAsyncUtils.waitForFxEvents();
        assertEquals("5", playerCardController.victoryPointsLabel.getText());
    }

    @Test
    public void testLongestRoadIconVisibility() {
        when(inGameService.getUserWithLongestRoad()).thenReturn(new InGamePlayer());
        showComponent();
        assertNull(playerCardController.longestRoadIcon.getImage(), "Symbol sollte versteckt sein, wenn der Spieler nicht die längste Straße hat.");

        when(inGameService.getUserWithLongestRoad()).thenReturn(displayedPlayer);
        interact(() -> displayedPlayer.setRoadLength(5)); // Listener auslösen
        WaitForAsyncUtils.waitForFxEvents();

        assertNotNull(playerCardController.longestRoadIcon.getImage(), "Symbol sollte sichtbar sein, wenn der Spieler die längste Straße hat.");
        when(inGameService.getUserWithLongestRoad()).thenReturn(null);
        interact(() -> displayedPlayer.setRoadLength(4)); // Listener erneut auslösen
        WaitForAsyncUtils.waitForFxEvents();
        assertNull(playerCardController.longestRoadIcon.getImage(), "Symbol sollte wieder versteckt sein, wenn die längste Straße verloren geht.");
    }

    @Test
    public void testHoverLongestRoadIcon() throws Exception { // Füge 'throws Exception' hinzu für die Reflection
        when(inGameService.getUserWithLongestRoad()).thenReturn(displayedPlayer);

        HoverCardRoad realHoverCard = new HoverCardRoad();
        Provider<HoverCardRoad> testProvider = () -> realHoverCard;
        setPrivateField(playerCardController, "hoverCardRoadProvider", testProvider);

        when(app.initAndRender(realHoverCard)).thenReturn(realHoverCard);

        showComponent();
        interact(() -> displayedPlayer.setRoadLength(6));
        WaitForAsyncUtils.waitForFxEvents();
        Method onHoverMethod = PlayerCardController.class.getDeclaredMethod("onLongestRouteHover");
        onHoverMethod.setAccessible(true);

        Platform.runLater(() -> {
            try {
                onHoverMethod.invoke(playerCardController);
            } catch (Exception e) {
                fail("Aufruf von onLongestRouteHover fehlgeschlagen", e);
            }
        });
        WaitForAsyncUtils.waitForFxEvents();

        assertTrue(hoverContainer.getChildren().contains(realHoverCard), "Hover container should contain the hover card after onLongestRouteHover.");
        assertEquals(1, hoverContainer.getChildren().size());
        Method onExitMethod = PlayerCardController.class.getDeclaredMethod("onLongestRouteExit");
        onExitMethod.setAccessible(true);

        Platform.runLater(() -> {
            try {
                onExitMethod.invoke(playerCardController);
            } catch (Exception e) {
                fail("Aufruf von onLongestRouteExit fehlgeschlagen", e);
            }
        });
        WaitForAsyncUtils.waitForFxEvents();

        assertTrue(hoverContainer.getChildren().isEmpty(), "Hover container should be empty after onLongestRouteExit.");
    }

     */
}

