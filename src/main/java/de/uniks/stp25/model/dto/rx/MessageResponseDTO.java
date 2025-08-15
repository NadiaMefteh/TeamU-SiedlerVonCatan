package de.uniks.stp25.model.dto.rx;

public record MessageResponseDTO(
        String createdAt,
        String updatedAt,
        String _id,
        String sender,
        String body
) {
}
