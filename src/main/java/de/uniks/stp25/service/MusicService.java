package de.uniks.stp25.service;

import de.uniks.stp25.Main;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;

import javax.inject.Inject;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

import static de.uniks.stp25.util.Constants.DEFAULT_VOLUME;
import static de.uniks.stp25.util.Constants.MAX_SONG_INDEX;

public class MusicService {
    public MediaPlayer mediaPlayer;
    private int currentSongIndex;

    private final List<Integer> shuffledPlaylist = new ArrayList<>();
    private int playlistPointer = 0;
    private boolean isPlaying = false;

    @Inject
    public MusicService() {
    }

    // für Tests überschreibbar!
    protected MediaPlayer createMediaPlayer(Media media) {
        if (mediaPlayer != null) {
            mediaPlayer.dispose();
        }
        return new MediaPlayer(media);
    }

    public void playBackgroundMusic() {
        if (isPlaying) {
            return;
        }
        isPlaying = true;
        if (mediaPlayer != null && mediaPlayer.getStatus() == MediaPlayer.Status.PLAYING) {
            return;
        }

        generateShuffledPlaylist();
        currentSongIndex = shuffledPlaylist.get(playlistPointer);

        Media media = new Media(Objects.requireNonNull(Main.class.getResource("sound/Theme" + currentSongIndex + ".mp3")).toString());
        mediaPlayer = createMediaPlayer(media);
        mediaPlayer.setOnEndOfMedia(this::skipTheme);
        mediaPlayer.setVolume(DEFAULT_VOLUME);
        System.out.println("playing Theme " + currentSongIndex);
        mediaPlayer.play();
    }

    private void generateShuffledPlaylist() {
        shuffledPlaylist.clear();
        for (int i = 1; i <= MAX_SONG_INDEX; i++) {
            shuffledPlaylist.add(i);
        }
        Collections.shuffle(shuffledPlaylist);
        playlistPointer = 0;
        System.out.println("shuffling songs");
    }

    private void playTheme(int index) {
        Media media = new Media(Objects.requireNonNull(Main.class.getResource("sound/Theme" + index + ".mp3")).toString());
        MediaPlayer newPlayer = createMediaPlayer(media);

        double volume = mediaPlayer != null ? mediaPlayer.getVolume() : DEFAULT_VOLUME;
        newPlayer.setVolume(volume);
        if (mediaPlayer != null) {
            mediaPlayer.stop();
        }
        System.out.println("playing Theme " + index);
        mediaPlayer = newPlayer;
        mediaPlayer.setOnEndOfMedia(this::skipTheme);
        mediaPlayer.play();
    }

    public void skipTheme() {
        if (shuffledPlaylist.isEmpty()) {
            generateShuffledPlaylist();
        }

        playlistPointer++;
        if (playlistPointer >= shuffledPlaylist.size()) {
            generateShuffledPlaylist();
        }

        currentSongIndex = shuffledPlaylist.get(playlistPointer);
        if (mediaPlayer != null) {
            mediaPlayer.stop();
        }
        playTheme(currentSongIndex);
    }

    public void previousTheme() {
        playlistPointer--;
        if (playlistPointer < 0) {
            playlistPointer = shuffledPlaylist.size() - 1;
        }

        currentSongIndex = shuffledPlaylist.get(playlistPointer);
        if (mediaPlayer != null) {
            mediaPlayer.stop();
        }
        playTheme(currentSongIndex);
    }

    public void toggleMusic() {
        if (mediaPlayer == null) {
            return;
        }
        MediaPlayer.Status status = mediaPlayer.getStatus();
        if (status == MediaPlayer.Status.PLAYING) {
            mediaPlayer.pause();
        } else if (status == MediaPlayer.Status.PAUSED || status == MediaPlayer.Status.STOPPED) {
            mediaPlayer.play();
        }
    }

    public void volumeUp() {
        if (mediaPlayer != null) {
            double currentVolume = mediaPlayer.getVolume();
            mediaPlayer.setVolume(Math.min(1.0, currentVolume + 0.05));
        }
    }

    public void volumeDown() {
        if (mediaPlayer != null) {
            double currentVolume = mediaPlayer.getVolume();
            mediaPlayer.setVolume(Math.max(0.0, currentVolume - 0.05));
        }
    }

}
