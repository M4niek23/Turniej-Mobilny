package com.example.turniejmobilny.ui.settings

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.example.turniejmobilny.R
import com.example.turniejmobilny.data.model.preferences.SettingsManager
import com.example.turniejmobilny.data.model.repository.TournamentRepository
import com.example.turniejmobilny.databinding.FragmentSettingsBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder

class SettingsFragment : Fragment() {

    private var _binding: FragmentSettingsBinding? = null
    private val binding get() = _binding!!

    private lateinit var settingsManager: SettingsManager
    private lateinit var tournamentRepository: TournamentRepository

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSettingsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        settingsManager = SettingsManager(requireContext())
        tournamentRepository = TournamentRepository(requireContext())

        loadSettings()
        setupListeners()
    }

    private fun loadSettings() {
        binding.switchDarkMode.isChecked = settingsManager.isDarkMode
        binding.etDefaultSport.setText(settingsManager.defaultSport)
        binding.etMatchDuration.setText(settingsManager.matchDurationMinutes.toString())
        binding.etPointsWin.setText(settingsManager.pointsForWin.toString())
        binding.etPointsDraw.setText(settingsManager.pointsForDraw.toString())
    }

    private fun setupListeners() {
        binding.switchDarkMode.setOnCheckedChangeListener { _, isChecked ->
            settingsManager.isDarkMode = isChecked
        }

        binding.btnSaveSettings.setOnClickListener {
            saveSettings()
        }

        binding.btnClearDatabase.setOnClickListener {
            showClearDatabaseDialog()
        }
    }

    private fun saveSettings() {
        val sport = binding.etDefaultSport.text?.toString()?.trim().orEmpty()
        val duration = binding.etMatchDuration.text?.toString()?.toIntOrNull() ?: 15
        val pointsWin = binding.etPointsWin.text?.toString()?.toIntOrNull() ?: 3
        val pointsDraw = binding.etPointsDraw.text?.toString()?.toIntOrNull() ?: 1

        if (sport.isNotEmpty()) {
            settingsManager.defaultSport = sport
        }
        settingsManager.matchDurationMinutes = duration
        settingsManager.pointsForWin = pointsWin
        settingsManager.pointsForDraw = pointsDraw

        Toast.makeText(requireContext(), R.string.settings_saved_toast, Toast.LENGTH_SHORT).show()
    }

    private fun showClearDatabaseDialog() {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.settings_clear_db_title)
            .setMessage(R.string.settings_clear_db_message)
            .setNegativeButton(R.string.action_cancel, null)
            .setPositiveButton(R.string.settings_clear_db_confirm) { _, _ ->
                tournamentRepository.clearAllTournaments()
                Toast.makeText(requireContext(), R.string.settings_clear_db_done, Toast.LENGTH_SHORT).show()
            }
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}