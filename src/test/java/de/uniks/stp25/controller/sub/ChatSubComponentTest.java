package de.uniks.stp25.controller.sub;

import de.uniks.stp25.ControllerTest;
import de.uniks.stp25.model.User;
import de.uniks.stp25.model.dto.rx.MessageResponseDTO;
import de.uniks.stp25.model.dto.rx.UserResponseDTO;
import de.uniks.stp25.network.ws.EventListener;
import de.uniks.stp25.service.ChatService;
import de.uniks.stp25.service.HttpExceptionService;
import de.uniks.stp25.util.NotificationHelper;
import de.uniks.stp25.utils.TestSubscriber;
import io.reactivex.rxjava3.core.Observable;
import javafx.application.Platform;
import javafx.stage.Stage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.testfx.util.WaitForAsyncUtils;

import javax.inject.Inject;
import javax.inject.Provider;
import java.util.List;
import java.util.Map;

import static de.uniks.stp25.util.Constants.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

public class ChatSubComponentTest extends ControllerTest {
    @Inject
    ChatSubComponent chatSubComponent;
    @Mock
    ChatService chatService;
    @Mock
    EventListener eventListener;
    @Mock
    HttpExceptionService httpExceptionService;
    @Mock
    NotificationHelper notificationHelper;
    @Mock
    Provider<MessageSubComponent> messageSubComponentProvider;
    private List<UserResponseDTO> partners;
    private List<MessageResponseDTO> testMessages;

    @Override
    public void start(Stage stage) throws Exception {
        super.start(stage);
        testComponent.inject(this);
        chatSubComponent.chatService = chatService;
        chatSubComponent.eventListener = eventListener;
        chatSubComponent.httpExceptionService = httpExceptionService;
        chatSubComponent.notificationHelper = notificationHelper;
        chatSubComponent.messageSubComponent = messageSubComponentProvider;
        chatSubComponent.subscriber = new TestSubscriber();
        app.start(stage);
        stage.requestFocus();
    }

    @BeforeEach
    void setUp() {
        UserResponseDTO partner = new UserResponseDTO("2023-01-01", "2023-01-01", "partner1", "TestPartner", "online", "avatar1");
        partners = List.of(partner);
        MessageResponseDTO message1 = new MessageResponseDTO("2023-01-01", "2023-01-01", "msg1", "sender1", "Hello");
        MessageResponseDTO message2 = new MessageResponseDTO("2023-01-02", "2023-01-02", "msg2", "sender2", "Hi there");
        testMessages = List.of(message1, message2);
    }

    private void showComponent(String namespace, String parentID, List<UserResponseDTO> partnersList) {
        Platform.runLater(() -> app.show(chatSubComponent, Map.of(
                "namespace", namespace,
                "partners", partnersList,
                "parentID", parentID
        )));
        WaitForAsyncUtils.waitForFxEvents();
    }

    @Test
    void testOnRenderSetsPartnerName() {
        // Testet, ob beim Rendern die Partnerdaten korrekt angezeigt und Nachrichten geladen werden.

        when(chatService.getMessages(anyString(), anyString(), any(), any(), anyInt())).thenReturn(Observable.empty());
        when(eventListener.listen(anyString(), eq(MessageResponseDTO.class))).thenReturn(Observable.empty());
        showComponent(GROUPS, "parent1", partners);
        assertEquals("MESSAGES", chatSubComponent.messagesText.getText());
        assertEquals(" TestPartner ", chatSubComponent.userLabel.getText());
        verify(chatService).getMessages(GROUPS, "parent1", null, null, 100);
    }

    @Test
    void testLoadMessagesSuccess() {
        // Prüft, ob empfangene Nachrichten korrekt geladen und angezeigt werden.

        when(chatService.getMessages(eq(GROUPS), eq("parent1"), isNull(), isNull(), eq(100)))
                .thenReturn(Observable.just(testMessages));
        when(eventListener.listen(anyString(), eq(MessageResponseDTO.class)))
                .thenReturn(Observable.never());
        MessageSubComponent dummyMessageComponent = new MessageSubComponent();
        dummyMessageComponent.subscriber = new TestSubscriber();
        dummyMessageComponent.user = new User();
        when(messageSubComponentProvider.get()).thenReturn(dummyMessageComponent);
        showComponent(GROUPS, "parent1", partners);
        verify(chatService).getMessages(GROUPS, "parent1", null, null, 100);
        assertEquals(2, chatSubComponent.messageBox.getItems().size());
        assertTrue(chatSubComponent.messageBox.getItems().containsAll(testMessages));
    }

    @Test
    public void testSendMessageSuccess() {
        // Überprüft, ob eine Nachricht erfolgreich gesendet und das Eingabefeld danach geleert wird.

        when(chatService.getMessages(anyString(), anyString(), any(), any(), anyInt())).thenReturn(Observable.empty());
        when(eventListener.listen(anyString(), eq(MessageResponseDTO.class))).thenReturn(Observable.empty());
        showComponent(GROUPS, "parent1", partners);
        clickOn(chatSubComponent.newMessageField).write("Test message");
        clickOn(chatSubComponent.sendButton);
        WaitForAsyncUtils.waitForFxEvents();
        verify(chatService).sendMessage(GROUPS, "parent1", "Test message");
        assertEquals("", chatSubComponent.newMessageField.getText());
    }

    @Test
    public void testAddMessagePreventsDuplicates() {
        // Stellt sicher, dass doppelte Nachrichten nicht mehrfach angezeigt werden.

        when(chatService.getMessages(anyString(), anyString(), any(), any(), anyInt())).thenReturn(Observable.empty());
        when(eventListener.listen(anyString(), eq(MessageResponseDTO.class))).thenReturn(Observable.empty());
        MessageSubComponent dummyMessageComponent = new MessageSubComponent();
        dummyMessageComponent.subscriber = new TestSubscriber();
        dummyMessageComponent.user = new User();
        when(messageSubComponentProvider.get()).thenReturn(dummyMessageComponent);
        showComponent(GROUPS, "parent1", partners);
        MessageResponseDTO message = new MessageResponseDTO("2023-01-01", "2023-01-01", "msg1", "sender1", "Hello");
        Platform.runLater(() -> chatSubComponent.addMessage(message));
        WaitForAsyncUtils.waitForFxEvents();
        assertEquals(1, chatSubComponent.messageBox.getItems().size(), "Message should be added the first time.");
        Platform.runLater(() -> chatSubComponent.addMessage(message));
        WaitForAsyncUtils.waitForFxEvents();
        assertEquals(1, chatSubComponent.messageBox.getItems().size(), "Duplicate message should not be added.");
    }

    @Test
    void testOnRenderForGamesNamespace() {
        // Validiert die Anzeige von UI-Elementen im Kontext des Spiel-Chats (anstelle eines Gruppen-Chats).

        when(chatService.getMessages(anyString(), anyString(), any(), any(), anyInt())).thenReturn(Observable.empty());
        when(eventListener.listen(anyString(), eq(MessageResponseDTO.class))).thenReturn(Observable.empty());
        showComponent(GAMES, "game1", partners);
        assertEquals("Chat", chatSubComponent.messagesText.getText(), "Title should be 'Chat' for games namespace.");
        assertFalse(chatSubComponent.chatVBox.getChildren().contains(chatSubComponent.userLabel), "User label should be removed for games namespace.");
    }
}