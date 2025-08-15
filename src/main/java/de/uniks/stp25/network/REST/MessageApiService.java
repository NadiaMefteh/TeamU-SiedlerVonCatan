package de.uniks.stp25.network.REST;

import de.uniks.stp25.model.dto.rx.MessageResponseDTO;
import de.uniks.stp25.model.dto.tx.CreateMessageDTO;
import de.uniks.stp25.model.dto.tx.UpdateMessageDTO;
import io.reactivex.rxjava3.core.Observable;
import retrofit2.http.*;

import java.util.List;

public interface MessageApiService {

    /**
     * Retrieves messages based on the provided filters.
     *
     * @param namespace     (req) the type of chat the messages are retrieved from. (available: 'groups', 'games', 'global')
     * @param parent        (req) the ID of the group, game, or user to retrieve messages from.
     * @param createdAfter  (opt) the inclusive lower bound for messages to be retrieved. (format: {@code 2025-05-17T17:34:53.513Z})
     * @param createdBefore (opt) the exclusive upper bound for messages to be retrieved. (format: {@code 2025-05-17T17:34:53.513Z})
     * @param limit         (opt) the limit of messages to be retrieved. (default: 100)
     * @return a {@link Observable} object that yields a list of instances of {@link MessageResponseDTO} representing the messages.
     */
    @GET("{namespace}/{parent}/messages")
    Observable<List<MessageResponseDTO>> getMessages(@Path("namespace") String namespace, @Path("parent") String parent, @Query("createdAfter") String createdAfter, @Query("createdBefore") String createdBefore, @Query("limit") int limit);

    /**
     * Sends a request to create a new message.
     *
     * @param namespace        (req) the type of chat the message is sent to. (available: 'groups', 'games', 'global')
     * @param parent           (req) the ID of the group, game, or user to send the message to.
     * @param createMessageDTO (req) an instance of {@link CreateMessageDTO} containing the content of the message.
     * @return a {@link Observable} object that yields an instance of {@link MessageResponseDTO} representing the newly created message.
     */
    @POST("{namespace}/{parent}/messages")
    Observable<MessageResponseDTO> createMessage(@Path("namespace") String namespace, @Path("parent") String parent, @Body CreateMessageDTO createMessageDTO);

    /**
     * Retrieves a specific message based on the provided ID.
     *
     * @param namespace (req) the type of chat the messages are retrieved from. (available: 'groups', 'games', 'global')
     * @param parent    (req) the ID of the group, game, or user to retrieve messages from.
     * @param id        (req) the ID of the message to be retrieved.
     * @return a {@link Observable} object that yields an instance of {@link MessageResponseDTO} representing the message.
     */
    @GET("{namespace}/{parent}/messages/{id}")
    Observable<MessageResponseDTO> getMessageByID(@Path("namespace") String namespace, @Path("parent") String parent, @Path("id") String id);

    /**
     * Sends a request to update a message.
     *
     * @param namespace        (req) the type of chat the message is sent to. (available: 'groups', 'games', 'global')
     * @param parent           (req) the ID of the group, game, or user.
     * @param id               (req) the ID of the message to be updated.
     * @param updateMessageDTO (req) an instance of {@link UpdateMessageDTO} containing the content of the message.
     * @return a {@link Observable} object that yields an instance of {@link MessageResponseDTO} representing the updated message.
     */
    @PATCH("{namespace}/{parent}/messages/{id}")
    Observable<MessageResponseDTO> updateMessage(@Path("namespace") String namespace, @Path("parent") String parent, @Path("id") String id, @Body UpdateMessageDTO updateMessageDTO);

    /**
     * Sends a request to delete a message.
     *
     * @param namespace (req) the type of chat the message is sent tp. (available: 'groups', 'games', 'global')
     * @param parent    (req) the ID of the group, game, or user.
     * @param id        (req) the ID of the message to be deleted.
     * @return a {@link Observable} object that yields an instance of {@link MessageResponseDTO} representing the deleted message.
     */
    @DELETE("{namespace}/{parent}/messages/{id}")
    Observable<MessageResponseDTO> deleteMessage(@Path("namespace") String namespace, @Path("parent") String parent, @Path("id") String id);

}
