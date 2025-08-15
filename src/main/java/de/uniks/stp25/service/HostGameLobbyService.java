package de.uniks.stp25.service;

import de.uniks.stp25.model.GameSettings;
import de.uniks.stp25.model.User;
import de.uniks.stp25.model.dto.rx.GameResponseDTO;
import de.uniks.stp25.model.dto.tx.UpdateGameDTO;
import de.uniks.stp25.network.REST.GameApiService;
import de.uniks.stp25.util.Constants.GAMES_REST_STATE;
import io.reactivex.rxjava3.core.Observable;
import jakarta.inject.Inject;
import org.fulib.fx.controller.Subscriber;

public class HostGameLobbyService extends MemberGameLobbyService {


    @Inject
    public HostGameLobbyService(User user, GameApiService gameApiService, GameSettings gameSettings) {
        super(user, gameSettings, gameApiService);
    }

    public GameResponseDTO getGameResponseDTO() {
        return gameResponseDTO;
    }

    public void tryKickPlayer(Subscriber subscriber, String playerID) {
        subscriber.subscribe(memberApiService.deleteMember(gameResponseDTO._id(), playerID),
                memberResponseDTO -> {
                }, throwable -> System.out.println("Error while kicking player: " + throwable.getMessage() + "\ngameID: " +
                        gameResponseDTO._id() + "\nplayerID: " + playerID));
    }

    public Observable<GAMES_REST_STATE> deleteGame() {
        return gameApiService.deleteGame(gameResponseDTO._id())
                .map(
                        gameResponseDTO -> GAMES_REST_STATE.SUCCESS)
                .doOnError(throwable -> System.out.println("Failed to delete the game: " + gameResponseDTO._id() + "." +
                        "\nErrormessage: " + throwable.getMessage()));
    }

    public void updateSettings(Subscriber subscriber, String gamePW) {
        subscriber.subscribe(
                gameApiService.updateGame(gameResponseDTO._id(), new UpdateGameDTO(gameResponseDTO.name(),
                        gameResponseDTO.owner(), false, gameSettings.toDto(), gamePW)),
                gameResponseDTO -> gameSettings.updateMemberGameSettings(gameResponseDTO.settings()),
                throwable -> System.err.println("Error while sending game settings: " + throwable.getMessage())
        );
    }

    public Observable<GameResponseDTO> startGame() {
        UpdateGameDTO update = new UpdateGameDTO(null, null, true, null, null);
        return gameApiService.updateGame(gameResponseDTO._id(), update);
    }

}
