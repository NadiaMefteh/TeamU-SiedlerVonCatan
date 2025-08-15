package de.uniks.stp25.model.dto.rx;

import java.util.List;

public record GroupResponseDTO(
        String createdAt,
        String updatedAt,
        String _id,
        String name,
        List<String> members
) {
}
