package com.kabaddi.arena.data.model

import android.os.Parcelable
import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.parcelize.Parcelize
import java.util.Date

@Parcelize
@Entity(tableName = "matches")
data class Match(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val playerName: String,
    val opponentTeam: String,
    val matchDate: Long = System.currentTimeMillis(),
    val venue: String = "",
    val videoLink: String = "",
    val isCompleted: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
) : Parcelable

@Parcelize
@Entity(tableName = "events")
data class MatchEvent(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val matchId: Long,
    val eventType: EventType,
    val timestamp: Long = System.currentTimeMillis(),
    val courtX: Float = 0.5f,   // normalized 0..1
    val courtY: Float = 0.5f,   // normalized 0..1
    val notes: String = ""
) : Parcelable

enum class EventType(val displayName: String, val points: Int, val isRaid: Boolean) {
    TOUCH_POINT("Touch Point", 1, true),
    BONUS_POINT("Bonus Point", 1, true),
    SUPER_RAID("Super Raid", 2, true),
    EMPTY_RAID("Empty Raid", 0, true),
    TACKLE("Tackle", 1, false),
    SUPER_TACKLE("Super Tackle", 2, false),
    DO_OR_DIE_RAID("Do-or-Die Raid", 1, true),
    CAUGHT("Caught (Out)", -1, true)
}

data class MatchStats(
    val match: Match,
    val events: List<MatchEvent>
) {
    val totalPoints: Int get() = events.sumOf { maxOf(it.eventType.points, 0) }
    val totalRaids: Int get() = events.count { it.eventType.isRaid }
    val successfulRaids: Int get() = events.count { it.eventType.isRaid && it.eventType.points > 0 }
    val raidSuccessRate: Float get() = if (totalRaids > 0) (successfulRaids.toFloat() / totalRaids) * 100 else 0f
    val totalTackles: Int get() = events.count { !it.eventType.isRaid }
    val successfulTackles: Int get() = events.count { !it.eventType.isRaid && it.eventType.points > 0 }
    val tackleSuccessRate: Float get() = if (totalTackles > 0) (successfulTackles.toFloat() / totalTackles) * 100 else 0f
    val touchPoints: Int get() = events.count { it.eventType == EventType.TOUCH_POINT }
    val superRaids: Int get() = events.count { it.eventType == EventType.SUPER_RAID }
    val superTackles: Int get() = events.count { it.eventType == EventType.SUPER_TACKLE }
    val emptyRaids: Int get() = events.count { it.eventType == EventType.EMPTY_RAID }
    val performanceScore: Float get() {
        val base = totalPoints.toFloat()
        val raidBonus = raidSuccessRate * 0.3f
        val tackleBonus = tackleSuccessRate * 0.2f
        return (base + raidBonus + tackleBonus).coerceIn(0f, 100f)
    }
}
