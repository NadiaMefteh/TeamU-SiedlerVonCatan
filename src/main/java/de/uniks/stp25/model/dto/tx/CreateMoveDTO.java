package de.uniks.stp25.model.dto.tx;

import de.uniks.stp25.model.dto.FieldSelectTargetDTO;

import java.util.HashMap;

/**
 * @param action   (req) {@code String} action of the move. (available: 'founding-roll', 'founding-settlement-1', 'founding-settlement-2', 'founding-road-1', 'founding-road-2', 'roll', 'build')
 * @param rob (opt/req) {@code FieldSelectTargetDTO} Select a player on the field to rob. Required if action is "rob", or "build" with developmentCard "knight".
 * @param resources (opt/req) {@code HashMap<String, Integer>} resources for trading. Required if action is "drop" or "offer" or "monopoly" or "year-of-plenty". Can be used with "build" action to initiate a trade. Positive values are given to the player, negative values are taken from the player
 * @param partner (opt) {@code String} To trade with the bank, use action "build" and set this to 684072366f72202b72406465. Otherwise, required if action is "accept".
 * @param developmentCard (opt) {@code String} Can be used with the "build" action to buy or play a development card. If "new", the card will be drawn at random from the deck. The starting weights are as follows:
 * knight: 14 + 6 × multiplier
 * victory-point: 5 + 0 × multiplier
 * road-building: 2 + 1 × multiplier
 * monopoly: 2 + 1 × multiplier
 * year-of-plenty: 2 + 1 × multiplier
 * Where multiplier = ceil((players - 4) / 2) if players > 4 otherwise 0.
 * Also see <a href="https://colonist.io/catan-rules/5-6-player">...</a>.
 * @param building (opt) {@link CreateBuildingDTO} building to build. If set, the building will be placed and the player will stay in turn. If unset, the current player's turn ends.
 */
public record CreateMoveDTO(
        String action,
        FieldSelectTargetDTO rob,
        HashMap<String, Integer> resources,
        String partner,
        String developmentCard,
        CreateBuildingDTO building
) {
}
