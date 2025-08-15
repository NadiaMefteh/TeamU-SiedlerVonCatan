package de.uniks.stp25.model;

import de.uniks.stp25.model.dto.GameSettingsDTO;
import de.uniks.stp25.model.dto.rx.MapTemplateResponseDTO;
import de.uniks.stp25.model.dto.rx.TileResponseDTO;
import jakarta.inject.Inject;
import jakarta.inject.Singleton;
import javafx.beans.property.*;

import java.util.List;
import java.util.function.Consumer;

@Singleton
public class GameSettings {

    public final IntegerProperty mapRadius = new SimpleIntegerProperty();
    private final IntegerProperty victoryPoints = new SimpleIntegerProperty();
    private final IntegerProperty tileSize = new SimpleIntegerProperty();
    private final ObjectProperty<MapTemplateResponseDTO> mapTemplate = new SimpleObjectProperty<>();
    private final BooleanProperty roll7 = new SimpleBooleanProperty(true);
    private final IntegerProperty startingResources = new SimpleIntegerProperty(0);
    private Consumer<GameSettings> onSettingsSelected;

    public void reset() {
        mapRadius.set(2);
        tileSize.set(radiusToTileSize(2));
        victoryPoints.set(10);
        mapTemplate.set(null);
        roll7.set(true);
        startingResources.set(0);
        recalculateTileSize();
        if (onSettingsSelected != null) onSettingsSelected.accept(this); // update if not null
    }

    @Inject
    public GameSettings() {
        // Set default values if needed
        this.mapRadius.set(2); // default
        this.victoryPoints.set(10); // default

        recalculateTileSize();

        mapRadius.addListener((obs, oldVal, newVal) -> recalculateTileSize());
    }

    public void setOnSettingsSelected(Consumer<GameSettings> callback) {
        this.onSettingsSelected = callback;
    }

    public Consumer<GameSettings> getOnSettingsSelected() {
        return onSettingsSelected;
    }

    public IntegerProperty mapRadiusProperty() {
        return mapRadius;
    }

    public IntegerProperty victoryPointsProperty() {
        return victoryPoints;
    }

    public int getMapRadius() {
        return mapRadius.get();
    }

    public void setMapRadius(int mapRadius) {
        this.mapRadius.set(mapRadius);
    }

    public int getVictoryPoints() {
        return victoryPoints.get();
    }

    public void setVictoryPoints(int victoryPoints) {
        this.victoryPoints.set(victoryPoints);
    }

    public void setMapTemplate(MapTemplateResponseDTO mapTemplate) {
        this.mapTemplate.set(mapTemplate);
        updateGameSettings(mapTemplate.tiles());
        onSettingsSelected.accept(this);
    }

    public MapTemplateResponseDTO getMapTemplate() {
        return mapTemplate.get();
    }

    public void updateMemberGameSettings(GameSettingsDTO dto) {
        if (dto != null) {
            this.mapRadius.set(dto.mapRadius());
            this.victoryPoints.set(dto.victoryPoints());
            if (dto.roll7() != null) {
                this.roll7.set(dto.roll7());
            }
            this.startingResources.set(dto.startingResources());
        }
    }

    public void updateGameSettings(List<TileResponseDTO> tiles) {
        int[] arr = getTileSize(tiles);
        tileSize.set(arr[0]);
        mapRadius.set(arr[1]); // map radius and tile size must fit together
    }

    public void recalculateTileSize() {
        tileSize.set(radiusToTileSize(mapRadius.get()));
    }

    private int radiusToTileSize(int radius) {
        return switch (radius) {
            case 2 -> 40;
            case 3 -> 30;
            case 4 -> 25;
            case 5 -> 21;
            case 6 -> 18;
            case 7 -> 16;
            case 8 -> 14;
            case 9 -> 13;
            case 10 -> 12;
            case 12 -> 10;
            case 13 -> 9;
            case 14, 15 -> 8;
            default -> 11;
        };
    }

    public int getTileSize() {
        if (tileSize.getValue() == 0) {
            System.err.println("tileSize was requested before it was set by using " +
                    "updateGameSettings for members. The host knows the tileSize since he has chosen the map template.");
            return radiusToTileSize(-1); // default
        } else {
            return tileSize.getValue();
        }
    }

    private int[] getTileSize(List<TileResponseDTO> tiles) {
        int radius = 2;
        for (TileResponseDTO tile : tiles) {
            if (calcDistance(tile) / 2 > radius) {
                radius = calcDistance(tile) / 2;
            }
        }
        return new int[]{radiusToTileSize(radius), radius};
    }

    private int calcDistance(TileResponseDTO tile) {
        return Math.abs(tile.x()) + Math.abs(tile.y()) + Math.abs(tile.z());
    }

    public GameSettingsDTO toDto() {
        int radius = mapRadius.get();
        String templateId = null;
        if (mapTemplate.get() != null) {
            radius = 10; // irrelevant. just something lower than 11 for custom maps
            templateId = mapTemplate.get()._id();
        }
        return new GameSettingsDTO(
                radius,
                victoryPoints.get(),
                templateId,
                roll7.get(),
                startingResources.get()
        );
    }


    public ObjectProperty<MapTemplateResponseDTO> mapTemplateProperty() {
        return mapTemplate;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("GameSettings{\n");
        sb.append("  mapRadius=").append(mapRadius.get()).append(",\n");
        sb.append("  tileSize=").append(tileSize.get()).append(",\n");
        sb.append("  victoryPoints=").append(victoryPoints.get()).append(",\n");
        sb.append("  startingResources=").append(startingResources.get()).append(",\n");
        sb.append("  roll7=").append(roll7.get()).append(",\n");
        sb.append("  mapTemplate=");

        MapTemplateResponseDTO template = mapTemplate.get();
        if (template != null) {
            sb.append("MapTemplateResponseDTO{")
                    .append("id=").append(template._id()).append(", ")
                    .append("name='").append(template.name()).append("', ")
                    .append("tiles=").append(template.tiles()).append(", ")
                    .append("}");
        } else {
            sb.append("null");
        }

        sb.append("\n}");
        return sb.toString();
    }
}