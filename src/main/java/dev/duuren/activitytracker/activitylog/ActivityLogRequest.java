package dev.duuren.activitytracker.activitylog;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

public record ActivityLogRequest(
        @NotNull ActivityType activityType,
        @Positive int durationMinutes,
        @PositiveOrZero Double distanceKm,
        String notes
) {
}
