package com.kabaddi.arena.ui.home

import androidx.lifecycle.*
import com.kabaddi.arena.data.model.Match
import com.kabaddi.arena.data.repository.KabaddiRepository
import kotlinx.coroutines.launch

data class OverallStats(
    val totalMatches: Int,
    val avgPoints: Float,
    val avgRaidSuccess: Float,
    val bestScore: Int
)

class HomeViewModel(private val repository: KabaddiRepository) : ViewModel() {

    val activeMatch: LiveData<Match?> = liveData {
        emit(repository.getActiveMatch())
    }

    val recentStats: LiveData<OverallStats?> = liveData {
        val allStats = repository.getAllMatchStats()
        if (allStats.isEmpty()) {
            emit(null)
        } else {
            val completed = allStats.filter { it.match.isCompleted }
            val totalMatches = completed.size
            val avgPoints = if (totalMatches > 0) completed.map { it.totalPoints }.average().toFloat() else 0f
            val avgRaidSuccess = if (totalMatches > 0) completed.map { it.raidSuccessRate }.average().toFloat() else 0f
            val bestScore = completed.maxOfOrNull { it.totalPoints } ?: 0
            emit(OverallStats(totalMatches, avgPoints, avgRaidSuccess, bestScore))
        }
    }
}

class HomeViewModelFactory(private val repository: KabaddiRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(HomeViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return HomeViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
