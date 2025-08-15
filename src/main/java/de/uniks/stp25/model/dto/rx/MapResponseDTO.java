package de.uniks.stp25.model.dto.rx;

import java.util.List;

public record MapResponseDTO(
        String gameID,
        List<TileResponseDTO> tiles,
        List<HarborResponseDTO> harbors
) {
}
