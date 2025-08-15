package de.uniks.stp25.network.REST;

import de.uniks.stp25.model.dto.rx.LoginResultDTO;
import de.uniks.stp25.model.dto.tx.LoginDTO;
import de.uniks.stp25.model.dto.tx.RefreshDTO;
import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Observable;
import retrofit2.http.Body;
import retrofit2.http.POST;

public interface AuthApiService {

    /**
     * Sends a login request to authenticate a user.
     *
     * @param loginDTO (req) an instance of {@link LoginDTO} containing the username and password for authentication.
     * @return a {@link Observable} that yields an instance of {@link LoginResultDTO} containing the authentication details.
     */
    @POST("auth/login")
    Observable<LoginResultDTO> login(@Body LoginDTO loginDTO);

    /**
     * Sends a login request using a valid refresh token.
     *
     * @param refreshDTO (req) an instance of {@link RefreshDTO} containing the current refresh token.
     * @return a {@link Observable} object that yields an instance of {@link LoginResultDTO} containing the newly issued authentication details.
     */
    @POST("auth/refresh")
    Observable<LoginResultDTO> refresh(@Body RefreshDTO refreshDTO);

    /**
     * Logs out the current user.
     */
    @POST("auth/logout")
    Completable logout();

}