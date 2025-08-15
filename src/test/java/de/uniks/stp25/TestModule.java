package de.uniks.stp25;


import dagger.Module;
import dagger.Provides;
import de.uniks.stp25.network.REST.SettleTPServiceGeneratorClass;
import de.uniks.stp25.network.ws.EventListener;
import de.uniks.stp25.service.AuthService;
import de.uniks.stp25.service.MusicService;
import de.uniks.stp25.service.PrefService;
import de.uniks.stp25.util.NotificationHelper;
import org.fulib.fx.dagger.FrameworkComponent;
import org.mockito.Mockito;

import javax.inject.Singleton;


@Module
public class TestModule {


    @Provides
    @Singleton
    AuthService provideAuthService() {
        return Mockito.mock(AuthService.class);
    }

    @Provides
    @Singleton
    PrefService prefService() {
        return Mockito.mock(PrefService.class);
    }

    @Provides
    @Singleton
    EventListener provideEventListener() {
        return Mockito.mock(EventListener.class);
    }

    @Provides
    @Singleton
    MusicService musicService(TestMusicService testMusicService) {
        return testMusicService;
    }

    @Provides
    // Framework component is needed for the tests to work properly
    @SuppressWarnings("UnstableApiUsage")
    @Singleton
    FrameworkComponent provideFrameworkComponent() {
        return Mockito.mock(FrameworkComponent.class);
    }

    @Provides
    @Singleton
    SettleTPServiceGeneratorClass provideSettleTPServiceGeneratorClass() {
        return Mockito.mock(SettleTPServiceGeneratorClass.class);
    }

    @Provides
    @Singleton
    NotificationHelper provideNotificationHelper() {
        return Mockito.mock(NotificationHelper.class);
    }


}

