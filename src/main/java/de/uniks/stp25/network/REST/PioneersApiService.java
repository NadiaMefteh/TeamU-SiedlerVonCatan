package de.uniks.stp25.network.REST;

import de.uniks.stp25.model.dto.rx.*;
import de.uniks.stp25.model.dto.tx.CreateMoveDTO;
import de.uniks.stp25.model.dto.tx.UpdatePlayerDTO;
import io.reactivex.rxjava3.core.Observable;
import retrofit2.http.*;

import java.util.List;

public interface PioneersApiService {

    /**
     * Retrieves the map of a game.
     *
     * @param gameId (req) the ID of the game the map is retrieved from.
     * @return a {@link Observable} object that yields an instance of {@link MapResponseDTO} representing the map.
     */
    @GET("games/{gameId}/map")
    Observable<MapResponseDTO> getMap(@Path("gameId") String gameId);

    /**
     * Retrieves the players of a game
     *
     * @param gameId (req) the ID of the game the players are retrieved from.
     * @return a {@link Observable} object that yields a list of instances of {@link PlayerResponseDTO} representing the players.
     */
    @GET("games/{gameId}/players")
    Observable<List<PlayerResponseDTO>> getPlayers(@Path("gameId") String gameId);

    /**
     * Retrieves a specific player based on the provided ID.
     *
     * @param gameId (req) the ID of the game the player is retrieved from.
     * @param userId (req) the ID of the player to be retrieved.
     * @return a {@link Observable} object that yields an instance of {@link PlayerResponseDTO} representing the player.
     */
    @GET("games/{gameId}/players/{userId}")
    Observable<PlayerResponseDTO> getPlayerById(@Path("gameId") String gameId, @Path("userId") String userId);

    @PATCH("games/{gameId}/players/{userId}")
    Observable<PlayerResponseDTO> updatePlayer(@Path("gameId") String gameId, @Path("userId") String userId, @Body UpdatePlayerDTO updatePlayerDTO);
    /**
     * Retrieves the state of a game
     *
     * @param gameId (req) the ID of the game the state is retrieved from.
     * @return a {@link Observable} object that yields an instance of {@link StateResponseDTO} representing the state.
     */
    @GET("games/{gameId}/state")
    Observable<StateResponseDTO> getState(@Path("gameId") String gameId);

    /**
     * Retrieves the buildings of a game.
     *
     * @param gameId (req) the ID of the game the buildings are retrieved from.
     * @return a {@link Observable} object that yields a list of instances of {@link BuildingResponseDTO} representing the buildings.
     */
    @GET("games/{gameId}/buildings")
    Observable<List<BuildingResponseDTO>> getBuildings(@Path("gameId") String gameId);

    /**
     * Retrieves a specific building based on the provided ID.
     *
     * @param gameId     (req) the ID of the game the building is retrieved from.
     * @param buildingId (req) the ID of the building to be retrieved.
     * @return a {@link Observable} object that yields an instance of {@link BuildingResponseDTO} representing the building.
     */
    @GET("games/{gameId}/buildings/{buildingId}")
    Observable<BuildingResponseDTO> getBuildingById(@Path("gameId") String gameId, @Path("buildingId") String buildingId);

    /**
     * Sends a request to create a move.
     *
     * @param gameId        (req) the ID of the game.
     * @param createMoveDTO (req) an instance of {@link CreateMoveDTO} containing the information of the move.
     * @return a {@link Observable} object that yields an instance of {@link MoveResponseDTO} representing the newly created move.
     */
    @POST("games/{gameId}/moves")
    Observable<MoveResponseDTO> createMove(@Path("gameId") String gameId, @Body CreateMoveDTO createMoveDTO);

    /**
     * Get a list of all performed moves in a game. Optionally filtered by userId.
     * @param gameId (req) the ID of the game to retrieve moves from.
     * @param userId (opt) the ID of the player to filter moves by. If not specified, all moves are returned.
     * @return a {@link Observable} object that yields a list of instances of {@link MoveResponseDTO} representing the moves.
     */
    @GET("games/{gameId}/moves")
    Observable<List<MoveResponseDTO>> getMoves(@Path("gameId") String gameId, @Query("userId") String userId);

    /**
     * Get a specific move for the provided gameId and moveId
     * @param gameId (req) the ID of the game to retrieve the move from.
     * @param moveId (req) the ID of the move to retrieve. If the move does not exist, an error is returned.
     * @return a {@link Observable} object that yields an instance of {@link MoveResponseDTO} representing the move.
     */
    @GET("games/{gameId}/moves/{moveId}")
    Observable<MoveResponseDTO> getMoveById(@Path("gameId") String gameId, @Path("moveId") String moveId);
}
