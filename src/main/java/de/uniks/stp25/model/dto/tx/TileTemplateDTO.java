package de.uniks.stp25.model.dto.tx;

public record TileTemplateDTO(
        int x,
        int y,
        int z,
        String type,
        String numberToken
) {
}