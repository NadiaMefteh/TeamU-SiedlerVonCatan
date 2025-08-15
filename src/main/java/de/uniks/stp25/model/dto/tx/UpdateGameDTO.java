package de.uniks.stp25.model.dto.tx;

import de.uniks.stp25.model.dto.GameSettingsDTO;

/**
 * @param name     (opt) {@code String} name of the game
 * @param owner    (opt) {@code String} ID of the member which should be the new owner
 * @param started  (opt) {@code boolean} state of the game
 * @param settings  (opt) {@code GameSettingsDTO} settings of the game
 * @param password (opt) {@code String} password of the game
 */
public record UpdateGameDTO(
        String name,
        String owner,
        boolean started,
        GameSettingsDTO settings,
        String password
) {
}
