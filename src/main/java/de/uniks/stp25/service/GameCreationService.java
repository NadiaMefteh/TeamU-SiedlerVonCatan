package de.uniks.stp25.service;

import de.uniks.stp25.model.GameSettings;
import de.uniks.stp25.model.dto.rx.GameResponseDTO;
import de.uniks.stp25.model.dto.tx.CreateGameDTO;
import de.uniks.stp25.network.REST.GameApiService;
import de.uniks.stp25.util.Constants.GAME_STATE;
import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.schedulers.Schedulers;
import javafx.application.Platform;
import retrofit2.HttpException;

import javax.inject.Inject;
import java.util.List;

import static de.uniks.stp25.network.REST.ApiGeneral.handleGameCreationStatusCode;

public class GameCreationService {

    private GameResponseDTO gameResponseDTO;
    private List<GameResponseDTO> gameList;

    @Inject
    GameApiService gameApiService;
    @Inject
    GameSettings gameSettings;

    @Inject
    public GameCreationService(GameApiService gameApiService, GameSettings gameSettings) {
        this.gameApiService = gameApiService;
        this.gameSettings = gameSettings;
    }

    public void setGameList(List<GameResponseDTO> gameList) {
        this.gameList = gameList;
    }

    /**
     * Sends a REST-Request to the server to create a new game on which the currentPlayer is the owner.
     * Also checks that the username is none empty and that the password is strong enough.
     * The response updates the observable state to inform the controller about the latest state. The controller then
     * fetches the gameID from the GameCreationService and gives it to the next Controller and changes the view.
     *
     * @param gameName     the name of the newly created game.
     * @param gamePassword the password for entering the gameLobby.
     */
    public Observable<GAME_STATE> tryCreateGame(String gameName, String gamePassword) {
        if (gameName.isBlank() || gameNameAlreadyExists(gameName)) {
            return Observable.just(GAME_STATE.INVALID_GAMENAME);
        } else if (gamePassword.isBlank() || gamePassword.length() < 8) {
            return Observable.just(GAME_STATE.INVALID_PASSWORD);
        } else {
            return gameApiService.createGame(new CreateGameDTO(gameName, false, gameSettings.toDto(), gamePassword))
                    .subscribeOn(Schedulers.io())
                    .observeOn(Schedulers.from(Platform::runLater)) // change UI on JavaFX-Thread,
                    .map(gameResponseDTO -> {   // map does something for every item and returns something
                        this.gameResponseDTO = gameResponseDTO;
                        return GAME_STATE.GAME_CREATED;
                    })
                    .onErrorResumeNext(
                            e -> {
                                if (e instanceof HttpException httpError) {
                                    return Observable.just(handleGameCreationStatusCode(httpError.code()));
                                } else {
                                    return Observable.just(GAME_STATE.CLIENT_ERROR);
                                }
                            });
        }
    }

    // returns gameID for the controller to start entering the correct game stage
    public GameResponseDTO getGame() {
        if (gameResponseDTO == null) {
            throw new RuntimeException("Called gameResponseDTO before it was successfully set by the API-Call.");
        }
        return gameResponseDTO;
    }

    /*-------------------------- helper-methods --------------------------------------------- */

    // Cached. Otherwise, I would need a sync call.
    private boolean gameNameAlreadyExists(String gameName) {
        if (gameList != null) {
            for (GameResponseDTO gameResponseDTO : gameList) {
                if (gameResponseDTO.name().equals(gameName)) {
                    return true;
                }
            }
        } else {
            System.err.println("gameList in GameCreationService was null");
        }
        return false;
    }

    /*-------------------------- helper-methods --------------------------------------------- */

}
