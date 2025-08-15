package de.uniks.stp25.controller.sub;

import de.uniks.stp25.App;
import de.uniks.stp25.ControllerTest;
import de.uniks.stp25.model.InGamePlayer;
import de.uniks.stp25.network.ws.EventListener;
import de.uniks.stp25.service.InGameService;
import de.uniks.stp25.utils.TestSubscriber;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.testfx.util.WaitForAsyncUtils;

import javax.inject.Inject;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.when;

public class InGameVictoryControllerTest extends ControllerTest {

    @Inject
    InGameVictoryController inGameVictoryController;
    @Inject
    App app;
    @Inject
    EventListener eventListener;

    @Mock
    InGameService inGameService;

    ObservableList<InGamePlayer> players;

    @Override
    public void start(Stage stage) throws Exception {
        super.start(stage);
        testComponent.inject(this);
        inGameVictoryController.inGameService = inGameService;

        app.start(stage);
        stage.requestFocus();
    }

    @BeforeEach
    void setUp() {
        InGamePlayer player1 = spy(new InGamePlayer());
        when(player1.getUsername()).thenReturn("Bob");
        when(player1.getVictoryPoints()).thenReturn(8);
        InGamePlayer player2 = spy(new InGamePlayer());
        when(player2.getUsername()).thenReturn("Alice");
        when(player2.getVictoryPoints()).thenReturn(10);
        InGamePlayer player3 = spy(new InGamePlayer());
        when(player3.getUsername()).thenReturn("Charlie");
        when(player3.getVictoryPoints()).thenReturn(5);
        players = FXCollections.observableArrayList(player1, player2, player3);
        inGameVictoryController.subscriber = new TestSubscriber();
    }

    private void showComponent() {
        Map<String, Object> params = Map.of(
                "players", players,
                "winnerID", "alice_id"
        );
        app.show(inGameVictoryController, params);
        WaitForAsyncUtils.waitForFxEvents();
    }

    @Test
    public void testWinnerLabelAndScoreboardSorting() {
        showComponent();
        assertEquals("Alice won the game!", inGameVictoryController.winnerLabel.getText());
        ObservableList<HBox> items = inGameVictoryController.listView.getItems();
        assertEquals(3, items.size());
        assertEquals("Alice", ((Label) items.getFirst().getChildren().getFirst()).getText());
        assertEquals("10", ((Label) items.getFirst().getChildren().get(1)).getText());
    }

    /*@Test
    public void testBackToLobbyButton() {
        showComponent();
        when(eventListener.listen(anyString(), any())).thenReturn(Observable.never());
        clickOn(inGameVictoryController.backToLobbyButton);
        verify(inGameService).resetLists();
        verify(app).show("/lobby");
    }*/
}