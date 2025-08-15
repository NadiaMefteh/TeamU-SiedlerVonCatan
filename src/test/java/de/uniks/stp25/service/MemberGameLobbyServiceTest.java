package de.uniks.stp25.service;

import de.uniks.stp25.model.GameSettings;
import de.uniks.stp25.model.User;
import de.uniks.stp25.model.dto.GameSettingsDTO;
import de.uniks.stp25.model.dto.rx.GameResponseDTO;
import de.uniks.stp25.model.dto.rx.MemberResponseDTO;
import de.uniks.stp25.model.dto.tx.UpdateMemberDTO;
import de.uniks.stp25.network.REST.GameApiService;
import de.uniks.stp25.network.REST.MemberApiService;
import io.reactivex.rxjava3.core.Observable;
import io.reactivex.rxjava3.plugins.RxJavaPlugins;
import io.reactivex.rxjava3.schedulers.Schedulers;
import javafx.application.Platform;
import org.fulib.fx.controller.Subscriber;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.Spy;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(org.mockito.junit.jupiter.MockitoExtension.class)
class MemberGameLobbyServiceTest {

    @Mock
    User user;
    @Mock
    GameApiService gameApiService;
    @Mock
    MemberApiService memberApiService;
    @Spy
    GameSettings gameSettings = new GameSettings();

    Subscriber subscriber;
    MemberGameLobbyService memberGameLobbyService;

    final GameSettingsDTO defaultSettings = new GameSettingsDTO(2, 10, null, true, 0);
    final GameResponseDTO testGame = new GameResponseDTO(null, null, "game123", "TestGame", "owner123", 2, false, defaultSettings);

    @BeforeAll
    static void initFx() {
        try {
            Platform.startup(() -> {
            });
        } catch (IllegalStateException ignored) {

        }
    }

    @SuppressWarnings("resource")
    @BeforeEach
    void setUp() {
        // Initialisiere die Mocks für diesen Test
        MockitoAnnotations.openMocks(this);

        memberGameLobbyService = new MemberGameLobbyService(user, gameSettings, gameApiService);
        memberGameLobbyService.memberApiService = this.memberApiService;

        memberGameLobbyService.setGameResponseDTO(testGame);

        if (subscriber != null) subscriber.dispose();
        subscriber = new Subscriber();

        RxJavaPlugins.setIoSchedulerHandler(scheduler -> Schedulers.trampoline());
        RxJavaPlugins.setComputationSchedulerHandler(scheduler -> Schedulers.trampoline());
        RxJavaPlugins.setNewThreadSchedulerHandler(scheduler -> Schedulers.trampoline());
    }

    @AfterEach
    void resetRxJavaSchedulers() {
        RxJavaPlugins.reset();
    }

    @Test
    void testLeaveGame() {
        when(user.getUserID()).thenReturn("user123");
        when(memberApiService.deleteMember("game123", "user123"))
                .thenReturn(Observable.just(new MemberResponseDTO(null, null, "game123", "user123", false, null, false)));

        memberGameLobbyService.leaveGame("game123").test().assertComplete();

        verify(memberApiService).deleteMember("game123", "user123");
    }

    @Test
    void testGetGameID() {
        assertEquals("game123", memberGameLobbyService.getGameID());
    }

    @Test
    void testSetGameResponseDTO() {
        GameSettingsDTO newSettings = new GameSettingsDTO(3, 12, null, true, 0);
        GameResponseDTO newDto = new GameResponseDTO(null, null, "345", "New Game", "newOwner", 3, false, newSettings);

        memberGameLobbyService.setGameResponseDTO(newDto);

        assertEquals("345", memberGameLobbyService.getGameID());

        assertEquals(3, gameSettings.getMapRadius());
        assertEquals(12, gameSettings.getVictoryPoints());
    }

    @Test
    void testToggleReady() {
        when(user.getUserID()).thenReturn("user123");
        when(user.isReady()).thenReturn(false);

        MemberResponseDTO serverResponse = new MemberResponseDTO(null, null, "game123", "user123", true, null, false);
        when(memberApiService.updateMember(eq("game123"), eq("user123"), any(UpdateMemberDTO.class)))
                .thenReturn(Observable.just(serverResponse));

        memberGameLobbyService.toggleReady(subscriber);

        ArgumentCaptor<UpdateMemberDTO> captor = ArgumentCaptor.forClass(UpdateMemberDTO.class);
        verify(memberApiService).updateMember(eq("game123"), eq("user123"), captor.capture());
        assertTrue(captor.getValue().ready());

        // Verify that the callback was executed because of Schedulers.trampoline()
        verify(user).setReady(true);
    }

    @Test
    void testToggleReadyWhenAlreadyReady() {
        when(user.getUserID()).thenReturn("user123");
        when(user.isReady()).thenReturn(true);

        MemberResponseDTO serverResponse = new MemberResponseDTO(null, null, "game123", "user123", false, null, false);
        when(memberApiService.updateMember(eq("game123"), eq("user123"), any(UpdateMemberDTO.class)))
                .thenReturn(Observable.just(serverResponse));

        memberGameLobbyService.toggleReady(subscriber);

        ArgumentCaptor<UpdateMemberDTO> captor = ArgumentCaptor.forClass(UpdateMemberDTO.class);
        verify(memberApiService).updateMember(eq("game123"), eq("user123"), captor.capture());
        assertFalse(captor.getValue().ready());

        // Verify that the callback was executed
        verify(user).setReady(false);
    }

    @Test
    void testUpdateColor() {
        String newColor = "#FF0000";
        when(user.getUserID()).thenReturn("user123");
        MemberResponseDTO serverResponse = new MemberResponseDTO(null, null, "game123", "user123", false, newColor, false);
        when(memberApiService.updateMember(eq("game123"), eq("user123"), any(UpdateMemberDTO.class)))
                .thenReturn(Observable.just(serverResponse));

        memberGameLobbyService.updateColor(subscriber, newColor);

        ArgumentCaptor<UpdateMemberDTO> captor = ArgumentCaptor.forClass(UpdateMemberDTO.class);
        verify(memberApiService).updateMember(eq("game123"), eq("user123"), captor.capture());
        assertEquals(newColor, captor.getValue().color());

        // Verify that the callback was executed
        verify(user).setColor(newColor);
    }
}