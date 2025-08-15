package de.uniks.stp25.model.dto.rx;

public record TileResponseDTO(
        int x,
        int y,
        int z,
        String type,
        String numberToken
) {
}
