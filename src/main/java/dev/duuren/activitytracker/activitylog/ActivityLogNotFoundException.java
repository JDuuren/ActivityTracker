package dev.duuren.activitytracker.activitylog;

public class ActivityLogNotFoundException extends RuntimeException {

    public ActivityLogNotFoundException(Long id) {
        super("Activity log not found with id: " + id);
    }
}
