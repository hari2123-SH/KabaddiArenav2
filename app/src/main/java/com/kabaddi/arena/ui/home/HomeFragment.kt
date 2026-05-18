package com.kabaddi.arena.ui.home

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.kabaddi.arena.KabaddiApp
import com.kabaddi.arena.databinding.FragmentHomeBinding
import com.kabaddi.arena.ui.match.NewMatchDialog
import com.kabaddi.arena.ui.match.LiveMatchActivity

class HomeFragment : Fragment() {
    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    private val viewModel: HomeViewModel by viewModels {
        HomeViewModelFactory((requireActivity().application as KabaddiApp).repository)
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel.recentStats.observe(viewLifecycleOwner) { stats ->
            if (stats != null) {
                binding.tvTotalMatches.text = stats.totalMatches.toString()
                binding.tvAvgPoints.text = String.format("%.1f", stats.avgPoints)
                binding.tvRaidSuccess.text = String.format("%.0f%%", stats.avgRaidSuccess)
                binding.tvBestScore.text = stats.bestScore.toString()
            }
        }

        binding.btnNewMatch.setOnClickListener {
            NewMatchDialog().show(childFragmentManager, "new_match")
        }

        binding.btnResumeMatch.setOnClickListener {
            viewModel.activeMatch.value?.let { match ->
                val intent = Intent(requireContext(), LiveMatchActivity::class.java)
                intent.putExtra("match_id", match.id)
                startActivity(intent)
            }
        }

        viewModel.activeMatch.observe(viewLifecycleOwner) { match ->
            binding.btnResumeMatch.visibility = if (match != null) View.VISIBLE else View.GONE
            binding.tvResumeLabel.visibility = if (match != null) View.VISIBLE else View.GONE
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
