package de.uniks.stp25.model.dto.tx;

import de.uniks.stp25.model.dto.rx.HarborResponseDTO;
import de.uniks.stp25.model.dto.rx.TileResponseDTO;

import java.util.List;

public record CreateMapTemplateDTO(
        String name,
        String icon,
        String description,
        List<TileTemplateDTO> tiles,
        List<HarborResponseDTO> harbors
) {
}
