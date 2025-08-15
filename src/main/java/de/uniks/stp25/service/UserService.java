package de.uniks.stp25.service;

import de.uniks.stp25.model.dto.rx.UserResponseDTO;
import de.uniks.stp25.model.dto.tx.CreateUserDTO;
import de.uniks.stp25.model.dto.tx.UpdateUserDTO;
import de.uniks.stp25.network.REST.AuthApiService;
import de.uniks.stp25.network.REST.UserApiService;
import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Observable;

import javax.inject.Inject;

public class UserService {

    @Inject
    UserApiService userApiService;
    @Inject
    AuthApiService authApiService;

    @Inject
    public UserService() {
    }

    public Observable<UserResponseDTO> createUser(String username, String avatar, String password) {
        return userApiService.createUser(new CreateUserDTO(username, avatar, password));
    }

    public Observable<UserResponseDTO> getUserByID(String id) {
        return userApiService.getUserByID(id);
    }

    public Observable<UserResponseDTO> updateUser(String id, String name, String status, String avatar, String password) {
        UpdateUserDTO update = new UpdateUserDTO(name, status, avatar, password);
        return userApiService.updateUser(id, update);
    }

    public Completable logout() {
        return authApiService.logout();
    }

}


