package com.kabaddi.arena.ui.match

import android.app.DatePickerDialog
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.viewModels
import com.kabaddi.arena.KabaddiApp
import com.kabaddi.arena.databinding.DialogNewMatchBinding
import java.text.SimpleDateFormat
import java.util.*

class NewMatchDialog : DialogFragment() {
    private var _binding: DialogNewMatchBinding? = null
    private val binding get() = _binding!!
    private var selectedDate = System.currentTimeMillis()

    private val viewModel: LiveMatchViewModel by viewModels {
        LiveMatchViewModelFactory((requireActivity().application as KabaddiApp).repository)
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = DialogNewMatchBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onStart() {
        super.onStart()
        dialog?.window?.setLayout(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val sdf = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
        binding.tvDate.text = sdf.format(Date(selectedDate))

        binding.tvDate.setOnClickListener {
            val cal = Calendar.getInstance()
            DatePickerDialog(
                requireContext(),
                { _, year, month, day ->
                    cal.set(year, month, day)
                    selectedDate = cal.timeInMillis
                    binding.tvDate.text = sdf.format(Date(selectedDate))
                },
                cal.get(Calendar.YEAR),
                cal.get(Calendar.MONTH),
                cal.get(Calendar.DAY_OF_MONTH)
            ).show()
        }

        binding.btnStart.setOnClickListener {
            val playerName = binding.etPlayerName.text.toString().trim()
            val opponent = binding.etOpponent.text.toString().trim()
            val venue = binding.etVenue.text.toString().trim()

            if (playerName.isEmpty()) {
                binding.etPlayerName.error = "Enter player name"
                return@setOnClickListener
            }
            if (opponent.isEmpty()) {
                binding.etOpponent.error = "Enter opponent team"
                return@setOnClickListener
            }

            viewModel.createMatch(playerName, opponent, venue, selectedDate) { matchId ->
                val intent = Intent(requireContext(), LiveMatchActivity::class.java)
                intent.putExtra("match_id", matchId)
                startActivity(intent)
                dismiss()
            }
        }

        binding.btnCancel.setOnClickListener { dismiss() }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
