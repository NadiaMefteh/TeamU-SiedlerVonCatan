package de.uniks.stp25;

import de.uniks.stp25.controller.*;
import de.uniks.stp25.controller.sub.MemberGameLobbyController;
import de.uniks.stp25.controller.sub.GameCreationController;
import de.uniks.stp25.controller.sub.GameJoinController;
import de.uniks.stp25.controller.sub.*;
import org.fulib.fx.annotation.Route;

import javax.inject.Inject;
import javax.inject.Provider;
import javax.inject.Singleton;

@Singleton
public class Routing {

    @Inject
    public Routing() {

    }

    @Route("/lobby")
    @Inject
    Provider<LobbyController> lobby;

    @Route("/gameLobby")
    @Inject
    Provider<GameLobbyController> gameLobby;

    @Inject
    @Route("/login")
    public Provider<LoginController> loginController;

    @Inject
    @Route("/createAccount")
    public Provider<CreateAccountController> createAccountController;

    @Inject
    @Route("/lobby/gameCreation")
    public Provider<GameCreationController> gameCreationController;

    @Inject
    @Route("/lobby/memberGameLobby")
    public Provider<MemberGameLobbyController> gameStage;

    @Inject
    @Route("/lobby/gameJoin")
    public Provider<GameJoinController> gameJoinController;

    @Inject
    @Route("/lobby/hostGameLobby")
    public Provider<HostGameLobbyController> hostGameLobbyController;

    @Inject
    @Route("/InGame")
    public Provider<InGameController> inGameControllerProvider;

    @Inject
    @Route("/InGame/tradeMenu_PtP")
    public Provider<TradeMenuPtPInitController> tradeMenuPtPController;

    @Inject
    @Route("/InGame/tradeMenu_PtP_Choose")
    public Provider<TradeMenuPtPChooseController> tradeMenuPtPChooseController;

    @Inject
    @Route("/InGame/tradeMenu_PtP_AcceptOffer")
    public Provider<TradeMenuPtPAcceptOfferController> tradeMenuPtPAcceptOfferController;

    @Inject
    @Route("/mapEditor")
    public Provider<MapEditorController> MapEditorController;

    @Inject
    @Route("/mapEditorLobby")
    public Provider<MapEditorLobbyController> MapEditorLobbyController;

}