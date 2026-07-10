package dev.duuren.activitytracker.activitylog;

import dev.duuren.activitytracker.logging.Loggable;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/activity-logs")
@Loggable
public class ActivityLogController {

    private final ActivityLogService activityLogService;

    public ActivityLogController(ActivityLogService activityLogService) {
        this.activityLogService = activityLogService;
    }

    @PostMapping
    public ResponseEntity<ActivityLogResponse> create(@Valid @RequestBody ActivityLogRequest request) {
        ActivityLogResponse response = activityLogService.create(request);
        return ResponseEntity.created(URI.create("/api/activity-logs/" + response.id())).body(response);
    }

    @GetMapping("/{id}")
    public ActivityLogResponse getById(@PathVariable Long id) {
        return activityLogService.getById(id);
    }

    @GetMapping
    public List<ActivityLogResponse> getAll() {
        return activityLogService.getAll();
    }

    @PutMapping("/{id}")
    public ActivityLogResponse update(@PathVariable Long id, @Valid @RequestBody ActivityLogRequest request) {
        return activityLogService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        activityLogService.delete(id);
    }
}
