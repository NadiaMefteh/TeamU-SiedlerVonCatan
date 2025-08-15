package de.uniks.stp25.model.dto.rx;

public record BuildingResponseDTO(
        int x,
        int y,
        int z,
        String _id,
        int side,
        String type,
        String gameId,
        String owner
) {
}
