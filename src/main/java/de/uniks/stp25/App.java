package de.uniks.stp25;



import de.uniks.stp25.dagger.DaggerMainComponent;
import de.uniks.stp25.dagger.MainComponent;
import de.uniks.stp25.network.REST.SettleTPServiceGeneratorClass;
import de.uniks.stp25.network.ws.EventListener;
import io.reactivex.rxjava3.schedulers.Schedulers;
import jakarta.inject.Inject;
import javafx.scene.text.Font;
import javafx.stage.Stage;
import org.fulib.fx.FulibFxApp;

import java.nio.file.Path;
import java.util.Set;
import java.util.logging.Level;

public class App extends FulibFxApp {
    private MainComponent component;
    @Inject
    EventListener eventListener;
    public App() {
        super();
        this.component = DaggerMainComponent.builder().mainApp(this).build();
    }

    @Override
    public void start(Stage primaryStage) {
        try {
            //Load the Cinzel font (register it with JavaFX)
            Font.loadFont(getClass().getResourceAsStream("/de/uniks/stp25/fonts/Cinzel-Regular.ttf"), 16);
            Font.loadFont(getClass().getResourceAsStream("/de/uniks/stp25/fonts/Cinzel-Bold.ttf"), 16);
            super.start(primaryStage);
            setResourcesPath(Path.of("src/main/resources"));
            registerRoutes(component.routes());
            primaryStage.centerOnScreen();
            if (System.getenv("CI") == null) {
                primaryStage.setMinHeight(1100);
                primaryStage.setMinWidth(1600);
            }
            primaryStage.setHeight(900);
            primaryStage.setWidth(1600);
            primaryStage.setMinHeight(756);
            primaryStage.setMinWidth(1450);
            show("/login");
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "An error occurred while starting the application: " + e.getMessage(), e);
        }
    }

    public App setComponent(MainComponent component) {
        this.component = component;
        return this;
    }

    @Override
    public void stop() {
        super.stop();
        Schedulers.shutdown();
        SettleTPServiceGeneratorClass.shutdownClient();
        printRunningThreads();
    }
    public static void printRunningThreads() {
        Set<Thread> threadSet = Thread.getAllStackTraces().keySet();
        for (Thread t : threadSet) {
            if (!t.isDaemon()) {
                System.out.println("Non-daemon thread: " + t.getName());
            }
        }
    }
}
