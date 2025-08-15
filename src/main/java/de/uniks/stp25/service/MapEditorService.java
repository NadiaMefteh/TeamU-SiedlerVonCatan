package de.uniks.stp25.service;

import de.uniks.stp25.model.dto.rx.HarborResponseDTO;
import de.uniks.stp25.model.dto.rx.MapTemplateResponseDTO;
import de.uniks.stp25.model.dto.rx.TileResponseDTO;
import de.uniks.stp25.model.dto.tx.TileTemplateDTO;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;

import java.util.*;

public class MapEditorService {
    private String currentType = "random";
    private String currentCoin = "random";
    private String currentHarbor = "invalid";
    private String specificHarborType = "";
    private int currentHarborSide = 0;
    private List<TileTemplateDTO> editedTiles = new ArrayList<>();
    private List<HarborResponseDTO> editedHarbors = new ArrayList<>();

    public void setCurrentType(String currentType) {
        this.currentType = currentType;
    }
    private final BooleanProperty isEraserSelected = new SimpleBooleanProperty(false);

    public BooleanProperty isEraserSelectedProperty() {
        return isEraserSelected;
    }

    public boolean getIsEraserSelected() {
        return isEraserSelected.get();
    }

    public void setIsEraserSelected(boolean value) {
        isEraserSelected.set(value);
    }
    public void applyTypeToTile(TileTemplateDTO tile, boolean isMapLoading) {
        editedTiles.removeIf(t -> t.x() == tile.x() && t.y() == tile.y() && t.z() == tile.z());
        editedHarbors.removeIf(t -> t.x() == tile.x() && t.y() == tile.y() && t.z() == tile.z());
        if (isMapLoading) {
            editedTiles.add(tile);
        } else {
            editedTiles.add(new TileTemplateDTO(tile.x(), tile.y(), tile.z(), currentType, currentCoin));
        }
    }
    public void applyTypeToHarbor(TileTemplateDTO harbor, boolean isMapLoading) {
        editedHarbors.removeIf(t -> t.x() == harbor.x() && t.y() == harbor.y() && t.z() == harbor.z());
        editedTiles.removeIf(t -> t.x() == harbor.x() && t.y() == harbor.y() && t.z() == harbor.z());
        if (isMapLoading) {
            editedHarbors.add(new HarborResponseDTO(harbor.x(), harbor.y(), harbor.z(), Integer.parseInt(harbor.type()), harbor.numberToken()));
        } else {
            String type;
            if (currentHarbor.equals("harborSpecific")) {
                type = specificHarborType;
            } else {
                type = null;
            }
            HarborResponseDTO updated = new HarborResponseDTO(harbor.x(), harbor.y(), harbor.z(), currentHarborSide, type);
            editedHarbors.add(updated);
        }
    }
    public List<TileTemplateDTO> getEditedTiles() {
        return editedTiles;
    }
    public List<TileTemplateDTO> getTiles(int radius, MapTemplateResponseDTO mapTemplateResponseDTO) {
        List<TileTemplateDTO> tiles = new ArrayList<>();

        Map<String, TileResponseDTO> existingTiles = new HashMap<>();
        if (mapTemplateResponseDTO != null) {
            for (TileResponseDTO tile : mapTemplateResponseDTO.tiles()) {
                String key = tile.x() + "," + tile.y() + "," + tile.z();
                existingTiles.put(key, tile);
            }
            for (HarborResponseDTO harbor : mapTemplateResponseDTO.harbors()) {
                TileResponseDTO correctedHarbor = getCorrectedHarbor(harbor);
                String key = correctedHarbor.x() + "," + correctedHarbor.y() + "," + correctedHarbor.z();
                existingTiles.put(key, correctedHarbor);
            }
        }
        for (int x = -radius; x <= radius; x++) {
            for (int y = Math.max(-radius, -x - radius); y <= Math.min(radius, -x + radius); y++) {
                int z = -x - y;
                String key = x + "," + y + "," + z;

                if (existingTiles.containsKey(key)) {
                    TileResponseDTO existing = existingTiles.get(key);
                    tiles.add(new TileTemplateDTO(x, y, z, existing.type(), existing.numberToken()));
                } else {
                    tiles.add(new TileTemplateDTO(x, y, z, "build", "7"));
                }
            }
        }
        return tiles;
    }
    private TileResponseDTO getCorrectedHarbor(HarborResponseDTO harbor) {
        int edx, edy, edz, newSide;
        switch (harbor.side()) {
            case 7 -> {
                newSide = 5;
                edx = -1;
                edy = 0;
                edz = 1;
            }
            case 9 -> {
                newSide = 7;
                edx = -1;
                edy = 1;
                edz = 0;
            }
            case 11 -> {
                newSide = 9;
                edx = 0;
                edy = 1;
                edz = -1;
            }
            case 1 -> {
                newSide = 11;
                edx = 1;
                edy = 0;
                edz = -1;
            }
            case 3 -> {
                newSide = 1;
                edx = 1;
                edy = -1;
                edz = 0;
            }
            case 5 -> {
                newSide = 3;
                edx = 0;
                edy = -1;
                edz = 1;
            }
            default -> {
                return null;
            }
        }
        return new TileResponseDTO(harbor.x() + edx, harbor.y() + edy, harbor.z() + edz, newSide + "", harbor.type());
    }


