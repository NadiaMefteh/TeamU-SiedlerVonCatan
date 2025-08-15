package de.uniks.stp25.controller.sub;

import de.uniks.stp25.ControllerTest;
import javafx.scene.Node;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import org.junit.jupiter.api.Test;
import org.testfx.util.WaitForAsyncUtils;

import javax.inject.Inject;

import static org.junit.jupiter.api.Assertions.*;

public class HoverCardRoadTest extends ControllerTest {

    @Inject
    HoverCardRoad hoverCardRoad;

    @Override
    public void start(Stage stage) throws Exception {
        super.start(stage);
        testComponent.inject(this);
        app.start(stage);
        app.show(hoverCardRoad);
        stage.requestFocus();
    }


    @Test
    public void testContentIsLoadedCorrectly() {
        WaitForAsyncUtils.waitForFxEvents();
        assertNotNull(hoverCardRoad, "The HoverCardRoad controller should be injected.");
        Node titleText = lookup("LONGEST TRADE ROAD").query();
        assertNotNull(titleText, "The title text 'LONGEST TRADE ROAD' should be found.");
        assertInstanceOf(Text.class, titleText, "The title node should be an instance of Text.");
        Node descriptionText1 = lookup("YOU CAN GET THE").query();
        assertNotNull(descriptionText1, "The first line of the description should be found.");
        Node descriptionText2 = lookup("THAN 5").query();
        assertNotNull(descriptionText2, "The last line of the description should be found.");
    }
}