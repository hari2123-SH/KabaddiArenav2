package com.kabaddi.arena.ui.stats

import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.net.Uri
import android.os.Bundle
import android.os.Environment
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.FileProvider
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.*
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter
import com.github.mikephil.charting.utils.ColorTemplate
import com.kabaddi.arena.KabaddiApp
import com.kabaddi.arena.R
import com.kabaddi.arena.data.model.EventType
import com.kabaddi.arena.databinding.ActivityPlayerStatsBinding
import com.kabaddi.arena.ui.match.LiveMatchViewModelFactory
import com.kabaddi.arena.ui.match.LiveMatchViewModel
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.*

class PlayerStatsActivity : AppCompatActivity() {
    private lateinit var binding: ActivityPlayerStatsBinding
    private val viewModel: LiveMatchViewModel by viewModels {
        LiveMatchViewModelFactory((application as KabaddiApp).repository)
    }
    private var matchId: Long = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPlayerStatsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        matchId = intent.getLongExtra("match_id", -1)
        if (matchId == -1L) { finish(); return }

        viewModel.loadMatch(matchId)
        observeData()
        setupButtons()
    }

    private fun observeData() {
        viewModel.match.observe(this) { match ->
            match ?: return@observe
            binding.tvPlayerName.text = match.playerName
            binding.tvOpponent.text = "vs ${match.opponentTeam}"
            val sdf = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
            binding.tvMatchDate.text = sdf.format(Date(match.matchDate))
            if (match.videoLink.isNotEmpty()) {
                binding.btnWatchVideo.visibility = View.VISIBLE
                binding.btnWatchVideo.setOnClickListener {
                    try {
                        startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(match.videoLink)))
                    } catch (e: Exception) {
                        Toast.makeText(this, "Cannot open video link", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }

        viewModel.stats.observe(this) { stats ->
            stats ?: return@observe

            // Performance card
            binding.tvTotalPoints.text = stats.totalPoints.toString()
            binding.tvRaidSuccessRate.text = String.format("%.0f%%", stats.raidSuccessRate)
            binding.tvTackleSuccessRate.text = String.format("%.0f%%", stats.tackleSuccessRate)
            binding.tvTotalRaids.text = stats.totalRaids.toString()
            binding.tvTotalTackles.text = stats.totalTackles.toString()
            binding.tvSuperRaids.text = stats.superRaids.toString()
            binding.tvSuperTackles.text = stats.superTackles.toString()
            binding.tvEmptyRaids.text = stats.emptyRaids.toString()
            binding.tvTouchPoints.text = stats.touchPoints.toString()

            // Performance score ring
            binding.performanceProgress.progress = stats.performanceScore.toInt()
            binding.tvPerformanceScore.text = String.format("%.0f", stats.performanceScore)

            // Rating label
            binding.tvRating.text = when {
                stats.performanceScore >= 80 -> "⭐ ELITE"
                stats.performanceScore >= 60 -> "🔥 STRONG"
                stats.performanceScore >= 40 -> "💪 GOOD"
                stats.performanceScore >= 20 -> "📈 DEVELOPING"
                else -> "🌱 BEGINNER"
            }

            // Update court heatmap
            binding.courtView.updateEvents(stats.events)

            // Bar chart: event breakdown
            setupBarChart(stats)

            // Pie chart: raid vs tackle
            setupPieChart(stats)
        }
    }

    private fun setupBarChart(stats: com.kabaddi.arena.data.model.MatchStats) {
        val entries = listOf(
            BarEntry(0f, stats.touchPoints.toFloat()),
            BarEntry(1f, stats.superRaids.toFloat()),
            BarEntry(2f, stats.emptyRaids.toFloat()),
            BarEntry(3f, stats.successfulTackles.toFloat()),
            BarEntry(4f, stats.superTackles.toFloat())
        )
        val labels = listOf("Touch", "S.Raid", "Empty", "Tackle", "S.Tackle")

        val dataSet = BarDataSet(entries, "Events").apply {
            colors = listOf(
                getColor(R.color.green_success),
                getColor(R.color.gold),
                getColor(R.color.red_dark),
                getColor(R.color.blue_tackle),
                getColor(R.color.purple_super)
            )
            valueTextColor = getColor(R.color.text_primary)
            valueTextSize = 11f
        }

        binding.barChart.apply {
            data = BarData(dataSet)
            xAxis.apply {
                valueFormatter = IndexAxisValueFormatter(labels)
                position = XAxis.XAxisPosition.BOTTOM
                textColor = getColor(R.color.text_secondary)
                granularity = 1f
                setDrawGridLines(false)
            }
            axisLeft.textColor = getColor(R.color.text_secondary)
            axisRight.isEnabled = false
            legend.isEnabled = false
            description.isEnabled = false
            setBackgroundColor(getColor(R.color.surface_card))
            animateY(800)
            invalidate()
        }
    }

    private fun setupPieChart(stats: com.kabaddi.arena.data.model.MatchStats) {
        val entries = mutableListOf<PieEntry>()
        if (stats.successfulRaids > 0) entries.add(PieEntry(stats.successfulRaids.toFloat(), "Raids"))
        if (stats.successfulTackles > 0) entries.add(PieEntry(stats.successfulTackles.toFloat(), "Tackles"))
        if (stats.emptyRaids > 0) entries.add(PieEntry(stats.emptyRaids.toFloat(), "Missed"))
        if (entries.isEmpty()) entries.add(PieEntry(1f, "No Data"))

        val dataSet = PieDataSet(entries, "").apply {
            colors = listOf(
                getColor(R.color.green_success),
                getColor(R.color.blue_tackle),
                getColor(R.color.red_dark)
            )
            valueTextColor = getColor(R.color.text_primary)
            valueTextSize = 12f
        }

        binding.pieChart.apply {
            data = PieData(dataSet)
            description.isEnabled = false
            legend.textColor = getColor(R.color.text_secondary)
            setHoleColor(getColor(R.color.surface_card))
            holeRadius = 40f
            transparentCircleRadius = 45f
            setUsePercentValues(true)
            animateY(800)
            invalidate()
        }
    }

    private fun setupButtons() {
        binding.btnBack.setOnClickListener { finish() }

        binding.btnShare.setOnClickListener {
            sharePerformanceCard()
        }

        binding.btnAddVideo.setOnClickListener {
            showVideoLinkDialog()
        }
    }

    private fun sharePerformanceCard() {
        val cardView = binding.performanceCardContainer
        val bitmap = Bitmap.createBitmap(cardView.width, cardView.height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        cardView.draw(canvas)

        try {
            val file = File(getExternalFilesDir(Environment.DIRECTORY_PICTURES), "kabaddi_stats_${matchId}.png")
            FileOutputStream(file).use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }

            val uri = FileProvider.getUriForFile(this, "${packageName}.provider", file)
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "image/png"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_TEXT, "Check out my Kabaddi performance! 🏆 #KabaddiArena")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            startActivity(Intent.createChooser(shareIntent, "Share Performance Card"))
        } catch (e: Exception) {
            Toast.makeText(this, "Error sharing: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    private fun showVideoLinkDialog() {
        val input = android.widget.EditText(this).apply {
            hint = "Paste YouTube / video link here"
            setPadding(48, 24, 48, 24)
        }
        AlertDialog.Builder(this)
            .setTitle("Attach Best Raid Video")
            .setView(input)
            .setPositiveButton("Save") { _, _ ->
                val link = input.text.toString().trim()
                if (link.isNotEmpty()) {
                    viewModel.updateVideoLink(link)
                    Toast.makeText(this, "Video link saved!", Toast.LENGTH_SHORT).show()
                    binding.btnWatchVideo.visibility = View.VISIBLE
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
}
