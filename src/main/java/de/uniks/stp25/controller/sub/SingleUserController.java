package de.uniks.stp25.controller.sub;

import de.uniks.stp25.Main;
import de.uniks.stp25.controller.LobbyController;
import de.uniks.stp25.model.dto.rx.GroupResponseDTO;
import de.uniks.stp25.model.dto.rx.UserResponseDTO;
import de.uniks.stp25.network.ws.EventListener;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import org.fulib.fx.annotation.controller.Component;
import org.fulib.fx.annotation.event.OnDestroy;
import org.fulib.fx.annotation.param.Param;
import org.fulib.fx.constructs.ReusableItemComponent;
import org.fulib.fx.controller.Subscriber;
import org.jetbrains.annotations.NotNull;

import javax.inject.Inject;
import java.util.HashMap;
import java.util.Objects;

@Component(view = "SingleUser.fxml")
public class SingleUserController extends HBox implements ReusableItemComponent<UserResponseDTO> {

    @FXML
    public ImageView notificationView;
    @FXML
    public Label usernameLabel;

    @Inject
    Subscriber subscriber;
    @Inject
    EventListener eventListener;

    @Param("lobby")
    LobbyController lobbyController;
    @Param("groupMap")
    HashMap<String, GroupResponseDTO> groupMap;
    @Param("notificationMap")
    HashMap<String, Boolean> notificationMap;

    private UserResponseDTO user;

    @Inject
    public SingleUserController() {
    }

    @Override
    public void setItem(@NotNull UserResponseDTO user) {
        this.user = user;
        usernameLabel.setText(user.name());

        notificationView.setImage(new Image(Objects.requireNonNull(Main.class.getResource("images/notification.png")).toString()));
        updateNotification();
    }

    public void updateNotification() {
        notificationView.setVisible(notificationMap.get(user._id()));
    }

    @OnDestroy
    public void onDestroy() {
        subscriber.dispose();
    }

    @FXML
    public void openChat() {
        notificationView.setVisible(false);
        notificationMap.put(user._id(), false);
        lobbyController.openChatWith(user, groupMap.get(user._id()));
    }

}
