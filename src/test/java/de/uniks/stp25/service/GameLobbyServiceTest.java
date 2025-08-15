package de.uniks.stp25.service;

import de.uniks.stp25.model.GameMemberVM;
import de.uniks.stp25.model.User;
import de.uniks.stp25.model.dto.rx.MemberResponseDTO;
import de.uniks.stp25.model.dto.rx.UserResponseDTO;
import de.uniks.stp25.network.REST.MemberApiService;
import de.uniks.stp25.network.REST.UserApiService;
import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.plugins.RxJavaPlugins;
import io.reactivex.rxjava3.schedulers.Schedulers;
import javafx.collections.ObservableList;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GameLobbyServiceTest {

    @Mock
    private UserApiService userApiService;
    @Mock
    private MemberApiService memberApiService;
    @Mock
    private User user;

    private GameLobbyService gameLobbyService;

    @BeforeEach
    void setUp() {
        gameLobbyService = new GameLobbyService();
        gameLobbyService.userApiService = this.userApiService;
        gameLobbyService.memberApiService = this.memberApiService;
        gameLobbyService.user = this.user;

        RxJavaPlugins.setIoSchedulerHandler(scheduler -> Schedulers.trampoline());
    }

    @AfterEach
    void tearDown() {
        RxJavaPlugins.reset();
    }

    @Test
    void testGetUserByID_Success() {
        String userId = "user123";
        UserResponseDTO expectedUser = new UserResponseDTO("time", "time", userId, "Test User", "online", "avatar");
        when(userApiService.getUserByID(userId)).thenReturn(Observable.just(expectedUser));

        gameLobbyService.getUserByID(userId)
                .test()
                .assertNoErrors()
                .assertValue(user -> user.name().equals("Test User"));

        verify(userApiService).getUserByID(userId);
    }

    @Test
    void testGetUserByID_Error() {
        String userId = "user456";
        Throwable expectedError = new RuntimeException("User not found");
        when(userApiService.getUserByID(userId)).thenReturn(Observable.error(expectedError));

        gameLobbyService.getUserByID(userId)
                .test()
                .assertError(expectedError);

        verify(userApiService).getUserByID(userId);
    }

    @Test
    void testAddMember() {
        MemberResponseDTO memberDto = new MemberResponseDTO("t", "t", "g1", "user1", true, "#FF0000", false);
        UserResponseDTO userDto = new UserResponseDTO("t", "t", "user1", "Alice", "online", "avatar");
        GameMemberVM gameMember = new GameMemberVM(memberDto, userDto);

        gameLobbyService.addMember(gameMember);

        ObservableList<GameMemberVM> allMembers = gameLobbyService.getMembersObservableAll();
        assertEquals(1, allMembers.size());
        assertEquals("Alice", allMembers.getFirst().getUsername());
        assertEquals("#FF0000", gameLobbyService.getColorMap().get("user1"));
    }

    @Test
    void testRemoveMember() {
        MemberResponseDTO memberDto = new MemberResponseDTO("t", "t", "g1", "user1", true, "#FF0000", false);
        UserResponseDTO userDto = new UserResponseDTO("t", "t", "user1", "Alice", "online", "avatar");
        gameLobbyService.addMember(new GameMemberVM(memberDto, userDto));
        assertEquals(1, gameLobbyService.getMembersObservableAll().size());

        gameLobbyService.removeMember("user1");

        assertTrue(gameLobbyService.getMembersObservableAll().isEmpty());
        assertNull(gameLobbyService.getColorMap().get("user1"));
    }

}