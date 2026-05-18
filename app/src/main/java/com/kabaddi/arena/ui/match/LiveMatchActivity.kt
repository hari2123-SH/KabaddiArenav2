package com.kabaddi.arena.ui.match

import android.content.Intent
import android.os.Bundle
import android.os.SystemClock
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.snackbar.Snackbar
import com.kabaddi.arena.KabaddiApp
import com.kabaddi.arena.data.model.EventType
import com.kabaddi.arena.databinding.ActivityLiveMatchBinding
import com.kabaddi.arena.ui.stats.PlayerStatsActivity
import java.text.SimpleDateFormat
import java.util.*

class LiveMatchActivity : AppCompatActivity() {
    private lateinit var binding: ActivityLiveMatchBinding
    private val viewModel: LiveMatchViewModel by viewModels {
        LiveMatchViewModelFactory((application as KabaddiApp).repository)
    }
    private var matchId: Long = -1
    private lateinit var eventLogAdapter: EventLogAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLiveMatchBinding.inflate(layoutInflater)
        setContentView(binding.root)

        matchId = intent.getLongExtra("match_id", -1)
        if (matchId == -1L) { finish(); return }

        setupUI()
        viewModel.loadMatch(matchId)
        observeData()
    }

    private fun setupUI() {
        // Event log recycler
        eventLogAdapter = EventLogAdapter()
        binding.rvEventLog.apply {
            adapter = eventLogAdapter
            layoutManager = LinearLayoutManager(this@LiveMatchActivity).apply {
                stackFromEnd = true
            }
        }

        // Raid buttons
        binding.btnTouchPoint.setOnClickListener { logEvent(EventType.TOUCH_POINT) }
        binding.btnBonusPoint.setOnClickListener { logEvent(EventType.BONUS_POINT) }
        binding.btnSuperRaid.setOnClickListener { logEvent(EventType.SUPER_RAID) }
        binding.btnEmptyRaid.setOnClickListener { logEvent(EventType.EMPTY_RAID) }
        binding.btnDoOrDie.setOnClickListener { logEvent(EventType.DO_OR_DIE_RAID) }
        binding.btnCaught.setOnClickListener { logEvent(EventType.CAUGHT) }

        // Tackle buttons
        binding.btnTackle.setOnClickListener { logEvent(EventType.TACKLE) }
        binding.btnSuperTackle.setOnClickListener { logEvent(EventType.SUPER_TACKLE) }

        // Undo
        binding.btnUndo.setOnClickListener {
            viewModel.undoLastEvent()
        }

        // End match
        binding.btnEndMatch.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("End Match?")
                .setMessage("Are you sure you want to end this match and view your performance?")
                .setPositiveButton("End Match") { _, _ ->
                    viewModel.completeMatch()
                }
                .setNegativeButton("Continue", null)
                .show()
        }

        binding.btnBack.setOnClickListener { onBackPressedDispatcher.onBackPressed() }

        // Start chronometer
        binding.chronometer.base = SystemClock.elapsedRealtime()
        binding.chronometer.start()
    }

    private fun logEvent(eventType: EventType) {
        // Get court position from court touch view if available
        val courtX = binding.courtView.lastTouchX
        val courtY = binding.courtView.lastTouchY
        viewModel.logEvent(eventType, courtX, courtY)

        // Haptic feedback
        binding.root.performHapticFeedback(android.view.HapticFeedbackConstants.VIRTUAL_KEY)

        // Visual flash
        flashButton(eventType)
    }

    private fun flashButton(eventType: EventType) {
        val btn = when (eventType) {
            EventType.TOUCH_POINT -> binding.btnTouchPoint
            EventType.BONUS_POINT -> binding.btnBonusPoint
            EventType.SUPER_RAID -> binding.btnSuperRaid
            EventType.EMPTY_RAID -> binding.btnEmptyRaid
            EventType.DO_OR_DIE_RAID -> binding.btnDoOrDie
            EventType.CAUGHT -> binding.btnCaught
            EventType.TACKLE -> binding.btnTackle
            EventType.SUPER_TACKLE -> binding.btnSuperTackle
        }
        btn.animate().scaleX(1.15f).scaleY(1.15f).setDuration(80)
            .withEndAction { btn.animate().scaleX(1f).scaleY(1f).setDuration(80).start() }
            .start()
    }

    private fun observeData() {
        viewModel.match.observe(this) { match ->
            match ?: return@observe
            binding.tvMatchTitle.text = "vs ${match.opponentTeam}"
            binding.tvPlayerName.text = match.playerName
            val sdf = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
            binding.tvMatchDate.text = sdf.format(Date(match.matchDate))
        }

        viewModel.stats.observe(this) { stats ->
            stats ?: return@observe
            binding.tvTotalPoints.text = stats.totalPoints.toString()
            binding.tvRaidSuccess.text = String.format("%.0f%%", stats.raidSuccessRate)
            binding.tvTackleSuccess.text = String.format("%.0f%%", stats.tackleSuccessRate)
            binding.tvRaidCount.text = "${stats.successfulRaids}/${stats.totalRaids}"
            binding.tvTackleCount.text = "${stats.successfulTackles}/${stats.totalTackles}"

            // Update court heatmap
            binding.courtView.updateEvents(stats.events)
        }

        viewModel.events.observe(this) { events ->
            eventLogAdapter.submitList(events.takeLast(20).reversed())
            if (events.isNotEmpty()) {
                binding.rvEventLog.smoothScrollToPosition(0)
            }
        }

        viewModel.lastUndoEvent.observe(this) { event ->
            event ?: return@observe
            Snackbar.make(binding.root, "Undone: ${event.eventType.displayName}", Snackbar.LENGTH_SHORT).show()
        }

        viewModel.matchCompleted.observe(this) { completed ->
            if (completed) {
                val intent = Intent(this, PlayerStatsActivity::class.java)
                intent.putExtra("match_id", matchId)
                startActivity(intent)
                finish()
            }
        }
    }

    override fun onDestroy() {
        binding.chronometer.stop()
        super.onDestroy()
    }
}
