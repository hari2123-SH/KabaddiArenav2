package com.kabaddi.arena.ui.match

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.kabaddi.arena.R
import com.kabaddi.arena.data.model.EventType
import com.kabaddi.arena.data.model.MatchEvent
import com.kabaddi.arena.databinding.ItemEventLogBinding
import java.text.SimpleDateFormat
import java.util.*

class EventLogAdapter : ListAdapter<MatchEvent, EventLogAdapter.ViewHolder>(DIFF_CALLBACK) {

    private val sdf = SimpleDateFormat("HH:mm:ss", Locale.getDefault())

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemEventLogBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class ViewHolder(private val binding: ItemEventLogBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(event: MatchEvent) {
            binding.tvEventName.text = event.eventType.displayName
            binding.tvEventTime.text = sdf.format(Date(event.timestamp))

            val (iconRes, colorRes) = when {
                event.eventType == EventType.SUPER_RAID || event.eventType == EventType.SUPER_TACKLE ->
                    R.drawable.ic_star to R.color.gold
                event.eventType == EventType.EMPTY_RAID || event.eventType == EventType.CAUGHT ->
                    R.drawable.ic_close to R.color.red_dark
                event.eventType.isRaid ->
                    R.drawable.ic_raid to R.color.green_success
                else ->
                    R.drawable.ic_tackle to R.color.blue_tackle
            }

            binding.ivEventIcon.setImageResource(iconRes)
            binding.ivEventIcon.setColorFilter(
                ContextCompat.getColor(binding.root.context, colorRes)
            )

            val pointsText = when {
                event.eventType.points > 0 -> "+${event.eventType.points} pt"
                event.eventType.points < 0 -> "OUT"
                else -> "0 pt"
            }
            binding.tvPoints.text = pointsText

            val pointColor = when {
                event.eventType.points > 0 -> R.color.green_success
                event.eventType.points < 0 -> R.color.red_dark
                else -> R.color.text_secondary
            }
            binding.tvPoints.setTextColor(ContextCompat.getColor(binding.root.context, pointColor))
        }
    }

    companion object {
        private val DIFF_CALLBACK = object : DiffUtil.ItemCallback<MatchEvent>() {
            override fun areItemsTheSame(oldItem: MatchEvent, newItem: MatchEvent) = oldItem.id == newItem.id
            override fun areContentsTheSame(oldItem: MatchEvent, newItem: MatchEvent) = oldItem == newItem
        }
    }
}
