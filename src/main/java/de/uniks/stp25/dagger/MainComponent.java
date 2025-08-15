package de.uniks.stp25.dagger;

import dagger.BindsInstance;
import dagger.Component;
import de.uniks.stp25.App;
import de.uniks.stp25.Routing;
import de.uniks.stp25.model.User;
import de.uniks.stp25.network.REST.MemberApiService;
import de.uniks.stp25.service.TokenStorage;

import javax.inject.Singleton;

@Component(modules = {MainModule.class, MusicServiceModule.class})
@Singleton
public interface MainComponent {

    Routing routes();

    App app();

    MemberApiService memberApiService();

    TokenStorage tokenStorage();

    User user();

    @Component.Builder
    interface Builder {
        @BindsInstance
        Builder mainApp(App app);

        MainComponent build();
    }
}