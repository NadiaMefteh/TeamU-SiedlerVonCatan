package de.uniks.stp25.model.dto;

public record GameSettingsDTO(int mapRadius, int victoryPoints, String mapTemplate, Boolean roll7,
                              int startingResources) {
}
