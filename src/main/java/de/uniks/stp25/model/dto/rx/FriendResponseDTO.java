package de.uniks.stp25.model.dto.rx;

public record FriendResponseDTO(
        String createdAt,
        String updatedAt,
        String _id,
        String from,
        String to,
        String status
) {
}
