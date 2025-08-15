package de.uniks.stp25.controller.sub;

import de.uniks.stp25.model.User;
import de.uniks.stp25.model.dto.rx.MessageResponseDTO;
import de.uniks.stp25.model.dto.rx.UserResponseDTO;
import de.uniks.stp25.service.ChatService;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.text.Text;
import org.fulib.fx.annotation.controller.Component;
import org.fulib.fx.annotation.event.OnDestroy;
import org.fulib.fx.annotation.param.Param;
import org.fulib.fx.constructs.ReusableItemComponent;
import org.fulib.fx.controller.Subscriber;
import org.jetbrains.annotations.NotNull;

import javax.inject.Inject;
import java.util.List;

@Component(view = "Message.fxml")
public class MessageSubComponent extends HBox implements ReusableItemComponent<MessageResponseDTO> {

    private MessageResponseDTO message;

    @Inject
    public MessageSubComponent() {
    }

    @FXML
    HBox messageHBox;
    @FXML
    HBox contentHBox;
    @FXML
    Label nameField;
    @FXML
    Text messageText;
    @FXML
    ImageView deleteImg;

    @Inject
    ChatService chatService;
    @Inject
    Subscriber subscriber;
    @Inject
    User user;

    @Param("namespace")
    String namespace;
    @Param("parentID")
    String parentID;
    @Param("partners")
    List<UserResponseDTO> partners;

    @FXML
    private void deleteClick() {
        subscriber.subscribe(chatService.deleteMessage(namespace, parentID, message._id()),
                messageResponseDTO -> {
                },
                throwable -> {
                    System.err.println("Failed to delete message: " + throwable.getMessage());
                    chatService.handleError(throwable);
                }
        );
    }

    @Override
    public void setItem(@NotNull MessageResponseDTO item) {
        this.message = item;
        if (message.sender().equals(user.getUserID())) {
            nameField.setText(user.getName());
            deleteImg.setVisible(true);
            messageHBox.setStyle("-fx-background-color: #deb887; -fx-background-radius: 10; -fx-border-color: black; -fx-border-radius: 10;");
            contentHBox.setAlignment(Pos.CENTER_RIGHT);
        } else {
            for (UserResponseDTO partner : partners) {
                if (partner._id().equals(message.sender())) {
                    nameField.setText(partner.name());
                    break;
                }
            }
            deleteImg.setVisible(false);
            messageHBox.setStyle("-fx-background-color: #dcdcdc; -fx-background-radius: 10; -fx-border-color: black; -fx-border-radius: 10;");
            contentHBox.setAlignment(Pos.CENTER_LEFT);
        }
        messageText.setText(message.body());
    }

    @OnDestroy
    public void onDestroy() {
        subscriber.dispose();
    }

}
