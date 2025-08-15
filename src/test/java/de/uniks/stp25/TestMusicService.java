package de.uniks.stp25;

import de.uniks.stp25.service.MusicService;

import javax.inject.Inject;


public class TestMusicService extends MusicService {
    @Inject
    public TestMusicService() {
        super();
    }

    @Override
    public void playBackgroundMusic() {
    }

    @Override
    public void toggleMusic() {
    }

    @Override
    public void volumeUp() {
    }

    @Override
    public void volumeDown() {
    }

    @Override
    public void skipTheme() {
    }

    @Override
    public void previousTheme() {
    }
}
