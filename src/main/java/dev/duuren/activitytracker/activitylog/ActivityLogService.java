package dev.duuren.activitytracker.activitylog;

import dev.duuren.activitytracker.logging.LogLevel;
import dev.duuren.activitytracker.logging.Loggable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@Loggable
public class ActivityLogService {

    private final ActivityLogRepository activityLogRepository;

    public ActivityLogService(ActivityLogRepository activityLogRepository) {
        this.activityLogRepository = activityLogRepository;
    }

    @Transactional
    @Loggable(LogLevel.INFO)
    public ActivityLogResponse create(ActivityLogRequest request) {
        ActivityLog activityLog = new ActivityLog(
                request.activityType(),
                request.durationMinutes(),
                request.distanceKm(),
                LocalDate.now(),
                request.notes()
        );
        ActivityLog saved = activityLogRepository.save(activityLog);
        return ActivityLogResponse.from(saved);
    }

    @Transactional(readOnly = true)
    public ActivityLogResponse getById(Long id) {
        return activityLogRepository.findById(id)
                .map(ActivityLogResponse::from)
                .orElseThrow(() -> new ActivityLogNotFoundException(id));
    }

    @Transactional(readOnly = true)
    public List<ActivityLogResponse> getAll() {
        return activityLogRepository.findAll().stream()
                .map(ActivityLogResponse::from)
                .toList();
    }

    @Transactional
    @Loggable(LogLevel.INFO)
    public ActivityLogResponse update(Long id, ActivityLogRequest request) {
        ActivityLog activityLog = activityLogRepository.findById(id)
                .orElseThrow(() -> new ActivityLogNotFoundException(id));

        activityLog.setActivityType(request.activityType());
        activityLog.setDurationMinutes(request.durationMinutes());
        activityLog.setDistanceKm(request.distanceKm());
        activityLog.setNotes(request.notes());

        ActivityLog updated = activityLogRepository.save(activityLog);
        return ActivityLogResponse.from(updated);
    }

    @Transactional
    @Loggable(LogLevel.INFO)
    public void delete(Long id) {
        if (!activityLogRepository.existsById(id)) {
            throw new ActivityLogNotFoundException(id);
        }
        activityLogRepository.deleteById(id);
    }
}
