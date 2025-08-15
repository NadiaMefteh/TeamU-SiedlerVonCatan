package de.uniks.stp25.model.dto.tx;

/**
 * @param refreshToken (req) {@code String($jwt)} refresh token of the user
 */
public record RefreshDTO(
        String refreshToken
) {
}
