package de.uniks.stp25.service;

import de.uniks.stp25.model.GameMemberVM;
import de.uniks.stp25.model.User;
import de.uniks.stp25.model.dto.rx.MemberResponseDTO;
import de.uniks.stp25.model.dto.rx.UserResponseDTO;
import de.uniks.stp25.network.REST.MemberApiService;
import de.uniks.stp25.network.REST.UserApiService;
import io.reactivex.rxjava3.core.Observable;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import javax.inject.Inject;
import javax.inject.Singleton;
import java.util.HashMap;
import java.util.List;

@Singleton
public class GameLobbyService {

    @Inject
    public GameLobbyService() {
    }

    @Inject
    MemberApiService memberApiService;
    @Inject
    UserApiService userApiService;
    @Inject
    User user;

    protected final ObservableList<GameMemberVM> memberListAll = FXCollections.observableArrayList();
    protected final ObservableList<GameMemberVM> memberListHost = FXCollections.observableArrayList();
    protected final ObservableList<GameMemberVM> memberListHostNoSpectator = FXCollections.observableArrayList();
    private final HashMap<String, String> colorMap = new HashMap<>();

    public Observable<List<MemberResponseDTO>> getMembers(String gameID) {
        return memberApiService.getMembers(gameID);
    }

    public Observable<UserResponseDTO> getUserByID(String memberID) {
        return userApiService.getUserByID(memberID);
    }

    public void addMember(GameMemberVM gameMemberVM) {
        memberListAll.add(gameMemberVM);
        colorMap.put(gameMemberVM.getUserId(), gameMemberVM.getColor());
        if (!gameMemberVM.getUserId().equals(user.getUserID())) {
            memberListHost.add(gameMemberVM);
        }
        if (!gameMemberVM.getUserId().equals(user.getUserID()) && !gameMemberVM.isSpectator()) {
            memberListHostNoSpectator.add(gameMemberVM);
        }
    }

    public void updateMember(MemberResponseDTO memberResponseDTO, UserResponseDTO userResponseDTO) {
        GameMemberVM updatedVM = new GameMemberVM(memberResponseDTO, userResponseDTO);
        for (int i = 0; i < memberListAll.size(); i++) {
            GameMemberVM vm = memberListAll.get(i);
            if (vm.getUserId().equals(memberResponseDTO.userId())) {
                colorMap.put(memberResponseDTO.userId(), memberResponseDTO.color());

                memberListAll.set(i, updatedVM);
            }
        }
        if (!memberResponseDTO.userId().equals(user.getUserID())) {
            for (int i = 0; i < memberListHost.size(); i++) {
                GameMemberVM vm = memberListHost.get(i);
                if (vm.getUserId().equals(memberResponseDTO.userId())) {
                    memberListHost.set(i, updatedVM);
                }
            }
            for (int i = 0; i < memberListHostNoSpectator.size(); i++) {
                GameMemberVM vm = memberListHostNoSpectator.get(i);
                if (vm.getUserId().equals(memberResponseDTO.userId())) {
                    memberListHostNoSpectator.set(i, updatedVM);
                }
            }
        }
    }

    public void removeMember(String userID) {
        memberListAll.removeIf(gameMemberVM -> gameMemberVM.getUserId().equals(userID));
        memberListHost.removeIf(gameMemberVM -> gameMemberVM.getUserId().equals(userID));
        memberListHostNoSpectator.removeIf(gameMemberVM -> gameMemberVM.getUserId().equals(userID));
        colorMap.remove(userID);
    }

    public void resetLists() {
        memberListAll.clear();
        memberListHost.clear();
        memberListHostNoSpectator.clear();
        colorMap.clear();
    }

    public ObservableList<GameMemberVM> getMembersObservableAll() {
        return memberListAll;
    }

    public ObservableList<GameMemberVM> getMembersObservableHost() {
        return memberListHost;
    }

    public ObservableList<GameMemberVM> getMembersObservableHostNoSpectator() {
        return memberListHostNoSpectator;
    }

    public HashMap<String, String> getColorMap() {
        return colorMap;
    }

}
