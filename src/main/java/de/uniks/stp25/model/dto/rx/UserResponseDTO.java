package de.uniks.stp25.model.dto.rx;


public record UserResponseDTO(
        String createdAt,
        String updatedAt,
        String _id,
        String name,
        String status,
        String avatar
) {
}
