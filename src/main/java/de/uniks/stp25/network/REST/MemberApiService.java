package de.uniks.stp25.network.REST;

import de.uniks.stp25.model.dto.rx.MemberResponseDTO;
import de.uniks.stp25.model.dto.tx.CreateMemberDTO;
import de.uniks.stp25.model.dto.tx.UpdateMemberDTO;
import io.reactivex.rxjava3.core.Observable;
import retrofit2.http.*;

import java.util.List;

public interface MemberApiService {

    /**
     * Retrieves the members of a game based on the provided gameID.
     *
     * @param gameId (req) the ID of the game to retrieve members from.
     * @return a {@link Observable} object that yields a list of instances of {@link MemberResponseDTO} representing the members of the game.
     */
    @GET("games/{gameId}/members")
    Observable<List<MemberResponseDTO>> getMembers(@Path("gameId") String gameId);

    /**
     * Sends a request to join a game and create a member.
     *
     * @param gameId          (req) the ID of the game to join.
     * @param createMemberDTO (req) an instance of {@link CreateMemberDTO} containing the information of the member to be created.
     * @return a {@link Observable} object that yields an instance of {@link MemberResponseDTO} representing the newly created member.
     */
    @POST("games/{gameId}/members")
    Observable<MemberResponseDTO> createMember(@Path("gameId") String gameId, @Body CreateMemberDTO createMemberDTO);

    /**
     * Retrieves a specific member of a game based on the provided IDs.
     *
     * @param gameId (req) the ID of the game to retrieve the member.
     * @param userId (req) the ID of the member to retrieve.
     * @return a {@link Observable} object that yields an instance of {@link MemberResponseDTO} representing the member.
     */
    @GET("games/{gameId}/members/{userId}")
    Observable<MemberResponseDTO> getMemberByID(@Path("gameId") String gameId, @Path("userId") String userId);

    /**
     * Sends a request to update the ready status of a member.
     *
     * @param gameId          (req) the ID of the game the member is part of.
     * @param userId          (req) the ID of the member to be updated.
     * @param updateMemberDTO (req) an instance of {@link UpdateMemberDTO} containing the updated ready status.
     * @return a {@link Observable} object that yields an instance of {@link MemberResponseDTO} representing the updated member.
     */
    @PATCH("games/{gameId}/members/{userId}")
    Observable<MemberResponseDTO> updateMember(@Path("gameId") String gameId, @Path("userId") String userId, @Body UpdateMemberDTO updateMemberDTO);

    /**
     * Sends a request to leave a game and delete a member.
     *
     * @param gameId (req) the ID of the game the member is part of.
     * @param userId (req) the ID of the member to be deleted.
     * @return a {@link Observable} object that yields an instance of {@link MemberResponseDTO} representing the deleted member.
     */
    @DELETE("games/{gameId}/members/{userId}")
    Observable<MemberResponseDTO> deleteMember(@Path("gameId") String gameId, @Path("userId") String userId);

}
