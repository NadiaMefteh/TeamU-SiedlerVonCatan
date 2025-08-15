package de.uniks.stp25.controller.sub;

import de.uniks.stp25.App;
import de.uniks.stp25.model.dto.rx.MessageResponseDTO;
import de.uniks.stp25.model.dto.rx.UserResponseDTO;
import de.uniks.stp25.network.ws.EventListener;
import de.uniks.stp25.service.ChatService;
import de.uniks.stp25.service.HttpExceptionService;
import de.uniks.stp25.util.NotificationHelper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;
import org.fulib.fx.annotation.controller.Component;
import org.fulib.fx.annotation.event.OnDestroy;
import org.fulib.fx.annotation.event.OnKey;
import org.fulib.fx.annotation.event.OnRender;
import org.fulib.fx.annotation.param.Param;
import org.fulib.fx.constructs.listview.ComponentListCell;
import org.fulib.fx.controller.Subscriber;
import retrofit2.HttpException;

import javax.inject.Inject;
import javax.inject.Provider;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static de.uniks.stp25.util.Constants.*;

@Component(view = "Chat.fxml")
public class ChatSubComponent extends VBox {

    @Inject
    App app;

    @Inject
    public ChatSubComponent() {
    }

    @Inject
    NotificationHelper notificationHelper;
    @Inject
    Provider<MessageSubComponent> messageSubComponent;
    @Inject
    HttpExceptionService httpExceptionService;

    @FXML
    VBox chatVBox;
    @FXML
    Text messagesText;
    @FXML
    Label userLabel;
    @FXML
    TextField newMessageField;
    @FXML
    Button sendButton;
    @FXML
    public ListView<MessageResponseDTO> messageBox;

    @Inject
    ChatService chatService;
    @Inject
    public Subscriber subscriber;
    @Inject
    EventListener eventListener;

    @Param("namespace")
    String namespace;
    @Param("partners")
    List<UserResponseDTO> partners;
    @Param("parentID")
    String parentID;

    public final ObservableList<MessageResponseDTO> messages = FXCollections.observableList(new ArrayList<>());

    @OnRender
    public void onRender() {
        messages.clear();
        if (namespace != null) {
            if (namespace.equals(GROUPS)) {
                messagesText.setText("MESSAGES");
                userLabel.setText(" " + partners.getFirst().name() + " ");
                loadMessages();
            } else {
                messagesText.setText("Chat");
                chatVBox.getChildren().remove(userLabel);
                loadMessages();
            }
        } else {
            newMessageField.setDisable(true);
            sendButton.setDisable(true);
        }
        messageBox.setItems(messages);
        messageBox.setCellFactory(param -> new ComponentListCell<>(app, messageSubComponent, Map.of("namespace", namespace, "parentID", parentID, "partners", partners)));
    }

    public void loadMessages() {
        subscriber.subscribe(
                chatService.getMessages(namespace, parentID, null, null, 100),
                messageResponseDTOS -> {
                    messages.addAll(messageResponseDTOS);
                    messageBox.scrollTo(messages.size());
                },
                throwable -> {
                    System.err.println("Failed to fetch messages: " + throwable.getMessage());
                    if (throwable instanceof HttpException httpException) {
                        httpExceptionService.handleMessageHttpException(httpException.code(), notificationHelper);
                    }
                }
        );
        if (namespace.equals(GAMES)) {
            subscriber.subscribe(eventListener.listen(namespace + "." + parentID + "." + MESSAGES + ".*." + CREATED, MessageResponseDTO.class),
                    event -> addMessage(event.data())
            );
        }
        subscriber.subscribe(eventListener.listen(namespace + "." + parentID + "." + MESSAGES + ".*." + DELETED, MessageResponseDTO.class),
                event -> this.messages.remove(event.data())
        );
    }

    @OnDestroy
    public void onDestroy() {
        messageBox.getItems().clear();
        subscriber.dispose();
    }

    @OnKey(code = KeyCode.ENTER)
    @FXML
    public void sendClick() {
        if (namespace != null) {
            String content = newMessageField.getText().trim();
            if (!content.isEmpty()) {
                chatService.sendMessage(namespace, parentID, content);
                newMessageField.clear();
            }
        }
    }

    public String getChatID() {
        return parentID;
    }

    public void addMessage(MessageResponseDTO message) {
        if (!messages.contains(message)) {
            this.messages.add(message);
            messageBox.scrollTo(message);
        }
    }

}
