package de.uniks.stp25.service;

import javafx.embed.swing.JFXPanel;
import javafx.scene.media.MediaPlayer;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class MusicServiceTest {

    @Mock
    MediaPlayer mockPlayer;

    MusicService musicService;

    @BeforeAll
    static void initJFX() {
        new JFXPanel();
    }

    @BeforeEach
    void setUp() {
        musicService = new MusicService();
        musicService.mediaPlayer = mockPlayer;
    }

    @Test
    void testToggleMusic() {
        when(mockPlayer.getStatus()).thenReturn(MediaPlayer.Status.PLAYING);
        musicService.toggleMusic();
        verify(mockPlayer).pause();

        when(mockPlayer.getStatus()).thenReturn(MediaPlayer.Status.PAUSED);
        musicService.toggleMusic();
        verify(mockPlayer).play();
    }

    @Test
    void testToggleMusicWithNullPlayerDoesNotCrash() {
        musicService.mediaPlayer = null;
        assertDoesNotThrow(() -> musicService.toggleMusic());
    }

    @Test
    void testVolumeUp() {
        when(mockPlayer.getVolume()).thenReturn(0.5);
        ArgumentCaptor<Double> volumeCaptor = ArgumentCaptor.forClass(Double.class);

        musicService.volumeUp();

        verify(mockPlayer).setVolume(volumeCaptor.capture());
        assertEquals(0.55, volumeCaptor.getValue(), 0.001);
    }

    @Test
    void testVolumeUpAtMax() {
        when(mockPlayer.getVolume()).thenReturn(1.0);
        musicService.volumeUp();
        verify(mockPlayer).setVolume(1.0);
    }

    @Test
    void testVolumeDown() {
        when(mockPlayer.getVolume()).thenReturn(0.5);
        ArgumentCaptor<Double> volumeCaptor = ArgumentCaptor.forClass(Double.class);

        musicService.volumeDown();

        verify(mockPlayer).setVolume(volumeCaptor.capture());
        assertEquals(0.45, volumeCaptor.getValue(), 0.001);
    }

    @Test
    void testVolumeDownAtMin() {
        when(mockPlayer.getVolume()).thenReturn(0.0);
        musicService.volumeDown();
        verify(mockPlayer).setVolume(0.0);
    }

}