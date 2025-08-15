package de.uniks.stp25.model.dto.tx;

/**
 * @param name     (req) {@code String} name of the user
 * @param password (req) {@code String} password of the user
 */
public record LoginDTO(
        String name,
        String password
) {
}
