package de.uniks.stp25.model.dto.rx;

import de.uniks.stp25.model.dto.FieldSelectTargetDTO;

import java.util.HashMap;

/**
 * Data Transfer Object (DTO) for the response of a Move entity.
 * @param createdAt (req)
 * @param _id (req)
 * @param gameId (req)
 * @param userId (req)
 * @param action (req)
 * @param roll (opt) {@code Integer} 1..12
 * @param building (opt) {@code String} the objectId of the building.
 * @param rob (opt) {@code FieldSelectTargetDTO} Required if action is "rob", or "build" with developmentCard "knight".
 * @param resources (opt) {@code HashMap<String, Integer>} Required if action is "drop" or "offer" or "monopoly" or "year-of-plenty". Can be used with "build" action to initiate a trade. Positive values are given to the player, negative values are taken from the player.
 * @param partner (opt) {@code String} To trade with the bank, use action "build" and set this to 684072366f72202b72406465. Otherwise, required if action is "accept".
 * @param developmentCard (opt) {@code String} Can be used with the "build" action to buy or play a development card. If "new", the card will be drawn at random from the deck. The starting weights are as follows:
 *  * knight: 14 + 6 × multiplier
 *  * victory-point: 5 + 0 × multiplier
 *  * road-building: 2 + 1 × multiplier
 *  * monopoly: 2 + 1 × multiplier
 *  * year-of-plenty: 2 + 1 × multiplier
 *  * Where multiplier = ceil((players - 4) / 2) if players > 4 otherwise 0.
 *  * Also see <a href="https://colonist.io/catan-rules/5-6-player">...</a>.
 */
public record MoveResponseDTO(
        String createdAt,
        String _id,
        String gameId,
        String userId,
        String action,
        int roll,
        String building,
        FieldSelectTargetDTO rob,
        HashMap<String, Integer> resources,
        String partner,
        String developmentCard
) {
}
