package de.uniks.stp25.model.dto.rx;

import de.uniks.stp25.model.dto.GameSettingsDTO;

/**
 * Represents a Data Transfer Object (DTO) for the response of a Game entity.
 * This record encapsulates various details about a game, including its creation
 * and update timestamps, unique identifier, name, owner, number of members,
 * status, and associated game settings.
 * Fields:
 * - createdAt: A string representing the timestamp of when the game was created.
 * - updatedAt: A string representing the timestamp of the last update to the game.
 * - _id: A unique string identifier for the game.
 * - name: The name of the game.
 * - owner: The identifier of the user who owns the game.
 * - members: An integer representing the number of members currently in the game.
 * - started: A boolean indicating whether the game has started.
 * - settings: An instance of GameSettingsDTO providing configuration details of the game.
 */
public record GameResponseDTO(
        String createdAt,
        String updatedAt,
        String _id,
        String name,
        String owner,
        int members,
        boolean started,
        GameSettingsDTO settings
) {
}
