package de.uniks.stp25.network.REST;

import de.uniks.stp25.model.dto.rx.GameResponseDTO;
import de.uniks.stp25.model.dto.tx.CreateGameDTO;
import de.uniks.stp25.model.dto.tx.UpdateGameDTO;
import io.reactivex.rxjava3.core.Observable;
import retrofit2.http.*;

import java.util.List;

public interface GameApiService {

    /**
     * Retrieves a list of games.
     *
     * @return a {@link Observable} object that yields a list of instances of {@link GameResponseDTO} representing the games.
     */
    @GET("games")
    Observable<List<GameResponseDTO>> getGames();

    /**
     * Sends a request to create a new game. The current user becomes the owner and is automatically added as a member.
     *
     * @param createGameDTO (req) an instance of {@link CreateGameDTO} containing the information of the game to be created.
     * @return a {@link Observable} object that yields an instance of {@link GameResponseDTO} representing the newly created game.
     */
    @POST("games")
    Observable<GameResponseDTO> createGame(@Body CreateGameDTO createGameDTO);

    /**
     * Retrieves a specific game based on the provided ID.
     *
     * @param id (req) the ID of the game to retrieve.
     * @return a {@link Observable} object that yields an instance of {@link GameResponseDTO} representing the game.
     */
    @GET("games/{id}")
    Observable<GameResponseDTO> getGameByID(@Path("id") String id);

    /**
     * Sends a request to update a game.
     *
     * @param id            (req) the ID of the game to be updated.
     * @param updateGameDTO (req) an instance of {@link UpdateGameDTO} containing the updated information of the game.
     * @return a {@link Observable} object that yields an instance of {@link GameResponseDTO} representing the updated game.
     */
    @PATCH("games/{id}")
    Observable<GameResponseDTO> updateGame(@Path("id") String id, @Body UpdateGameDTO updateGameDTO);

    /**
     * Sends a request to delete a game.
     *
     * @param id (req) the ID of the game to be deleted.
     * @return a {@link Observable} object that yields an instance of {@link GameResponseDTO} representing the deleted game.
     */
    @DELETE("games/{id}")
    Observable<GameResponseDTO> deleteGame(@Path("id") String id);


}
