package com.kabaddi.arena.data.repository

import androidx.lifecycle.LiveData
import com.kabaddi.arena.data.db.EventDao
import com.kabaddi.arena.data.db.MatchDao
import com.kabaddi.arena.data.model.Match
import com.kabaddi.arena.data.model.MatchEvent
import com.kabaddi.arena.data.model.MatchStats

class KabaddiRepository(
    private val matchDao: MatchDao,
    private val eventDao: EventDao
) {
    val allMatches: LiveData<List<Match>> = matchDao.getAllMatches()

    suspend fun insertMatch(match: Match): Long = matchDao.insertMatch(match)
    suspend fun updateMatch(match: Match) = matchDao.updateMatch(match)
    suspend fun deleteMatch(match: Match) {
        eventDao.deleteEventsForMatch(match.id)
        matchDao.deleteMatch(match)
    }
    suspend fun getMatchById(id: Long): Match? = matchDao.getMatchById(id)
    suspend fun getActiveMatch(): Match? = matchDao.getActiveMatch()
    suspend fun completeMatch(matchId: Long) = matchDao.completeMatch(matchId)
    suspend fun updateVideoLink(matchId: Long, link: String) = matchDao.updateVideoLink(matchId, link)

    suspend fun insertEvent(event: MatchEvent): Long = eventDao.insertEvent(event)
    suspend fun deleteLastEvent(matchId: Long) = eventDao.deleteLastEvent(matchId)
    suspend fun getLastEvent(matchId: Long): MatchEvent? = eventDao.getLastEvent(matchId)
    fun getEventsForMatch(matchId: Long): LiveData<List<MatchEvent>> = eventDao.getEventsForMatch(matchId)

    suspend fun getMatchStats(matchId: Long): MatchStats? {
        val match = matchDao.getMatchById(matchId) ?: return null
        val events = eventDao.getEventsForMatchSync(matchId)
        return MatchStats(match, events)
    }

    suspend fun getAllMatchStats(): List<MatchStats> {
        return matchDao.getAllMatchesSync().map { match ->
            val events = eventDao.getEventsForMatchSync(match.id)
            MatchStats(match, events)
        }
    }
}
