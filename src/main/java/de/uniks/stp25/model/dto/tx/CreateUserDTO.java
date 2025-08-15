package de.uniks.stp25.model.dto.tx;

/**
 * @param name     (req) {@code String} name of the user
 * @param avatar   (opt) {@code String($url)} url to the avatar
 * @param password (req) {@code String} password of the user
 */
public record CreateUserDTO(
        String name,
        String avatar,
        String password
) {
}
