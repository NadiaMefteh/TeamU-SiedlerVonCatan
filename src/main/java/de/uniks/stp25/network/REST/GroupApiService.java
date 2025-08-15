package de.uniks.stp25.network.REST;

import de.uniks.stp25.model.dto.rx.GroupResponseDTO;
import de.uniks.stp25.model.dto.tx.CreateGroupDTO;
import de.uniks.stp25.model.dto.tx.UpdateGroupDTO;
import io.reactivex.rxjava3.core.Observable;
import retrofit2.http.*;

import java.util.List;

public interface GroupApiService {

    /**
     * Retrieves all groups based on the provided member IDs.
     *
     * @param members (opt) a string of member IDs separated by comma. If specified, returns only groups with the exact member list (order-insensitive).
     * @return a {@link Observable} object that yields a list of instance of {@link GroupResponseDTO} representing the groups the current user is a member of.
     */
    @GET("groups")
    Observable<List<GroupResponseDTO>> getGroups(@Query("members") String members);

    /**
     * Sends a request to create a new group.
     *
     * @param createGroupDTO (req) an instance of {@link CreateGroupDTO} containing the information of the group to be created.
     * @return a {@link Observable} object that yields an instance of {@link GroupResponseDTO} representing the newly created group.
     */
    @POST("groups")
    Observable<GroupResponseDTO> createGroup(@Body CreateGroupDTO createGroupDTO);

    /**
     * Retrieves a specific group based on the provided ID.
     *
     * @param id (req) the ID of the group to be retrieved.
     * @return a {@link Observable} object that yields an instance of {@link GroupResponseDTO} representing the group.
     */
    @GET("groups/{id}")
    Observable<GroupResponseDTO> getGroupByID(@Path("id") String id);

    /**
     * Sends a request to update a group.
     *
     * @param id             (req) the ID of the group to be updated.
     * @param updateGroupDTO (req) an instance of {@link UpdateGroupDTO} containing the updated group information.
     * @return a {@link Observable} object that yields an instance of {@link GroupResponseDTO} representing the updated group.
     */
    @PATCH("groups/{id}")
    Observable<GroupResponseDTO> updateGroup(@Path("id") String id, @Body UpdateGroupDTO updateGroupDTO);

    /**
     * Sends a request to delete a group.
     *
     * @param id (req) the ID of the group to be deleted.
     * @return a {@link Observable} object that yields an instance of {@link GroupResponseDTO} representing the deleted group.
     */
    @DELETE("groups/{id}")
    Observable<GroupResponseDTO> deleteGroup(@Path("id") String id);

    /**
     * Sends a request to remove the current user from a game
     *
     * @param id (req) the ID of the game the member is removed from.
     * @param memberId (req) the member ID of the current user.
     * @return a {@link Observable} object that yields an instance of {@link GroupResponseDTO} representing the group the member was part of.
     */
    @DELETE("groups/{id}/members/{memberId}")
    Observable<GroupResponseDTO> deleteMember(@Path("id") String id, @Path("memberId")  String memberId);
}
