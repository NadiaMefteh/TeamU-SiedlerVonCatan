package de.uniks.stp25.service;

import de.uniks.stp25.model.dto.rx.GameResponseDTO;
import de.uniks.stp25.model.dto.tx.CreateMemberDTO;
import de.uniks.stp25.network.REST.MemberApiService;
import de.uniks.stp25.util.Constants;
import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.schedulers.Schedulers;
import javafx.application.Platform;
import retrofit2.HttpException;

import javax.inject.Inject;
import java.util.Objects;

import static de.uniks.stp25.network.REST.ApiGeneral.handleGameJoinStatusCode;

public class GameJoinService {

    @Inject
    MemberApiService memberApiService;

    private GameResponseDTO gameResponseDTO;

    @Inject
    public GameJoinService(MemberApiService memberApiService) {
        this.memberApiService = memberApiService;
    }

    public void setGame(GameResponseDTO gameResponseDTO) {
        this.gameResponseDTO = gameResponseDTO;
    }

    public Observable<Constants.GAME_JOIN_STATE> tryJoinGame(String password) {
        if (gameResponseDTO == null) {
            throw new IllegalStateException("gameResponseDTO is null. The gameResponseDTO has to be set before joining the game");
        }
        return memberApiService.createMember(gameResponseDTO._id(), new CreateMemberDTO(false, null, false, password))
                .subscribeOn(Schedulers.io())
                .observeOn(Schedulers.from(Platform::runLater))     // change UI on JavaFX-Thread
                .map(
                        memberResponseDTO -> {
                            if (!Objects.equals(gameResponseDTO._id(), memberResponseDTO.gameId())) {
                                System.out.println("Joined the wrong game. Expected: " + gameResponseDTO._id() + " but got: " +
                                        memberResponseDTO.gameId());
                            }
                            return Constants.GAME_JOIN_STATE.GAME_JOINED;
                        })
                .onErrorResumeNext(
                        e -> {
                            if (e instanceof HttpException httpError) {
                                return Observable.just(handleGameJoinStatusCode(httpError.code()));
                            } else {
                                return Observable.just(Constants.GAME_JOIN_STATE.CLIENT_ERROR);
                            }
                        });
    }

    public Observable<Constants.GAME_JOIN_STATE> tryJoinGameSpectator(String password) {
        if (gameResponseDTO == null) {
            throw new IllegalStateException("gameResponseDTO is null. The gameResponseDTO has to be set before joining the game");
        }
       return memberApiService.createMember(gameResponseDTO._id(), new CreateMemberDTO(false, null, true, password))
                .subscribeOn(Schedulers.io())
                .observeOn(Schedulers.from(Platform::runLater))     // change UI on JavaFX-Thread
                .map(
                        memberResponseDTO -> {
                            if (!Objects.equals(gameResponseDTO._id(), memberResponseDTO.gameId())) {
                                System.out.println("Joined the wrong game. Expected: " + gameResponseDTO._id() + " but got: " +
                                        memberResponseDTO.gameId());
                            }
                            return Constants.GAME_JOIN_STATE.GAME_JOINED;
                        })
                .onErrorResumeNext(
                        e -> {
                            if (e instanceof HttpException httpError) {
                                return Observable.just(handleGameJoinStatusCode(httpError.code()));
                            } else {
                                return Observable.just(Constants.GAME_JOIN_STATE.CLIENT_ERROR);
                            }
                        });
    }

    // returns gameID for the controller to start entering the correct game stage
    public GameResponseDTO getGame() {
        return gameResponseDTO;
    }

}
