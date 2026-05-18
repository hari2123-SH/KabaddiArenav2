package com.kabaddi.arena.ui.match

import androidx.lifecycle.*
import com.kabaddi.arena.data.model.EventType
import com.kabaddi.arena.data.model.Match
import com.kabaddi.arena.data.model.MatchEvent
import com.kabaddi.arena.data.model.MatchStats
import com.kabaddi.arena.data.repository.KabaddiRepository
import kotlinx.coroutines.launch

class LiveMatchViewModel(private val repository: KabaddiRepository) : ViewModel() {

    private val _currentMatchId = MutableLiveData<Long>()
    val currentMatchId: LiveData<Long> = _currentMatchId

    private val _match = MutableLiveData<Match?>()
    val match: LiveData<Match?> = _match

    private val _events = MutableLiveData<List<MatchEvent>>(emptyList())
    val events: LiveData<List<MatchEvent>> = _events

    private val _stats = MutableLiveData<MatchStats?>()
    val stats: LiveData<MatchStats?> = _stats

    private val _lastUndoEvent = MutableLiveData<MatchEvent?>()
    val lastUndoEvent: LiveData<MatchEvent?> = _lastUndoEvent

    private val _matchCompleted = MutableLiveData(false)
    val matchCompleted: LiveData<Boolean> = _matchCompleted

    fun loadMatch(matchId: Long) {
        _currentMatchId.value = matchId
        viewModelScope.launch {
            val match = repository.getMatchById(matchId)
            _match.postValue(match)
            refreshEvents(matchId)
        }
    }

    private suspend fun refreshEvents(matchId: Long) {
        val stats = repository.getMatchStats(matchId)
        _stats.postValue(stats)
        _events.postValue(stats?.events ?: emptyList())
    }

    fun logEvent(eventType: EventType, courtX: Float = 0.5f, courtY: Float = 0.5f) {
        val matchId = _currentMatchId.value ?: return
        viewModelScope.launch {
            val event = MatchEvent(
                matchId = matchId,
                eventType = eventType,
                courtX = courtX,
                courtY = courtY
            )
            repository.insertEvent(event)
            refreshEvents(matchId)
        }
    }

    fun undoLastEvent() {
        val matchId = _currentMatchId.value ?: return
        viewModelScope.launch {
            val lastEvent = repository.getLastEvent(matchId)
            if (lastEvent != null) {
                _lastUndoEvent.postValue(lastEvent)
                repository.deleteLastEvent(matchId)
                refreshEvents(matchId)
            }
        }
    }

    fun completeMatch() {
        val matchId = _currentMatchId.value ?: return
        viewModelScope.launch {
            repository.completeMatch(matchId)
            _matchCompleted.postValue(true)
        }
    }

    fun updateVideoLink(link: String) {
        val matchId = _currentMatchId.value ?: return
        viewModelScope.launch {
            repository.updateVideoLink(matchId, link)
            loadMatch(matchId)
        }
    }

    fun createMatch(playerName: String, opponent: String, venue: String, date: Long, onCreated: (Long) -> Unit) {
        viewModelScope.launch {
            val match = Match(
                playerName = playerName,
                opponentTeam = opponent,
                venue = venue,
                matchDate = date
            )
            val id = repository.insertMatch(match)
            onCreated(id)
        }
    }
}

class LiveMatchViewModelFactory(private val repository: KabaddiRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(LiveMatchViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return LiveMatchViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
