package de.uniks.stp25.controller.sub;

import de.uniks.stp25.model.InGamePlayer;
import de.uniks.stp25.model.Sprite;
import de.uniks.stp25.model.dto.rx.TileResponseDTO;
import de.uniks.stp25.service.InGameService;
import de.uniks.stp25.util.ImageCache;
import de.uniks.stp25.util.ImageCreation;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.image.ImageView;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import org.fulib.fx.annotation.controller.Component;
import org.fulib.fx.annotation.event.OnDestroy;
import org.fulib.fx.annotation.event.OnRender;
import org.fulib.fx.annotation.param.Param;
import org.fulib.fx.controller.Subscriber;

import javax.inject.Inject;
import java.util.ArrayList;

import static de.uniks.stp25.util.Constants.ACTION_ROBBED;

@Component(view = "RobDialog.fxml")
public class RobDialogSubComponent extends AnchorPane {

    @FXML
    HBox playerBox;

    @Inject
    InGameService inGameService;
    @Inject
    Subscriber subscriber;

    @Param("parent")
    HBox parent;
    @Param("players")
    ArrayList<InGamePlayer> players;
    @Param("tile")
    TileResponseDTO tile;

    @Inject
    public RobDialogSubComponent() {
    }

    @OnRender
    public void onRender() {
        if (players != null && !players.isEmpty()) {
            if (players.size() == 2) {
                playerBox.setSpacing(100);
            } else {
                playerBox.setSpacing(30);
            }

            for (InGamePlayer player : players) {
                createCard(player);
            }
        }
    }

    private void createCard(InGamePlayer player) {
        VBox singlePlayerVBox = new VBox();
        singlePlayerVBox.setSpacing(10);

        ImageView avatar = new ImageView(ImageCreation.paintImageInColor(ImageCache.get(Sprite.user), Color.valueOf(player.getColor())));
        avatar.setFitWidth(100);
        avatar.setFitHeight(100);

        Button nameButton = new Button(player.getUsername());

        singlePlayerVBox.getChildren().addAll(avatar, nameButton);

        playerBox.getChildren().add(singlePlayerVBox);

        nameButton.setOnMouseClicked(event -> subscriber.subscribe(inGameService.rob(tile, player.getUserId()),
                moveResponseDTO -> {
                    parent.setVisible(false);
                    inGameService.currentActionProperty().set(ACTION_ROBBED);
                },
                throwable -> System.err.println("Failed to rob: " + throwable.getMessage())));
    }

    @OnDestroy
    public void onDestroy() {
        subscriber.dispose();
    }

}
