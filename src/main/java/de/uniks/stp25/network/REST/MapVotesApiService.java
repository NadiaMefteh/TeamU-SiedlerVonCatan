package de.uniks.stp25.network.REST;

import de.uniks.stp25.model.dto.rx.VoteResponseDTO;
import de.uniks.stp25.model.dto.tx.CreateVoteDTO;
import io.reactivex.rxjava3.core.Observable;
import retrofit2.http.*;

import java.util.List;

public interface MapVotesApiService {

    /**
     * Retrieves all votes cast by a specific user.
     *
     * @param userId (req) the ID of the user whose votes are retrieved.
     * @return an {@link Observable} object that yields a list of {@link VoteResponseDTO} representing the user's votes.
     */
    @GET("users/{userId}/votes")
    Observable<List<VoteResponseDTO>> getVotesByUserId(@Path("userId") String userId);

    /**
     * Casts a vote for a specific map.
     *
     * @param mapId (req) the ID of the map to vote for.
     * @param createVoteDTO (req) the vote score to submit.
     * @return an {@link Observable} object that yields an instance of {@link VoteResponseDTO} representing the created vote.
     */
    @POST("maps/{mapId}/votes")
    Observable<VoteResponseDTO> castVote(@Path("mapId") String mapId, @Body CreateVoteDTO createVoteDTO);

    /**
     * Retrieves all votes for a specific map.
     *
     * @param mapId (req) the ID of the map whose votes are retrieved.
     * @return an {@link Observable} object that yields a list of {@link VoteResponseDTO} representing the votes for the specific map.
     */
    @GET("maps/{mapId}/votes")
    Observable<List<VoteResponseDTO>> getVotesByMapId(@Path("mapId") String mapId);

    /**
     * Retrieves the vote of a specific user for a specific map.
     *
     * @param mapId (req) the ID of the map.
     * @param userId (req) the ID of the user.
     * @return an {@link Observable} object that yields an instance of {@link VoteResponseDTO} representing the user's vote for the map.
     */
    @GET("maps/{mapId}/votes/{userId}")
    Observable<VoteResponseDTO> getVoteForMapByUser(@Path("mapId") String mapId, @Path("userId") String userId);

    /**
     * Updates the vote of a specific user for a specific map.
     *
     * @param mapId (req) the ID of the map.
     * @param userId (req) the ID of the user.
     * @param createVoteDTO (req) the updates vote score.
     * @return an {@link Observable} object that yields an instance of {@link VoteResponseDTO} representing the updated vote.
     */
    @PATCH("maps/{mapId}/votes/{userId}")
    Observable<VoteResponseDTO> updateVote(@Path("mapId") String mapId, @Path("userId") String userId, @Body CreateVoteDTO createVoteDTO);

    /**
     * Deletes the vote of a specific user for a specific map.
     *
     * @param mapId (req) the ID of the map.
     * @param userId (req) the ID of the user.
     * @return an {@link Observable} object that yields an instance of {@link VoteResponseDTO} representing the deleted vote.
     */
    @DELETE("maps/{mapId}/votes/{userId}")
    Observable<VoteResponseDTO> deleteVote(@Path("mapId") String mapId, @Path("userId") String userId);
}