    public String getCurrentType() {
        return this.currentType;
    }

    public void emptyTiles() {
        this.editedTiles = new ArrayList<>();
        this.editedHarbors = new ArrayList<>();
        this.currentType = "random";
        this.currentCoin = "random";
        this.currentHarbor = "invalid";
        this.specificHarborType = "";
        this.currentHarborSide = 0;
        isEraserSelected.set(false);
    }

    public String getCoin() {
        return this.currentCoin;
    }
    public String getCurrentHarbor() {
        return this.currentHarbor;
    }
    public void setCurrentHarbor(String harbor) {
        this.currentHarbor = harbor;
    }

    public void setCurrentCoin(String coin) {
        this.currentCoin = coin;
    }

    public void setCurrentHarborSide(int side) {
        this.currentHarborSide = side;
    }

    public int getSide() {
        return currentHarborSide;
    }

    public List<HarborResponseDTO> getEditedHarborsCorrected() {
        List<HarborResponseDTO> editedHarborsCorrected = new ArrayList<>();
        for (HarborResponseDTO harbor: editedHarbors) {
            int edx, edy, edz, newSide;
            switch (harbor.side()) {
                case 5 -> {
                    newSide = 7;
                    edx = -1;
                    edy = 0;
                    edz = 1;
                }
                case 7 -> {
                    newSide = 9;
                    edx = -1;
                    edy = 1;
                    edz = 0;
                }
                case 9 -> {
                    newSide = 11;
                    edx = 0;
                    edy = 1;
                    edz = -1;
                }
                case 11 -> {
                    newSide = 1;
                    edx = 1;
                    edy = 0;
                    edz = -1;
                }
                case 1 -> {
                    newSide = 3;
                    edx = 1;
                    edy = -1;
                    edz = 0;
                }
                case 3 -> {
                    newSide = 5;
                    edx = 0;
                    edy = -1;
                    edz = 1;
                }
                default -> {
                    return null;
                }
            }
            editedHarborsCorrected.add(new HarborResponseDTO(harbor.x() - edx, harbor.y() - edy, harbor.z() - edz, newSide, harbor.type()));
        }
        return editedHarborsCorrected;
    }

    public void setSpecificHarborType(String specificHarborType) {
        this.specificHarborType = specificHarborType;
    }
    public String getSpecificHarborType() {
        return this.specificHarborType;
    }

    public void setRandomHarborType() {
        String[] harborTypes = {"grain", "brick", "ore", "lumber", "wool"};
        Random random = new Random();
        int randomIndex = random.nextInt(harborTypes.length);

        specificHarborType = harborTypes[randomIndex];
    }
    public void removeTile(TileTemplateDTO tile) {
        editedTiles.removeIf(t -> t.x() == tile.x() && t.y() == tile.y() && t.z() == tile.z());
        editedHarbors.removeIf(t -> t.x() == tile.x() && t.y() == tile.y() && t.z() == tile.z());
    }
}

