package de.uniks.stp25.controller.sub;

import de.uniks.stp25.model.GameMemberVM;
import de.uniks.stp25.model.Sprite;
import de.uniks.stp25.util.ImageCache;
import javafx.application.Platform;
import javafx.beans.value.ChangeListener;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.paint.Color;
import org.fulib.fx.annotation.controller.Component;
import org.fulib.fx.annotation.event.OnDestroy;
import org.fulib.fx.constructs.ReusableItemComponent;
import org.jetbrains.annotations.NotNull;

import javax.inject.Inject;

import static de.uniks.stp25.util.ImageCreation.paintImageInColor;

@Component(view = "MemberView.fxml")
public class MemberSubComponent extends HBox implements ReusableItemComponent<GameMemberVM> {

    @FXML
    public Label memberLabel;
    @FXML
    public ImageView readyView;
    @FXML
    public ImageView colorImageView;

    private final Image readyIcon = ImageCache.get(Sprite.ready);
    private final Image notReadyIcon = ImageCache.get(Sprite.not_ready);
    private final Image spectatorIcon = ImageCache.get(Sprite.spectator);
    private GameMemberVM currentMember;
    private final ChangeListener<Boolean> readyListener = (observable, oldValue, newValue) -> updateIcon(newValue);
    private final ChangeListener<String> colorListener = (observable, oldValue, newValue) -> updateImage(newValue);

    @Inject
    public MemberSubComponent() {
    }

    @Override
    public void setItem(@NotNull GameMemberVM member) {
        if (this.currentMember != null) {
            this.currentMember.readyProperty().removeListener(readyListener);
            this.currentMember.colorProperty().removeListener(colorListener);
        }
        this.currentMember = member;

        Platform.runLater(() -> {
            memberLabel.setText(member.getUsername());
            updateIcon(member.isReady());
            updateImage(member.getColor());
        });

        this.currentMember.readyProperty().addListener(readyListener);
        this.currentMember.colorProperty().addListener(colorListener);
    }

    private void updateIcon(Boolean isReady) {
        readyView.setImage(isReady ? readyIcon : notReadyIcon);
    }

    public void updateImage(String color) {

        if (currentMember == null) {
            colorImageView.setImage(null);
            return;
        }

        if (isSpectator(currentMember)) {
            colorImageView.setImage(spectatorIcon);
            return;
        }
        if (color == null || color.isEmpty()) {
            colorImageView.setImage(null);
        } else {
            try {
                colorImageView.setImage(paintImageInColor(ImageCache.get(Sprite.gran), Color.web(color)));
            } catch (IllegalArgumentException e) {
                colorImageView.setImage(null);
                System.err.println("Invalid color: " + color);
            }
        }
    }

    private boolean isSpectator(GameMemberVM currentMember) {
        return currentMember.isSpectator();
    }

    @OnDestroy
    public void onDestroy() {
        this.currentMember.readyProperty().removeListener(readyListener);
        this.currentMember.colorProperty().removeListener(colorListener);
    }
}
