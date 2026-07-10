package dev.duuren.activitytracker.activitylog

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.time.LocalDate

@Entity
@Table(name = "activity_logs")
class ActivityLog(
    @field:Enumerated(EnumType.STRING)
    @field:Column(nullable = false)
    var activityType: ActivityType,

    @field:Column(nullable = false)
    var durationMinutes: Int,

    var distanceKm: Double?,

    // set once at creation time; deliberately has no setter so it can't be backdated via an update
    @field:Column(nullable = false)
    val loggedAt: LocalDate,

    var notes: String?
) {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null
        private set
}
