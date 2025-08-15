package de.uniks.stp25.model;

import de.uniks.stp25.model.dto.DevelopmentCardDTO;
import de.uniks.stp25.model.dto.rx.PlayerResponseDTO;
import de.uniks.stp25.model.dto.rx.UserResponseDTO;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.ObservableMap;

import java.util.HashMap;
import java.util.List;


public class InGamePlayer {

    private String userId;
    private String username;
    private final ObservableMap<String, Integer> resources = FXCollections.observableHashMap();
    private HashMap<String, Integer> remainingBuildings;
    private final BooleanProperty isCurrentPlayer = new SimpleBooleanProperty(true);
    private final IntegerProperty roadLength = new SimpleIntegerProperty(0);
    private final IntegerProperty victoryPoints = new SimpleIntegerProperty(0);
    private final BooleanProperty hasRolled = new SimpleBooleanProperty(false);
    private final IntegerProperty founding = new SimpleIntegerProperty(0);
    private PlayerResponseDTO player;
    private final List<DevelopmentCardDTO> devCards = FXCollections.observableArrayList();

    private String color;
    public InGamePlayer(){

    }
    public InGamePlayer(PlayerResponseDTO player, UserResponseDTO user) {
        this.player = player;
        this.userId = player.userId();
        this.username = user.name();
        this.resources.putAll(player.resources());
        this.remainingBuildings = player.remainingBuildings();
        this.color = player.color();
        this.devCards.addAll(player.developmentCards());
    }
    public InGamePlayer lateInitPlayer(PlayerResponseDTO player, UserResponseDTO user){
        this.player = player;
        this.userId = player.userId();
        this.username = user.name();
        this.resources.putAll(player.resources());
        this.remainingBuildings = player.remainingBuildings();
        this.color = player.color();
        this.devCards.addAll(player.developmentCards());
        return this;
    }

    public String getUserId() {
        return userId;
    }

    public String getUsername() {
        return username;
    }

    public void setIsCurrentPlayer(boolean isCurrent) {
        this.isCurrentPlayer.set(isCurrent);
    }

    public BooleanProperty isCurrentPlayerProperty() {
        return isCurrentPlayer;
    }

    public Boolean isCurrentPlayer() {
        return isCurrentPlayer.get();
    }

    public ObservableMap<String, Integer> resourceProperty() {
        return resources;
    }

    public void setResource(HashMap<String, Integer> resources) {
        this.resources.putAll(resources);
    }

    public void setDevCards(List<DevelopmentCardDTO> devCards) {
        this.devCards.clear();
        this.devCards.addAll(devCards);
    }

    public ObservableList<DevelopmentCardDTO> getDevCards() {
        return (ObservableList<DevelopmentCardDTO>) devCards;
    }

    public HashMap<String, Integer> getRemainingBuildings() {
        return remainingBuildings;
    }

    public void setRemainingBuildings(HashMap<String, Integer> remainingBuildings) {
        this.remainingBuildings = remainingBuildings;
    }

    public String getColor() {
        return color;
    }

    public void setRoadLength(int roadLength) {
        this.roadLength.set(roadLength);
    }

    public int getRoadLength() {
        return roadLength.get();
    }

    public IntegerProperty getRoadLengthProperty() {
        return roadLength;
    }

    public void setVictoryPoints(int points) {
        this.victoryPoints.set(points);
    }

    public int getVictoryPoints() {
        return victoryPoints.get();
    }

    public IntegerProperty getVictoryPointsProperty() {
        return victoryPoints;
    }

    public BooleanProperty hasRolledProperty() {
        return hasRolled;
    }

    public void setHasRolled(boolean hasRolled) {
        this.hasRolled.set(hasRolled);
    }

    public void setFounding(int founding) {
        this.founding.set(founding);
    }

    public IntegerProperty getFoundingProperty() {
        return founding;
    }

    public PlayerResponseDTO getPlayer() { return player;}

    public void reset() {
        this.userId = null;
        this.username = null;
        this.resources.clear();
        if (this.remainingBuildings != null) {
            this.remainingBuildings.clear();
        }
        this.isCurrentPlayer.set(false);
        this.roadLength.set(0);
        this.victoryPoints.set(0);
        this.hasRolled.set(false);
        this.founding.set(0);
        this.player = null;
        this.devCards.clear();
        this.color = null;
    }

}
