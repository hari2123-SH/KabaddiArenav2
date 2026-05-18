package com.kabaddi.arena.data.db

import androidx.lifecycle.LiveData
import androidx.room.*
import com.kabaddi.arena.data.model.EventType
import com.kabaddi.arena.data.model.Match
import com.kabaddi.arena.data.model.MatchEvent

@Dao
interface MatchDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMatch(match: Match): Long

    @Update
    suspend fun updateMatch(match: Match)

    @Delete
    suspend fun deleteMatch(match: Match)

    @Query("SELECT * FROM matches ORDER BY createdAt DESC")
    fun getAllMatches(): LiveData<List<Match>>

    @Query("SELECT * FROM matches ORDER BY createdAt DESC")
    suspend fun getAllMatchesSync(): List<Match>

    @Query("SELECT * FROM matches WHERE id = :id")
    suspend fun getMatchById(id: Long): Match?

    @Query("SELECT * FROM matches WHERE isCompleted = 0 ORDER BY createdAt DESC LIMIT 1")
    suspend fun getActiveMatch(): Match?

    @Query("UPDATE matches SET isCompleted = 1 WHERE id = :matchId")
    suspend fun completeMatch(matchId: Long)

    @Query("UPDATE matches SET videoLink = :link WHERE id = :matchId")
    suspend fun updateVideoLink(matchId: Long, link: String)
}

@Dao
interface EventDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEvent(event: MatchEvent): Long

    @Delete
    suspend fun deleteEvent(event: MatchEvent)

    @Query("DELETE FROM events WHERE id = (SELECT MAX(id) FROM events WHERE matchId = :matchId)")
    suspend fun deleteLastEvent(matchId: Long)

    @Query("SELECT * FROM events WHERE matchId = :matchId ORDER BY timestamp ASC")
    fun getEventsForMatch(matchId: Long): LiveData<List<MatchEvent>>

    @Query("SELECT * FROM events WHERE matchId = :matchId ORDER BY timestamp ASC")
    suspend fun getEventsForMatchSync(matchId: Long): List<MatchEvent>

    @Query("SELECT * FROM events WHERE matchId = :matchId ORDER BY timestamp DESC LIMIT 1")
    suspend fun getLastEvent(matchId: Long): MatchEvent?

    @Query("DELETE FROM events WHERE matchId = :matchId")
    suspend fun deleteEventsForMatch(matchId: Long)

    @Query("SELECT COUNT(*) FROM events WHERE matchId = :matchId AND eventType IN (:raidTypes)")
    suspend fun getRaidCount(matchId: Long, raidTypes: List<String>): Int

    @Query("SELECT COUNT(*) FROM events WHERE matchId = :matchId")
    suspend fun getTotalEventCount(matchId: Long): Int
}
