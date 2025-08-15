package de.uniks.stp25.network.REST;

import de.uniks.stp25.model.dto.AchievementDTO;
import de.uniks.stp25.model.dto.AchievementSummaryDTO;
import de.uniks.stp25.model.dto.tx.AchievementSendDTO;
import io.reactivex.rxjava3.core.Observable;
import retrofit2.http.*;

import java.util.List;

public interface AchievementsApiService {
    /**
     * Get all currently available achievements.
     * @return A list of {@link AchievementSummaryDTO} representing the available achievements.
     */
    @GET("achievements")
    Observable<List<AchievementSummaryDTO>> getAllAvailableAchievements();

    /**
     * Get an achievement based on the given achievement id.
     * @param id The id of the achievement to retrieve. Must be a valid achievement id.
     * @return An {@link AchievementSummaryDTO} representing the requested achievement.
     */
    @GET("achievements/{id}")
    Observable<AchievementSummaryDTO> getAchievementById(@Path("id") String id);

    /**
     * Get all achievements for the specified user.
     * @param userId The id of the user to retrieve achievements for. Must be a valid user id.
     * @return A list of {@link AchievementDTO} representing the achievements for the specified user.
     */
    @GET("users/{userId}/achievements")
    Observable<List<AchievementDTO>> getAchievementsForUser(@Path("userId") String userId);

    /**
     * Get a specific achievement of the user by its ID.
     * @param userId The id of the user to retrieve the achievement for. Must be a valid user id.
     * @param id The id of the achievement to retrieve. Must be a valid achievement id. Must be a valid achievement for the specified user.
     * @return An {@link AchievementDTO} representing the requested achievement.
     */
    @GET("users/{userId}/achievements/{id}")
    Observable<AchievementDTO> getSpecificAchievementForUser(@Path("userId") String userId, @Path("id") String id);

    /**
     * Create or overwrite an achievement for the user. Only the user them-self may perform this.
     * @param userId The id of the user to create the achievement for. Must be a valid user id.
     * @param id The id of the achievement to create or overwrite. Must be a valid achievement id.
     * @param achievementSendDTO The {@link AchievementSendDTO} containing the information of the achievement to create or overwrite.
     * @return An {@link AchievementDTO} representing the created or overwritten achievement.
     */
    @PUT("users/{userId}/achievements/{id}")
    Observable<AchievementDTO> createOrOverwriteAchievementForUser(@Path("userId") String userId, @Path("id") String id, @Body AchievementSendDTO achievementSendDTO);

    /**
     * Update fields of an existing achievement. Only the user them-self may perform this.
     * @param userId The id of the user to update the achievement for. Must be a valid user id.
     * @param id The id of the achievement to update. Must be a valid achievement id. Must be a valid achievement for the specified user.
     * @param achievementSendDTO The {@link AchievementSendDTO} containing the information of the achievement to update.
     * @return An {@link AchievementDTO} representing the updated achievement.
     */
    @PATCH("users/{userId}/achievements/{id}")
    Observable<AchievementDTO> updateAchievementForUser(@Path("userId") String userId, @Path("id") String id, @Body AchievementSendDTO achievementSendDTO);

    /**
     * Delete an existing achievement. Only the user them-self may perform this.
     * @param userId The id of the user to delete the achievement for. Must be a valid user id.
     * @param id The id of the achievement to delete. Must be a valid achievement id. Must be a valid achievement for the specified user.
     * @return An {@link AchievementDTO} representing the deleted achievement.
     */
    @DELETE("users/{userId}/achievements/{id}")
    Observable<AchievementDTO> deleteAchievementForUser(@Path("userId") String userId, @Path("id") String id);
}
