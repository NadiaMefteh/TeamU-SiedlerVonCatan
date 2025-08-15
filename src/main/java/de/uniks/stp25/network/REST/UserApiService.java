package de.uniks.stp25.network.REST;

import de.uniks.stp25.model.dto.rx.UserResponseDTO;
import de.uniks.stp25.model.dto.tx.CreateUserDTO;
import de.uniks.stp25.model.dto.tx.UpdateUserDTO;
import io.reactivex.rxjava3.core.Observable;
import retrofit2.Call;
import retrofit2.http.*;

import java.util.List;

public interface UserApiService {

    /**
     * Retrieves a list of users based on the provided user IDs and status filter.
     *
     * @param ids    (opt) a list of user IDs to filter the users by.
     * @param status (req) the status to filter users by. (available: 'online', 'offline')
     * @return a {@link Observable} object that yield a list of instances of {@link UserResponseDTO} representing users matching the provided filters.
     */
    @GET("users")
    Observable<List<UserResponseDTO>> getUsers(@Query("ids") List<String> ids, @Query("status") String status);

    /**
     * Sends a request to create a new user account.
     *
     * @param createUserDTO (req) an instance of {@link CreateUserDTO} containing the information of the user to be created.
     * @return a {@link Observable} that yields an instance of an instance of {@link UserResponseDTO} representing the newly created user.
     */
    @POST("users")
    Observable<UserResponseDTO> createUser(@Body CreateUserDTO createUserDTO);

    /**
     * Retrieves a specific user based on the provided ID.
     *
     * @param id (req) the ID of the user to be retrieved.
     * @return a {@link Observable} object that yields an instance of {@link UserResponseDTO} representing the user matching the provided ID.
     */
    @GET("users/{id}")
    Observable<UserResponseDTO> getUserByID(@Path("id") String id);

    /**
     * Sends a request to update a user.
     *
     * @param updateUserDTO (req) an instance of {@link UpdateUserDTO} containing the updated user details.
     * @param id            (req) the ID of the user to be updated.
     * @return a {@link Observable} objects that yields an instance of {@link UserResponseDTO} representing the updated user.
     */
    @PATCH("users/{id}")
    Observable<UserResponseDTO> updateUser(@Path("id") String id, @Body UpdateUserDTO updateUserDTO);

    /**
     * Sends a request to delete a user.
     *
     * @param id (req) the ID of the user to be deleted.
     * @return a {@link Call} that yields an instance of {@link UserResponseDTO} representing the deleted user.
     */
    @DELETE("users/{id}")
    Observable<UserResponseDTO> deleteUser(@Path("id") String id);

}
