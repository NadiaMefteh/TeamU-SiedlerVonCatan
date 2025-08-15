package de.uniks.stp25.dagger;


import dagger.Module;
import dagger.Provides;
import de.uniks.stp25.service.MusicService;
import javax.inject.Singleton;

@Module
public class MusicServiceModule {

    @Provides
    @Singleton
    MusicService provideMusicService() {
        return new MusicService();
    }
}