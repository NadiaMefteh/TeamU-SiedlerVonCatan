package de.uniks.stp25.model.dto.rx;

public record MemberResponseDTO(
        String createdAt,
        String updatedAt,
        String gameId,
        String userId,
        boolean ready,
        String color,
        boolean spectator
) {
}
