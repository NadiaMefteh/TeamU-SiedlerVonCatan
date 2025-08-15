package de.uniks.stp25.controller.sub;

import de.uniks.stp25.App;
import de.uniks.stp25.model.GameMemberVM;
import de.uniks.stp25.model.Sprite;
import de.uniks.stp25.model.dto.rx.GameResponseDTO;
import de.uniks.stp25.service.HostGameLobbyService;
import de.uniks.stp25.util.ImageCache;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.paint.Color;
import org.fulib.fx.annotation.controller.Component;
import org.fulib.fx.annotation.event.OnInit;
import org.fulib.fx.annotation.param.Param;
import org.fulib.fx.constructs.ReusableItemComponent;
import org.fulib.fx.controller.Subscriber;
import org.jetbrains.annotations.NotNull;

import javax.inject.Inject;

import static de.uniks.stp25.util.ImageCreation.paintImageInColor;

@Component(view = "SingleUserKickable.fxml")
public class SingleUserKickableController extends HBox implements ReusableItemComponent<GameMemberVM> {
    @FXML
    public Label usernameLabel;
    @FXML
    public ImageView readyStatusImage;
    @FXML
    public ImageView colorStatusImage;
    @FXML
    public ImageView kickImageView;
    @FXML
    public Button kickPlayerButton;

    @Inject
    App app;
    @Inject
    Subscriber subscriber;
    @Inject
    HostGameLobbyService hostGameLobbyService;

    @Param("gameResponseDTO")
    GameResponseDTO gameResponseDTO;

    private String userID;
    private final Image kickIcon = ImageCache.get(Sprite.kick_player);
    private final Image spectatorIcon = ImageCache.get(Sprite.spectator);
    private GameMemberVM member;

    @Inject
    public SingleUserKickableController(App app, Subscriber subscriber, HostGameLobbyService hostGameLobbyService) {
        this.app = app;
        this.subscriber = subscriber;
        this.hostGameLobbyService = hostGameLobbyService;
    }

    @OnInit
    public void init() {
        hostGameLobbyService.setGameResponseDTO(gameResponseDTO);
    }

    @FXML
    public void initialize() {
        kickImageView.setImage(kickIcon);
    }

    /// Updates the subcomponent. Also called when the item has changed.
    @Override
    public void setItem(@NotNull GameMemberVM member) {
        this.member = member;
        usernameLabel.setText(member.getUsername());
        this.userID = member.getUserId();
        if (member.isReady()) {
            readyStatusImage.setImage(ImageCache.get(Sprite.ready));
        } else {
            readyStatusImage.setImage(ImageCache.get(Sprite.not_ready));
        }

        if (member.getColor() != null) {
            updateImage(member.getColor());
        }

        if (member.isSpectator()) {
            updateImage(null);
        }
    }

    public void updateImage(String color) {
        if (member == null) {
            colorStatusImage.setImage(null);
            return;
        }

        if (isSpectator(member)) {
            colorStatusImage.setImage(spectatorIcon);
            return;
        }
        if (color == null || color.isEmpty()) {
            colorStatusImage.setImage(null);
            return;
        }
        try {
            colorStatusImage.setImage(paintImageInColor(ImageCache.get(Sprite.gran), Color.web(color)));
        } catch (IllegalArgumentException e) {
            colorStatusImage.setImage(null);
            System.err.println("Invalid color: " + color);
        }
    }

    private boolean isSpectator(GameMemberVM member) {
        return member.isSpectator();
    }

    //----------- handler-Methods -------------------------------------------------------------------------------------
    public void handleKickPlayerClicked() {
        if (userID != null) {
            hostGameLobbyService.tryKickPlayer(subscriber, userID);
        }
    }
    //----------- handler-Methods -------------------------------------------------------------------------------------

}
