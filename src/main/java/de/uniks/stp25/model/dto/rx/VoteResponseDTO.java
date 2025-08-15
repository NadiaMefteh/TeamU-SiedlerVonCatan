package de.uniks.stp25.model.dto.rx;

public record VoteResponseDTO(
        String createdAt,
        String updatedAt,
        String mapId,
        String userId,
        int score
) {
}
