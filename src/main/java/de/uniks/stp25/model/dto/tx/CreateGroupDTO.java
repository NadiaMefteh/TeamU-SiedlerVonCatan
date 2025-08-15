package de.uniks.stp25.model.dto.tx;

import java.util.List;

/**
 * @param name    (opt) {@code String} name of the group
 * @param members (req) {@code List<String>} list of the IDs of the members of the group
 */
public record CreateGroupDTO(
        String name,
        List<String> members
) {
}
