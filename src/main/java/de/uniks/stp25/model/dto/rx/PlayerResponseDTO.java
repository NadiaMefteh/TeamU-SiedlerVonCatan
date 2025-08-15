package de.uniks.stp25.model.dto.rx;

import de.uniks.stp25.model.dto.DevelopmentCardDTO;

import java.util.HashMap;
import java.util.List;

/**
 *
 * @param gameId (req)
 * @param userId (req)
 * @param color (req)
 * @param active (req)
 * @param foundingRoll (opt)
 * @param resources (req)
 * @param remainingBuildings (req)
 * @param victoryPoints (opt)
 * @param longestRoad (opt)
 * @param hasLongestRoad (opt)
 * @param hasLargestArmy (opt)
 * @param previousTradeOffer (opt)
 * @param developmentCards (opt)
 * @param tradeStatus (opt)
 */
public record PlayerResponseDTO(
        String gameId,
        String userId,
        String color,
        boolean active,
        int foundingRoll,
        HashMap<String, Integer> resources,
        HashMap<String, Integer> remainingBuildings,
        int victoryPoints,
        int longestRoad,
        boolean hasLongestRoad,
        boolean hasLargestArmy,
        HashMap<String, Integer> previousTradeOffer,
        List<DevelopmentCardDTO> developmentCards,
        int tradeStatus
) {
}
