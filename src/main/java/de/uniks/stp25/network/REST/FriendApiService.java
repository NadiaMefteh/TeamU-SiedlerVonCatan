package de.uniks.stp25.network.REST;

import de.uniks.stp25.model.dto.rx.FriendResponseDTO;
import de.uniks.stp25.model.dto.tx.UpdateFriendDTO;
import io.reactivex.rxjava3.core.Observable;
import retrofit2.http.*;

import java.util.List;

public interface FriendApiService {

    /**
     * Retrieves a list of friends based on the provided user ID and status filter.
     *
     * @param from   (req) the ID of the user to get the friends from.
     * @param status (req) the status of the friend request. (available: 'accepted', 'requested' ('requested' will return both incoming and outgoing requests))
     * @return a {@link Observable} objects that yields a list of instances of {@link FriendResponseDTO} representing the friends of the user.
     */
    @GET("users/{from}/friends")
    Observable<List<FriendResponseDTO>> getFriends(@Path("from") String from, @Query("status") String status);

    /**
     * Sends a request to add a friend.
     *
     * @param from (req) the ID of the user sending the friend request.
     * @param to   (req) the ID of the user receiving the friend request.
     * @return a {@link Observable} object that yields an instance of {@link FriendResponseDTO} representing the friendship.
     */
    @PUT("users/{from}/friends/{to}")
    Observable<FriendResponseDTO> addFriend(@Path("from") String from, @Path("to") String to);

    /**
     * Sends a request to update a friendship.
     *
     * @param from            (req) the ID of the user who sent the friend request.
     * @param to              (req) the ID of the user who received the friend request
     * @param updateFriendDTO (req) an instance of {@link UpdateFriendDTO} containing the new friendship status.
     * @return a {@link Observable that yields an instance of {@link FriendResponseDTO} representing the updated friendship.
     */
    @PATCH("users/{from}/friends/{to}")
    Observable<FriendResponseDTO> updateFriend(@Path("from") String from, @Path("to") String to, @Body UpdateFriendDTO updateFriendDTO);

    /**
     * Sends a request to delete a friendship.
     *
     * @param from (req) the ID of the user.
     * @param to   (req) the ID of the friend.
     * @return a {@link Observable} object that yields an instance of {@link FriendResponseDTO} representing the deleted friendship.
     */
    @DELETE("users/{from}/friends/{to}")
    Observable<FriendResponseDTO> deleteFriend(@Path("from") String from, @Path("to") String to);

}
