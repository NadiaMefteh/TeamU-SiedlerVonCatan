package de.uniks.stp25.model.dto.tx;

/**
 * @param ready (opt) {@code boolean} ready status of the member
 * @param color (opt) {@code String($color)} color of the member (format: #0075ff)
 * @param spectator (opt) {@code boolean} true if the member is a spectator
 */
public record UpdateMemberDTO(
        Boolean ready,
        String color,
        boolean spectator
) {
}
