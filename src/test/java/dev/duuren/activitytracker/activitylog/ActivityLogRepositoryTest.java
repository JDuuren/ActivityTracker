package dev.duuren.activitytracker.activitylog;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class ActivityLogRepositoryTest {

    @Autowired
    private ActivityLogRepository activityLogRepository;

    @Test
    void savesAndFindsById() {
        ActivityLog saved = activityLogRepository.save(
                new ActivityLog(ActivityType.RUNNING, 30, 5.2, LocalDate.of(2026, 7, 9), "Morning run"));

        Optional<ActivityLog> found = activityLogRepository.findById(saved.getId());

        assertThat(found).isPresent();
        assertThat(found.get().getActivityType()).isEqualTo(ActivityType.RUNNING);
        assertThat(found.get().getDurationMinutes()).isEqualTo(30);
        assertThat(found.get().getDistanceKm()).isEqualTo(5.2);
        assertThat(found.get().getLoggedAt()).isEqualTo(LocalDate.of(2026, 7, 9));
        assertThat(found.get().getNotes()).isEqualTo("Morning run");
    }

    @Test
    void findByIdReturnsEmptyWhenMissing() {
        assertThat(activityLogRepository.findById(999L)).isEmpty();
    }

    @Test
    void findByActivityTypeReturnsOnlyMatchingLogs() {
        activityLogRepository.save(
                new ActivityLog(ActivityType.RUNNING, 30, 5.0, LocalDate.of(2026, 7, 9), null));
        activityLogRepository.save(
                new ActivityLog(ActivityType.CYCLING, 45, 15.0, LocalDate.of(2026, 7, 9), null));
        activityLogRepository.save(
                new ActivityLog(ActivityType.RUNNING, 20, 3.0, LocalDate.of(2026, 7, 8), null));

        List<ActivityLog> runs = activityLogRepository.findByActivityType(ActivityType.RUNNING);

        assertThat(runs).hasSize(2);
        assertThat(runs).allMatch(log -> log.getActivityType() == ActivityType.RUNNING);
    }

    @Test
    void findAllReturnsEverySavedLog() {
        activityLogRepository.save(
                new ActivityLog(ActivityType.SWIMMING, 40, 1.5, LocalDate.of(2026, 7, 1), null));
        activityLogRepository.save(
                new ActivityLog(ActivityType.WALKING, 60, 4.0, LocalDate.of(2026, 7, 2), null));

        assertThat(activityLogRepository.findAll()).hasSize(2);
    }

    @Test
    void existsByIdReflectsPersistedState() {
        ActivityLog saved = activityLogRepository.save(
                new ActivityLog(ActivityType.OTHER, 15, null, LocalDate.of(2026, 7, 9), null));

        assertThat(activityLogRepository.existsById(saved.getId())).isTrue();
        assertThat(activityLogRepository.existsById(999L)).isFalse();
    }

    @Test
    void deleteByIdRemovesTheLog() {
        ActivityLog saved = activityLogRepository.save(
                new ActivityLog(ActivityType.STRENGTH_TRAINING, 50, null, LocalDate.of(2026, 7, 9), "Leg day"));

        activityLogRepository.deleteById(saved.getId());

        assertThat(activityLogRepository.existsById(saved.getId())).isFalse();
    }
}
