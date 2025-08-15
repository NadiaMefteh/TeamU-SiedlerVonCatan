package de.uniks.stp25.model.dto.rx;

import java.util.List;

public record MapTemplateResponseDTO(
        String createdAt,
        String updatedAt,
        String _id,
        String name,
        String icon,
        String description,
        String createdBy,
        int votes,
        List<TileResponseDTO> tiles,
        List<HarborResponseDTO> harbors
) {
}
