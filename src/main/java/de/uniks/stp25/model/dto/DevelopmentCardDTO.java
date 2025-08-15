package de.uniks.stp25.model.dto;

public record DevelopmentCardDTO(
        String type,
        boolean revealed,
        boolean locked
) {
}
