package de.uniks.stp25.model;

import de.uniks.stp25.model.dto.rx.MemberResponseDTO;
import de.uniks.stp25.model.dto.rx.UserResponseDTO;
import javafx.beans.property.*;

public class GameMemberVM {

    private final String userId;
    private final String username;
    private final BooleanProperty ready = new SimpleBooleanProperty(false);
    private final BooleanProperty spectator = new SimpleBooleanProperty(false);
    private final StringProperty color = new SimpleStringProperty("");

    public GameMemberVM(MemberResponseDTO member, UserResponseDTO user) {
        this.userId = member.userId();
        this.username = user.name();
        this.ready.set(member.ready());
        this.color.set(member.color());
        this.spectator.set(member.spectator());
    }

    public String getUserId() {
        return userId;
    }

    public String getUsername() {
        return username;
    }

    public boolean isReady() {
        return ready.get();
    }

    public boolean isSpectator() {
        return spectator.get();
    }

    public void setSpectator(boolean value) {
        spectator.set(value);
    }

    public BooleanProperty spectatorProperty() {
        return spectator;
    }
    public void setReady(boolean value) {
        ready.set(value);
    }

    public BooleanProperty readyProperty() {
        return ready;
    }

    public StringProperty colorProperty() {
        return color;
    }

    public void setColor(String value) {
        color.set(value);
    }

    public String getColor() {
        return color.get();
    }
}
