package de.uniks.stp25.model.dto;

import io.reactivex.rxjava3.annotations.Nullable;

/**
 * DTO for achievement
 * @param createdAt (req) string($date-time)
 * @param updatedAt (req) string($date-time)
 * @param userId (req) string($objectid)
 * @param id (req) achievement id
 * @param unlockedAt string($date-time). nullable: true
 * @param progress (req) as integer
 */
public record AchievementDTO(
        String createdAt,
        String updatedAt,
        String userId,
        String id,
        @Nullable String unlockedAt,
        int progress
) { }
