package de.uniks.stp25.model.dto;

/**
 * DTO for achievement summary
 * @param id {@code String} ID of the achievement}
 * @param started {@code Integer} Number of users who started the achievement
 * @param unlocked {@code Integer} Number of users who unlocked the achievement
 * @param progress {@code Integer} 	Total progress across all players
 */
public record AchievementSummaryDTO(String id, int started, int unlocked, int progress) { }
