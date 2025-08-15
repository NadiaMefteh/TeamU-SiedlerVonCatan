package de.uniks.stp25;

import javafx.stage.Stage;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.testfx.api.FxToolkit;
import org.testfx.framework.junit5.ApplicationTest;

import java.util.concurrent.TimeoutException;

import static org.mockito.Mockito.framework;

/**
 * Base class for controller tests
 */
@ExtendWith(MockitoExtension.class)
public class ControllerTest extends ApplicationTest {

    @Spy
    protected App app = new App();

    protected Stage stage;
    protected TestComponent testComponent;

    @Override
    public void start(Stage stage) throws Exception {
        super.start(stage);
        this.stage = stage;
        stage.setX(0);
        stage.setY(0);

        testComponent = (TestComponent) DaggerTestComponent.builder().mainApp(app).build();
        app.setComponent(testComponent);
        stage.requestFocus();

        stage.setWidth(1280);
        stage.setHeight(720);
        stage.centerOnScreen();
    }

    @Override
    public void init() throws TimeoutException {
        FxToolkit.registerStage(Stage::new);
    }

    @Override
    public void stop() throws Exception {
        super.stop();
        //app.stop();
        app = null;
        stage = null;
        FxToolkit.cleanupStages();
    }

    @AfterAll
    public static void afterAll() {
        framework().clearInlineMocks();
    }
}