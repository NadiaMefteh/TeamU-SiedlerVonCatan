package de.uniks.stp25.network.REST;

import de.uniks.stp25.model.dto.rx.MapTemplateResponseDTO;
import de.uniks.stp25.model.dto.tx.CreateMapTemplateDTO;
import de.uniks.stp25.model.dto.tx.UpdateMapTemplateDTO;
import io.reactivex.rxjava3.core.Observable;
import retrofit2.http.*;

import java.util.List;

public interface MapTemplatesApiService {

    /**
     * Creates a new map template.
     *
     * @param createMapTemplateDTO (req) the data for the map template to be created.
     * @return an {@link Observable} object that yields an instance of {@link MapTemplateResponseDTO} representing the created map template
     */
    @POST("maps")
    Observable<MapTemplateResponseDTO> createMapTemplate(@Body CreateMapTemplateDTO createMapTemplateDTO);

    /**
     * Retrieves all map templates, optionally filtered by creator.
     *
     * @param createdBy (opt) th ID of the user who created the map templates.
     * @return an {@link Observable} object that yields a list of {@link MapTemplateResponseDTO} instances representing the map templates.
     */
    @GET("maps")
    Observable<List<MapTemplateResponseDTO>> getMapTemplates(@Query("createdBy") String createdBy);

    /**
     * Retrieves a specific map template by its ID.
     *
     * @param id (req) the ID of the map template to retrieve.
     * @return an {@link Observable} object that yields an instance of {@link MapTemplateResponseDTO} representing the requested map template.
     */
    @GET("maps/{id}")
    Observable<MapTemplateResponseDTO> getMapTemplateById(@Path("id") String id);

    /**
     * Updates an existing map templpate by its ID.
     *
     * @param id (req) the ID of the map template to update.
     * @param updateMapTemplateDTO (req) the updated data for the map template.
     * @return an {@link Observable} object that yields an instance of {@link MapTemplateResponseDTO} representing the updated map template.
     */
    @PATCH("maps/{id}")
    Observable<MapTemplateResponseDTO> updateMapTemplate(@Path("id") String id, @Body UpdateMapTemplateDTO updateMapTemplateDTO);

    /**
     * Deletes a specific map template by its ID.
     *
     * @param id (req) the ID of the map template to delete.
     * @return an {@link Observable} object that yields an instance of {@link MapTemplateResponseDTO} representing the deleted map template.
     */
    @DELETE("maps/{id}")
    Observable<MapTemplateResponseDTO> deleteMapTemplateById(@Path("id") String id);
}
