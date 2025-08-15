package de.uniks.stp25.service;

import de.uniks.stp25.model.dto.rx.GroupResponseDTO;
import de.uniks.stp25.model.dto.rx.MessageResponseDTO;
import de.uniks.stp25.model.dto.tx.CreateMessageDTO;
import de.uniks.stp25.network.REST.GroupApiService;
import de.uniks.stp25.network.REST.MessageApiService;
import de.uniks.stp25.util.NotificationHelper;
import de.uniks.stp25.utils.TestSubscriber;
import io.reactivex.rxjava3.core.Observable;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.junit.jupiter.MockitoExtension;
import retrofit2.HttpException;

import java.util.List;

import static de.uniks.stp25.util.Constants.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ChatServiceTest {

    private ChatService chatService;
    private MessageApiService messageApiService;
    private GroupApiService groupApiService;
    private NotificationHelper notificationHelper;

    @BeforeEach
    void setUp() {
        chatService = new ChatService();

        chatService.subscriber = new TestSubscriber();


        messageApiService = mock(MessageApiService.class);
        groupApiService = mock(GroupApiService.class);
        notificationHelper = mock(NotificationHelper.class);
        HttpExceptionService httpExceptionService = spy(HttpExceptionService.class);


        chatService.messageApiService = messageApiService;
        chatService.groupApiService = groupApiService;
        chatService.notificationHelper = notificationHelper;
        chatService.httpExceptionService = httpExceptionService;
    }

    @Test
    void sendMessageTest() {
        ArgumentCaptor<CreateMessageDTO> messageCaptor = ArgumentCaptor.forClass(CreateMessageDTO.class);

        when(messageApiService.createMessage(any(), any(), messageCaptor.capture()))
                .thenReturn(Observable.just(new MessageResponseDTO(null, null, "123", "TestSender", "Test Nachricht")));

        chatService.sendMessage("namespace", "parent", "Test Nachricht");

        verify(messageApiService, times(1)).createMessage(any(), any(), any());
        assertEquals("Test Nachricht", messageCaptor.getValue().body());
    }

    @Test
    void getMessageTest() {
        when(messageApiService.getMessages(any(), any(), any(), any(), anyInt()))
                .thenReturn(Observable.just(List.of(new MessageResponseDTO(null, null, "456", "TestSender", "Get Nachrichten"))));
        chatService.getMessages("namespace", "parent", null, null, 10)
                .test().assertValue(messages -> messages.size() == 1 && messages.getFirst().body().equals("Get Nachrichten"));

        verify(messageApiService, times(1)).getMessages("namespace", "parent", null, null, 10);
    }

    @Test
    void deleteMessageTest() {
        when(messageApiService.deleteMessage(any(), any(), any()))
                .thenReturn(Observable.just(new MessageResponseDTO(null, null, "789", "TestSender", "Deleted")));
        chatService.deleteMessage("namespace", "parent", "789")
                .test().assertValue(messages -> messages.body().equals("Deleted") );

        verify(messageApiService, times(1)).deleteMessage("namespace", "parent", "789");
    }

    @Test
    void createGroupTest() {
        when(groupApiService.createGroup(any()))
                .thenReturn(Observable.just(new GroupResponseDTO(null, null, "901", "newGroup", List.of("Member1", "Member2"))));

        chatService.createGroup("newGroup", List.of("Member1", "Member2"))
                .test()
                .assertValue(group -> group.name().equals("newGroup"));

        verify(groupApiService, times(1)).createGroup(any());
    }

    @Test
    void getGroupTest() {
        when(groupApiService.getGroups(anyString()))
                .thenReturn(Observable.just(List.of(new GroupResponseDTO(null, null, "234", "group1", List.of("Member1", "Member2")))));

        chatService.getGroup(List.of("234"))
                .test()
                .assertValue(groups -> groups.size() == 1 && groups.getFirst().name().equals("group1"));

        verify(groupApiService, times(1)).getGroups(any());
    }

    @Test
    void sendMessageShowsValidationFailedOn400() {
        HttpException httpException = mock(HttpException.class);
        when(httpException.code()).thenReturn(400);
        when(messageApiService.createMessage(any(), any(), any()))
                .thenReturn(Observable.error(httpException));
        chatService.sendMessage("namespace", "parent", "content");
        verify(notificationHelper).showError(ERROR_MESSAGE_VALIDATION_FAILED);
    }

    @Test
    void sendMessageShowsTokenFailureOn401() {
        HttpException httpException = mock(HttpException.class);
        when(httpException.code()).thenReturn(401);
        when(messageApiService.createMessage(any(), any(), any()))
                .thenReturn(Observable.error(httpException));
        chatService.sendMessage("namespace", "parent", "content");
        verify(notificationHelper).showError(ERROR_MESSAGE_TOKEN_FAILURE);
    }

    @Test
    void sendMessageShowsInaccessibleParentOn403() {
        HttpException httpException = mock(HttpException.class);
        when(httpException.code()).thenReturn(403);
        when(messageApiService.createMessage(any(), any(), any()))
                .thenReturn(Observable.error(httpException));

        chatService.sendMessage("groups", "group1", "test message");
        verify(notificationHelper).showError(ERROR_MESSAGE_INACCESSIBLE_PARENT);
    }

    @Test
    void sendMessageShowsNamespaceOrParentNotFoundOn404() {
        HttpException httpException = mock(HttpException.class);
        when(httpException.code()).thenReturn(404);
        when(messageApiService.createMessage(any(), any(), any()))
                .thenReturn(Observable.error(httpException));

        chatService.sendMessage("groups", "group1", "test message");
        verify(notificationHelper).showError(ERROR_MESSAGE_NAMESPACE_OR_PARENT_NOT_FOUND);
    }

    @Test
    void sendMessageShowsRateLimitReachedOn429() {
        HttpException httpException = mock(HttpException.class);
        when(httpException.code()).thenReturn(429);
        when(messageApiService.createMessage(any(), any(), any()))
                .thenReturn(Observable.error(httpException));

        chatService.sendMessage("groups", "group1", "test message");
        verify(notificationHelper).showError(ERROR_MESSAGE_RATE_LIMIT_REACHED);
    }

    @Test
    void sendMessageShowsUnknownErrorOnUnexpectedHttpCode() {
        HttpException httpException = mock(HttpException.class);
        when(httpException.code()).thenReturn(999);
        when(messageApiService.createMessage(any(), any(), any()))
                .thenReturn(Observable.error(httpException));

        chatService.sendMessage("groups", "group1", "test message");
        verify(notificationHelper).showError(ERROR_MESSAGE_UNKNOWN_ERROR_CODE);
    }

}