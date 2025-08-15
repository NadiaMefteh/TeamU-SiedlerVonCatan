package de.uniks.stp25.model.dto.tx;

import io.reactivex.rxjava3.annotations.Nullable;

/**
 * Achievement DTO.
 * @param unlockedAt (opt) {@code String} date of unlocking}
 * @param progress (req) {@code int} progress of the achievement
 */
public record AchievementSendDTO(@Nullable String unlockedAt, int progress) { }
