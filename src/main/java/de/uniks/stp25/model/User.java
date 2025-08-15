package de.uniks.stp25.model;

import jakarta.inject.Inject;
import javafx.beans.property.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

public class User {
    //Bindings
    private final ObjectProperty<String> username = new SimpleObjectProperty<>();
    private final ObjectProperty<String> userID = new SimpleObjectProperty<>();
    private final ObservableList<String> friends = FXCollections.observableArrayList();
    private final ObjectProperty<String> status = new SimpleObjectProperty<>();
    private final ObjectProperty<String> avatar = new SimpleObjectProperty<>();
    private final BooleanProperty ready = new SimpleBooleanProperty();
    private final BooleanProperty autologin = new SimpleBooleanProperty();
    private final StringProperty color = new SimpleStringProperty();
    private final BooleanProperty spectator = new SimpleBooleanProperty();


    @Inject
    public User() {
        clear();
    }

    public void clear() {
        username.set("");
        friends.clear();
        status.set("");
        userID.set("");
        avatar.set("");
        color.set("");
    }

    // setter
    public User setName(String name) {
        username.set(name);
        return this;
    }

    public String getName() {
        return username.get();
    }

    public User setStatus(String status) {
        this.status.set(status);
        return this;
    }

    public boolean isReady() {
        return ready.get();
    }

    public User setReady(boolean ready) {
        this.ready.set(ready);
        return this;
    }

    public boolean isSpectator() {
        return spectator.get();
    }

    public void setSpectator(boolean spectator) {
        this.spectator.set(spectator);
    }

    public String getUserID() {
        return userID.get();
    }

    public User setUserID(String id) {
        this.userID.set(id);
        return this;
    }

    public String getColor() {
        return color.get();
    }

    public User setColor(String color) {
        this.color.set(color);
        return this;
    }

    public User setAvatar(String avatar) {
        this.avatar.set(avatar);
        return this;
    }

    public boolean isAutologin() {
        return autologin.get();
    }

    public void setAutologin(boolean autologin) {
        this.autologin.set(autologin);
    }

    // Binding providers --> subscribable
    public BooleanProperty readyProperty() {
        return ready;
    }

    public StringProperty colorProperty() {
        return color;
    }

    public BooleanProperty spectatorProperty() { return spectator; }

}
