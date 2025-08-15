package de.uniks.stp25.model.dto.tx;

/**
 * @param body (req) {@code String} content of the message
 */
public record CreateMessageDTO(
        String body
) {
}
