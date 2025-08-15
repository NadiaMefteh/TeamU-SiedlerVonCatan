package de.uniks.stp25.controller.sub;

import de.uniks.stp25.service.MusicService;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import org.testfx.api.FxToolkit;
import org.testfx.framework.junit5.ApplicationTest;

import java.io.IOException;

import static org.mockito.Mockito.verify;
/*
@ExtendWith(MockitoExtension.class)
public class MusicControllerTest extends ApplicationTest {

    @Mock
    private MusicService musicService;
    private MusicController musicController;
    private AutoCloseable mocks;

    @Override
    public void start(Stage stage) throws IOException {
        mocks = MockitoAnnotations.openMocks(this);
        musicController = new MusicController();
        musicController.setMusicService(musicService);
        FXMLLoader loader = new FXMLLoader(MusicController.class.getResource("Music.fxml"));

        loader.setRoot(musicController);
        loader.setControllerFactory(param -> {
            if (param == MusicController.class) {
                return musicController;
            }
            try {
                return param.getConstructor().newInstance();
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        });

        HBox rootNode = (HBox) loader.load();
        stage.setScene(new Scene(musicController));
        stage.show();
    }

    @AfterEach
    void cleanup() throws Exception {
        FxToolkit.cleanupStages();
        if (mocks != null) {
            mocks.close();
        }
    }

    @Test
    void testClickToggleMusic() {
        interact(musicController::render);
        clickOn(musicController.stopView);
        verify(musicService).toggleMusic();
    }

    @Test
    void testClickVolumeUp() {
        interact(musicController::render);
        clickOn(musicController.volumeUpView);
        verify(musicService).volumeUp();
    }

    @Test
    void testClickVolumeDown() {
        interact(musicController::render);
        clickOn(musicController.volumeDownView);
        verify(musicService).volumeDown();
    }

    @Test
    void testClickSkipTheme() {
        interact(musicController::render);
        clickOn(musicController.nextView);
        verify(musicService).skipTheme();
    }

    @Test
    void testClickPreviousTheme() {
        interact(musicController::render);
        clickOn(musicController.previousView);
        verify(musicService).previousTheme();
    }

    @Test
    void testSetAndGetMusicService() {
        interact(musicController::render);
        musicController.setMusicService(musicService);
        Assertions.assertSame(musicService, musicController.getMusicService());
    }

    @Test
    void testPlayBackgroundMusic() {
        interact(musicController::render);
        musicController.playBackgroundMusic();
        verify(musicService).playBackgroundMusic();
    }
}
 */