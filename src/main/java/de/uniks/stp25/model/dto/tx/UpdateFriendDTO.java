package de.uniks.stp25.model.dto.tx;

/**
 * @param status (req) {@code String} status of the friend request (available: 'accepted', 'requested')
 */
public record UpdateFriendDTO(
        String status
) {
}
