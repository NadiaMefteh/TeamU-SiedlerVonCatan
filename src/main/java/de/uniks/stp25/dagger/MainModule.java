package de.uniks.stp25.dagger;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import dagger.Module;
import dagger.Provides;
import de.uniks.stp25.App;
import de.uniks.stp25.controller.sub.InfoDialogController;
import de.uniks.stp25.controller.sub.NoPlayerToRobDialogController;
import de.uniks.stp25.controller.sub.SelectPlayerToRobController;
import de.uniks.stp25.model.GameSettings;
import de.uniks.stp25.model.User;
import de.uniks.stp25.network.REST.*;
import de.uniks.stp25.network.ws.EventListener;
import de.uniks.stp25.service.*;
import de.uniks.stp25.util.NotificationHelper;
import org.fulib.fx.FulibFxApp;

import javax.inject.Provider;
import javax.inject.Singleton;
import java.util.Locale;
import java.util.ResourceBundle;
import java.util.prefs.Preferences;

@Module
public class MainModule {

    @Provides
    FulibFxApp app(App app) {
        return app;
    }

    @Provides
    ResourceBundle bundle() {
        return ResourceBundle.getBundle(
                "de/uniks/stp25/lang/lang",
                Locale.forLanguageTag(preferences().get("language", Locale.getDefault().getLanguage()))
        );
    }

    @Provides
    @Singleton
    Preferences preferences() {
        return Preferences.userNodeForPackage(de.uniks.stp25.App.class);
    }

    @Provides
    @Singleton
    TokenStorage tokenStorage() {
        return new TokenStorage();
    }

    @Provides
    @Singleton
    AuthApiService authApiService(TokenStorage tokenStorage) {
        return SettleTPServiceGeneratorClass.createService(AuthApiService.class, tokenStorage);
    }

    @Provides
    @Singleton
    User user() {
        return new User();
    }

    @Provides
    @Singleton
    FriendApiService friendApiService(TokenStorage tokenStorage) {
        return SettleTPServiceGeneratorClass.createService(FriendApiService.class, tokenStorage);
    }

    @Provides
    @Singleton
    GameApiService gameApiService(TokenStorage tokenStorage) {
        return SettleTPServiceGeneratorClass.createService(GameApiService.class, tokenStorage);
    }

    @Provides
    @Singleton
    GameCreationService gameCreationService(GameApiService gameApiService, GameSettings gameSettings) {
        return new GameCreationService(gameApiService, gameSettings);
    }

    @Provides
    @Singleton
    GameJoinService gameJoinService(MemberApiService memberApiService) {
        return new GameJoinService(memberApiService);
    }

    @Provides
    @Singleton
    GroupApiService groupApiService(TokenStorage tokenStorage) {
        return SettleTPServiceGeneratorClass.createService(GroupApiService.class, tokenStorage);
    }

    @Provides
    @Singleton
    MemberApiService memberApiService(TokenStorage tokenStorage) {
        return SettleTPServiceGeneratorClass.createService(MemberApiService.class, tokenStorage);
    }

    @Provides
    @Singleton
    MessageApiService messageApiService(TokenStorage tokenStorage) {
        return SettleTPServiceGeneratorClass.createService(MessageApiService.class, tokenStorage);
    }

    @Provides
    UserApiService userApiService(TokenStorage tokenStorage) {
        return SettleTPServiceGeneratorClass.createService(UserApiService.class, tokenStorage);
    }

    @Provides
    PioneersApiService pioneersApiService(TokenStorage tokenStorage) {
        return SettleTPServiceGeneratorClass.createService(PioneersApiService.class, tokenStorage);
    }

    @Provides
    MapTemplatesApiService mapTemplatesApiService(TokenStorage tokenStorage) {
        return SettleTPServiceGeneratorClass.createService(MapTemplatesApiService.class, tokenStorage);
    }

    @Provides
    @Singleton
    GraphService graphService(User user, EventListener eventListener, GameSettings gameSettings) {
        return new GraphService(user, eventListener, gameSettings);
    }

    @Provides
    @Singleton
    ObjectMapper mapper() {
        return new ObjectMapper()
                .enable(DeserializationFeature.ACCEPT_SINGLE_VALUE_AS_ARRAY)
                .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
                .setSerializationInclusion(JsonInclude.Include.NON_ABSENT)
                .enable(DeserializationFeature.ACCEPT_EMPTY_ARRAY_AS_NULL_OBJECT);

    }

    @Provides
    @Singleton
    InGameService inGameService(User user, UserService userService, PioneersApiService pioneersApiService, GameApiService gameApiService, GraphService graphService, NotificationHelper notificationHelper,Provider<KnightCardService> knightCardServiceProvider) {
        return new InGameService(user, userService, pioneersApiService, gameApiService, graphService, notificationHelper, knightCardServiceProvider);
    }

    @Provides
    @Singleton
    public GameSettings provideGameSettings() {
        return new GameSettings();
    }

    @Provides
    @Singleton
    public MapEditorService provideMapEditorService() {
        return new MapEditorService();
    }

    @Provides
    @Singleton
    GameEventService gameEventService(EventListener eventListener, InGameService inGameService, BuildingsService buildingsService, User user, NotificationHelper notificationHelper) {
        return new GameEventService(eventListener, inGameService, buildingsService, user, notificationHelper);
    }

    @Provides
    @Singleton
    RobberService robberService(InGameService inGameService,
                                NotificationHelper notificationHelper,
                                Provider<SelectPlayerToRobController> selectPlayerToRobProvider,
                                Provider<NoPlayerToRobDialogController> noPlayerToRobDialogProvider) {
        return new RobberService(inGameService, notificationHelper, selectPlayerToRobProvider, noPlayerToRobDialogProvider);
    }

    @Provides
    @Singleton
    KnightCardService knightCardService(InGameService inGameService,
                                        User user,
                                        Provider<InfoDialogController> infoDialogProvider,
                                        NotificationHelper notificationHelper) {
        return new KnightCardService(inGameService, user, infoDialogProvider, notificationHelper);
    }
}