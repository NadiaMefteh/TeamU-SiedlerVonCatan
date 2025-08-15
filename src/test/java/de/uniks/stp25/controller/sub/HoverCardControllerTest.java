package de.uniks.stp25.controller.sub;

import de.uniks.stp25.ControllerTest;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableMap;
import javafx.stage.Stage;
import org.junit.jupiter.api.Test;
import org.testfx.util.WaitForAsyncUtils;

import javax.inject.Inject;
import java.util.Map;

import static de.uniks.stp25.util.Constants.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class HoverCardControllerTest extends ControllerTest {

    @Inject
    HoverCardController hoverCardController;

    @Override
    public void start(Stage stage) throws Exception {
        super.start(stage);
        testComponent.inject(this);
        app.start(stage);
        stage.requestFocus();
    }


    private void showComponent(ObservableMap<String, Integer> resources, String type) {
        Platform.runLater(() -> {
            app.show(hoverCardController, Map.of(
                    "resourceMap", resources,
                    "type", type
            ));
        });
        WaitForAsyncUtils.waitForFxEvents();
    }


    @Test
    public void testCityWithEnoughResources() {
        ObservableMap<String, Integer> resources = FXCollections.observableHashMap();
        resources.put(GRAIN, 5);
        resources.put(ORE, 5);

        showComponent(resources, CITY);

        assertEquals("build cities", hoverCardController.titleLabel.getText());
        assertEquals(2, hoverCardController.requiredBox.getChildren().size());
        assertTrue(hoverCardController.missingBox.getChildren().isEmpty(), "Missing box should be empty when resources are sufficient.");
    }


    @Test
    public void testCityWithMissingResources() {
        ObservableMap<String, Integer> resources = FXCollections.observableHashMap();
        resources.put(GRAIN, 5);
        resources.put(ORE, 1);

        showComponent(resources, CITY);

        assertEquals("build cities", hoverCardController.titleLabel.getText());
        assertEquals(2, hoverCardController.requiredBox.getChildren().size());
        assertEquals(1, hoverCardController.missingBox.getChildren().size(), "Missing box should show one entry for missing ore.");
    }


    @Test
    public void testSettlementWithNoResources() {
        ObservableMap<String, Integer> resources = FXCollections.observableHashMap();

        showComponent(resources, SETTLEMENT);

        assertEquals("build settlement", hoverCardController.titleLabel.getText());
        assertEquals(4, hoverCardController.requiredBox.getChildren().size());
        assertEquals(4, hoverCardController.missingBox.getChildren().size(), "Missing box should show all 4 required resources.");
    }


    @Test
    public void testRoadWithEnoughResources() {
        ObservableMap<String, Integer> resources = FXCollections.observableHashMap();
        resources.put(LUMBER, 2);
        resources.put(BRICK, 2);

        showComponent(resources, ROAD);

        assertEquals("build road", hoverCardController.titleLabel.getText());
        assertEquals(2, hoverCardController.requiredBox.getChildren().size());
        assertTrue(hoverCardController.missingBox.getChildren().isEmpty(), "Missing box should be empty for a road with enough resources.");
    }


    @Test
    public void testRoadWithMissingResources() {
        ObservableMap<String, Integer> resources = FXCollections.observableHashMap();

        showComponent(resources, ROAD);

        assertEquals("build road", hoverCardController.titleLabel.getText());
        assertEquals(2, hoverCardController.requiredBox.getChildren().size());
        assertEquals(2, hoverCardController.missingBox.getChildren().size(), "Missing box should show the 2 missing resources for a road.");
    }
}