package de.uniks.stp25.service;

import de.uniks.stp25.model.dto.rx.GroupResponseDTO;
import de.uniks.stp25.model.dto.rx.MessageResponseDTO;
import de.uniks.stp25.model.dto.tx.CreateGroupDTO;
import de.uniks.stp25.model.dto.tx.CreateMessageDTO;
import de.uniks.stp25.network.REST.GroupApiService;
import de.uniks.stp25.network.REST.MessageApiService;
import de.uniks.stp25.util.NotificationHelper;
import io.reactivex.rxjava3.core.Observable;
import org.fulib.fx.controller.Subscriber;
import retrofit2.HttpException;

import javax.inject.Inject;
import javax.inject.Singleton;
import java.util.List;

@Singleton
public class ChatService {

    @Inject
    public ChatService() {
    }

    @Inject
    MessageApiService messageApiService;
    @Inject
    Subscriber subscriber;
    @Inject
    NotificationHelper notificationHelper;
    @Inject
    GroupApiService groupApiService;
    @Inject
    HttpExceptionService httpExceptionService;

    public Observable<List<GroupResponseDTO>> getGroup(List<String> ids) {
        return groupApiService.getGroups(listToString(ids));
    }

    private String listToString(List<String> list) {
        StringBuilder builder = new StringBuilder();
        for (String string : list) {
            builder.append(string).append(",");
        }
        builder.deleteCharAt(builder.length() - 1);
        return builder.toString();
    }

    public Observable<GroupResponseDTO> createGroup(String name, List<String> members) {
        return groupApiService.createGroup(new CreateGroupDTO(name, members));
    }

    public void sendMessage(String namespace, String parent, String content) {
        subscriber.subscribe(
                messageApiService.createMessage(namespace, parent, new CreateMessageDTO(content)),
                messageResponseDTO -> {
                },
                throwable -> {
                    System.err.println("Failed to send message: " + throwable.getMessage());
                    handleError(throwable);
                }
        );
    }

    public void handleError(Throwable throwable) {
        if (throwable instanceof HttpException httpException) {
            httpExceptionService.handleMessageHttpException(httpException.code(), notificationHelper);
        }
    }

    public Observable<List<MessageResponseDTO>> getMessages(String namespace, String parent, String createdAfter, String createdBefore, int limit) {
        return messageApiService.getMessages(namespace, parent, createdAfter, createdBefore, limit);
    }

    public Observable<MessageResponseDTO> deleteMessage(String namespace, String parent, String id) {
        return messageApiService.deleteMessage(namespace, parent, id);
    }

}
