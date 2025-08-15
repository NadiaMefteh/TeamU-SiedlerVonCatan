package de.uniks.stp25.service;


import de.uniks.stp25.model.dto.tx.CreateUserDTO;
import de.uniks.stp25.model.dto.tx.UpdateUserDTO;
import de.uniks.stp25.network.REST.AuthApiService;
import de.uniks.stp25.network.REST.UserApiService;
import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Observable;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static de.uniks.stp25.DummyCollection.createUserDtoAlice;
import static de.uniks.stp25.DummyCollection.userAlice;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class UserServiceTest {

    @Mock
    UserApiService userApiService;

    @InjectMocks
    UserService userService;

    @Mock
    AuthApiService authApiService;

    //test if the createUser gets called properly
    @Test
    void createUser() {
        when(userApiService.createUser(any(CreateUserDTO.class)))
                .thenReturn(Observable.just(userAlice));

        userService.createUser(
                createUserDtoAlice.name(),
                createUserDtoAlice.avatar(),
                createUserDtoAlice.password()
        ).test().assertValue(userAlice);
        ArgumentCaptor<CreateUserDTO> captor = ArgumentCaptor.forClass(CreateUserDTO.class);
        verify(userApiService).createUser(captor.capture());

        assertEquals(createUserDtoAlice.name(), captor.getValue().name());
        assertEquals(createUserDtoAlice.password(), captor.getValue().password());
    }

    @Test
    void getUserByID() {
        when(userApiService.getUserByID(userAlice._id()))
                .thenReturn(Observable.just(userAlice));

        userService.getUserByID(userAlice._id())
                .test()
                .assertValue(user -> user.name().equals("alice"))
                .assertComplete();

        verify(userApiService).getUserByID(userAlice._id());
    }

    // Test if the updateUser works properly
    @Test
    void updateUser() {
        String newStatus = "offline";
        when(userApiService.updateUser(eq(userAlice._id()), any(UpdateUserDTO.class)))
                .thenReturn(Observable.just(userAlice));

        userService.updateUser(userAlice._id(), null, newStatus, null, null).test().assertComplete();


        ArgumentCaptor<UpdateUserDTO> captor = ArgumentCaptor.forClass(UpdateUserDTO.class);
        verify(userApiService).updateUser(eq(userAlice._id()), captor.capture());

        assertEquals(newStatus, captor.getValue().status());
        assertNull(captor.getValue().name());
        assertNull(captor.getValue().password());
    }

    // Test if the logout works properly
    @Test
    void testLogout() {
        when(authApiService.logout()).thenReturn(Completable.complete());

        userService.logout()
                .test()
                .assertComplete()
                .assertNoErrors();

        verify(authApiService).logout();
    }

}
