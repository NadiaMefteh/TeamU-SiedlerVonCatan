package de.uniks.stp25;


import dagger.Component;
import de.uniks.stp25.controller.LobbyControllerTest;
import de.uniks.stp25.controller.LoginControllerTest;
import de.uniks.stp25.controller.sub.*;
import de.uniks.stp25.dagger.MainComponent;
import de.uniks.stp25.dagger.MainModule;

import javax.inject.Singleton;

@Component(modules = {MainModule.class, TestModule.class})
@Singleton
public interface TestComponent extends MainComponent {

    void inject(LoginControllerTest test);

    void inject(AutoLoginDialogSubComponentTest test);

    void inject(HoverCardControllerTest test);

    void inject(HoverCardRoadTest test);

    void inject(InGameVictoryControllerTest test);

    void inject(PlayerCardControllerTest test);

    void inject(LobbyControllerTest test);

    void inject(BaseGameLobbyController test);

    void inject(TradingWithBankSubComponentTest test);

    void inject(ChatSubComponentTest test);

    void inject(GameCreationControllerTest test);

    void inject(DiscardCardSubComponentTest test);

    void inject(BuyDevelopmentCardSubComponentTest test);

    void inject(GamesControllerTest test);

    void inject(HarborConfirmationDialogTest test);

    void inject(HostGameLobbyControllerTest test);

    void inject(OnlineUsersControllerTest test);


    @Component.Builder
    interface Builder extends MainComponent.Builder {

        @Override
        TestComponent build();
    }
}
