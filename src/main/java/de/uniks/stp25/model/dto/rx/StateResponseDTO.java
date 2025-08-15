package de.uniks.stp25.model.dto.rx;

import de.uniks.stp25.model.map.Point3D;

import java.util.List;

public record StateResponseDTO(
        String updatedAt,
        String gameId,
        List<ExpectedMoveResponseDTO> expectedMoves,
        Point3D robber,
        String winner
) {
}
