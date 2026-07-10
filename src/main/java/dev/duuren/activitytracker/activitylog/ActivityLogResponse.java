package dev.duuren.activitytracker.activitylog;

import java.time.LocalDate;

public record ActivityLogResponse(
        Long id,
        ActivityType activityType,
        int durationMinutes,
        Double distanceKm,
        LocalDate loggedAt,
        String notes
) {

    static ActivityLogResponse from(ActivityLog activityLog) {
        return new ActivityLogResponse(
                activityLog.getId(),
                activityLog.getActivityType(),
                activityLog.getDurationMinutes(),
                activityLog.getDistanceKm(),
                activityLog.getLoggedAt(),
                activityLog.getNotes()
        );
    }
}
