package de.uniks.stp25.model.dto.tx;

/**
 * @param ready    (req) {@code boolean} ready status of the member
 * @param color    (opt) {@code String($color)} color of the member (format: #0075ff)
 * @param spectator    (req) {@code boolean} spectator is true if the member is a spectator
 * @param password (req) {@code String} password of the game
 */
public record CreateMemberDTO(
        boolean ready,
        String color,
        boolean spectator,
        String password
) {
}
