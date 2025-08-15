package de.uniks.stp25.model.dto.rx;

import java.util.List;

public record ExpectedMoveResponseDTO(
        String action,
        List<String> players
) {
}
