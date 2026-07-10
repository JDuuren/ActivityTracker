package dev.duuren.activitytracker.activitylog;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDate;

@Entity
@Table(name = "activity_logs")
public class ActivityLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ActivityType activityType;

    @Column(nullable = false)
    private int durationMinutes;

    private Double distanceKm;

    // set once at creation time; deliberately has no setter so it can't be backdated via an update
    @Column(nullable = false)
    private LocalDate loggedAt;

    private String notes;

    protected ActivityLog() {
        // required by JPA
    }

    public ActivityLog(ActivityType activityType, int durationMinutes, Double distanceKm, LocalDate loggedAt, String notes) {
        this.activityType = activityType;
        this.durationMinutes = durationMinutes;
        this.distanceKm = distanceKm;
        this.loggedAt = loggedAt;
        this.notes = notes;
    }

    public Long getId() {
        return id;
    }

    public ActivityType getActivityType() {
        return activityType;
    }

    public void setActivityType(ActivityType activityType) {
        this.activityType = activityType;
    }

    public int getDurationMinutes() {
        return durationMinutes;
    }

    public void setDurationMinutes(int durationMinutes) {
        this.durationMinutes = durationMinutes;
    }

    public Double getDistanceKm() {
        return distanceKm;
    }

    public void setDistanceKm(Double distanceKm) {
        this.distanceKm = distanceKm;
    }

    public LocalDate getLoggedAt() {
        return loggedAt;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }
}
