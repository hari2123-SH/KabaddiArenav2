package com.kabaddi.arena.ui.history

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.lifecycle.*
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.kabaddi.arena.data.model.MatchStats
import com.kabaddi.arena.data.repository.KabaddiRepository
import com.kabaddi.arena.databinding.ItemMatchHistoryBinding
import java.text.SimpleDateFormat
import java.util.*

class HistoryViewModel(private val repository: KabaddiRepository) : ViewModel() {
    val matchStatsList: LiveData<List<MatchStats>> = liveData {
        repository.allMatches.asFlow().collect { matches ->
            val statsList = matches.map { match ->
                repository.getMatchStats(match.id) ?: com.kabaddi.arena.data.model.MatchStats(match, emptyList())
            }
            emit(statsList)
        }
    }
}

class HistoryViewModelFactory(private val repository: KabaddiRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(HistoryViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return HistoryViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

class MatchHistoryAdapter(private val onClick: (Long) -> Unit) :
    ListAdapter<MatchStats, MatchHistoryAdapter.ViewHolder>(DIFF) {

    private val sdf = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return ViewHolder(ItemMatchHistoryBinding.inflate(LayoutInflater.from(parent.context), parent, false))
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) = holder.bind(getItem(position))

    inner class ViewHolder(private val b: ItemMatchHistoryBinding) : RecyclerView.ViewHolder(b.root) {
        fun bind(stats: MatchStats) {
            b.tvOpponent.text = "vs ${stats.match.opponentTeam}"
            b.tvPlayerName.text = stats.match.playerName
            b.tvDate.text = sdf.format(Date(stats.match.matchDate))
            b.tvPoints.text = "${stats.totalPoints} pts"
            b.tvRaidRate.text = "Raid: ${String.format("%.0f%%", stats.raidSuccessRate)}"
            b.tvTackleRate.text = "Tackle: ${String.format("%.0f%%", stats.tackleSuccessRate)}"
            b.tvStatus.text = if (stats.match.isCompleted) "✓ Completed" else "⏸ In Progress"
            b.root.setOnClickListener { onClick(stats.match.id) }
        }
    }

    companion object {
        private val DIFF = object : DiffUtil.ItemCallback<MatchStats>() {
            override fun areItemsTheSame(a: MatchStats, b: MatchStats) = a.match.id == b.match.id
            override fun areContentsTheSame(a: MatchStats, b: MatchStats) = a == b
        }
    }
}
