package de.uniks.stp25.service;

import de.uniks.stp25.model.GameSettings;
import de.uniks.stp25.model.User;
import de.uniks.stp25.model.dto.rx.GameResponseDTO;
import de.uniks.stp25.model.dto.rx.MemberResponseDTO;
import de.uniks.stp25.model.dto.tx.UpdateMemberDTO;
import de.uniks.stp25.network.REST.GameApiService;
import de.uniks.stp25.network.REST.MemberApiService;
import io.reactivex.rxjava3.core.Observable;
import javafx.application.Platform;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import org.fulib.fx.controller.Subscriber;

import javax.inject.Inject;

public class MemberGameLobbyService {

    @Inject
    User user;
    @Inject
    MemberApiService memberApiService;
    @Inject
    GameSettings gameSettings;

    private final ObjectProperty<String> gameTitle = new SimpleObjectProperty<>();
    protected GameResponseDTO gameResponseDTO;
    @Inject
    GameApiService gameApiService;

    @Inject
    public MemberGameLobbyService(User user, GameSettings gameSettings, GameApiService gameApiService) {

        this.user = user;
        this.gameSettings = gameSettings;
        this.gameApiService = gameApiService;
    }

    public Observable<MemberResponseDTO> leaveGame(String gameId) {
        return memberApiService.deleteMember(gameId, user.getUserID());
    }

    public void toggleReady(Subscriber subscriber) {
        subscriber.subscribe(memberApiService.updateMember(gameResponseDTO._id(), user.getUserID(), new UpdateMemberDTO(!user.isReady(), null, user.isSpectator())),
                memberResponseDTO -> {
                    user.setReady(memberResponseDTO.ready());
                    user.setSpectator(memberResponseDTO.spectator());
                    Platform.runLater(() -> { // unnötig?!. Nach Release entfernen
                    });
                },
                throwable -> System.err.println("Error while toggling ready: " + throwable.getMessage()));
    }

    public void updateColor(Subscriber subscriber, String newColor) {
        subscriber.subscribe(
                memberApiService.updateMember(gameResponseDTO._id(), user.getUserID(), new UpdateMemberDTO(user.isReady(), newColor, user.isSpectator())),
                memberResponseDTO -> user.setColor(memberResponseDTO.color()),
                throwable -> System.err.println("Error while updating color: " + throwable.getMessage())
        );
    }

    public String getGameID() {
        return gameResponseDTO._id();
    }

    public void setGameResponseDTO(GameResponseDTO gameResponseDTO) {
        this.gameResponseDTO = gameResponseDTO;
        this.gameTitle.set("Game Lobby:\n" + gameResponseDTO.name());
        if (gameResponseDTO.settings() != null) {
            this.gameSettings.updateMemberGameSettings(gameResponseDTO.settings());
        }
    }

}
