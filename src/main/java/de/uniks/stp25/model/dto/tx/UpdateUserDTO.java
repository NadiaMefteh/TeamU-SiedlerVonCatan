package de.uniks.stp25.model.dto.tx;

/**
 * @param name     (opt) {@code String} name of the user
 * @param status   (opt) {@code String} status of the user
 * @param avatar   (opt) {@code String($url)} url to the avatar (available: 'online', 'offline')
 * @param password (opt) {@code String} password of the user
 */

public record UpdateUserDTO(
        String name,
        String status,
        String avatar,
        String password
) {
}
