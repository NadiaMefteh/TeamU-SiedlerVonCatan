package de.uniks.stp25.model.dto.tx;

import de.uniks.stp25.model.dto.GameSettingsDTO;

/**
 * @param name     (req) {@code String} name of the game
 * @param started  (opt) {@code boolean} state of the game
 * @param settings  (opt) {@code GameSettingsDTO} settings of the game
 * @param password (req) {@code String} password of the game
 */
public record CreateGameDTO(
        String name,
        boolean started,
        GameSettingsDTO settings,
        String password
) {
}
