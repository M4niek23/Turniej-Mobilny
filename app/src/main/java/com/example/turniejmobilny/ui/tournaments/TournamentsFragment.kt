package com.example.turniejmobilny.ui.tournaments

import android.app.DatePickerDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AlertDialog
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.turniejmobilny.R
import com.example.turniejmobilny.data.model.Tournament
import com.example.turniejmobilny.data.model.preferences.SettingsManager
import com.example.turniejmobilny.data.model.repository.TournamentRepository
import com.example.turniejmobilny.databinding.DialogAddTournamentBinding
import com.example.turniejmobilny.databinding.FragmentTournamentsBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import java.util.Calendar
import java.util.Locale

class TournamentsFragment : Fragment() {

    private var _binding: FragmentTournamentsBinding? = null
    private val binding get() = _binding!!

    private lateinit var repository: TournamentRepository
    private lateinit var settingsManager: SettingsManager
    private lateinit var adapter: TournamentAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentTournamentsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        repository = TournamentRepository(requireContext())
        settingsManager = SettingsManager(requireContext())
        setupRecyclerView()
        setupListeners()
        loadTournaments()
    }

    private fun setupRecyclerView() {
        adapter = TournamentAdapter(
            onEditClick = { tournament -> showTournamentDialog(tournament) },
            onDeleteClick = { tournament -> showDeleteConfirmation(tournament) }
        )
        binding.rvTournaments.layoutManager = LinearLayoutManager(requireContext())
        binding.rvTournaments.adapter = adapter
    }

    private fun setupListeners() {
        binding.fabAddTournament.setOnClickListener {
            showTournamentDialog(null)
        }
    }

    private fun showTournamentDialog(existing: Tournament?) {
        val dialogBinding = DialogAddTournamentBinding.inflate(layoutInflater)

        if (existing != null) {
            dialogBinding.etTournamentName.setText(existing.name)
            dialogBinding.etTournamentSport.setText(existing.sportType)
            dialogBinding.etTournamentDate.setText(existing.date)
        } else {
            dialogBinding.etTournamentSport.setText(settingsManager.defaultSport)
            dialogBinding.etTournamentDate.setText(getTodayFormatted())
        }

        dialogBinding.etTournamentDate.setOnClickListener {
            showDatePicker { selectedDate ->
                dialogBinding.etTournamentDate.setText(selectedDate)
                dialogBinding.tilTournamentDate.error = null
            }
        }

        val titleRes = if (existing == null) R.string.add_tournament_title else R.string.edit_tournament_title
        val positiveRes = if (existing == null) R.string.action_add else R.string.action_save

        val dialog = MaterialAlertDialogBuilder(requireContext())
            .setTitle(titleRes)
            .setView(dialogBinding.root)
            .setNegativeButton(R.string.action_cancel, null)
            .setPositiveButton(positiveRes, null)
            .create()

        dialog.setOnShowListener {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                val name = dialogBinding.etTournamentName.text?.toString()?.trim().orEmpty()
                val sport = dialogBinding.etTournamentSport.text?.toString()?.trim().orEmpty()
                val date = dialogBinding.etTournamentDate.text?.toString()?.trim().orEmpty()

                var isValid = true
                if (name.isEmpty()) {
                    dialogBinding.tilTournamentName.error = getString(R.string.error_empty_name)
                    isValid = false
                } else {
                    dialogBinding.tilTournamentName.error = null
                }

                if (sport.isEmpty()) {
                    dialogBinding.tilTournamentSport.error = getString(R.string.error_empty_sport)
                    isValid = false
                } else {
                    dialogBinding.tilTournamentSport.error = null
                }

                if (date.isEmpty()) {
                    dialogBinding.tilTournamentDate.error = getString(R.string.error_empty_date)
                    isValid = false
                } else {
                    dialogBinding.tilTournamentDate.error = null
                }

                if (!isValid) return@setOnClickListener

                if (existing == null) {
                    repository.insertTournament(
                        Tournament(name = name, sportType = sport, date = date)
                    )
                } else {
                    repository.updateTournament(
                        existing.copy(name = name, sportType = sport, date = date)
                    )
                }
                loadTournaments()
                dialog.dismiss()
            }
        }

        dialog.show()
    }

    private fun showDeleteConfirmation(tournament: Tournament) {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.delete_tournament_title)
            .setMessage(R.string.delete_tournament_message)
            .setNegativeButton(R.string.action_cancel, null)
            .setPositiveButton(R.string.action_delete) { _, _ ->
                repository.deleteTournament(tournament.id)
                loadTournaments()
            }
            .show()
    }

    private fun showDatePicker(onDateSelected: (String) -> Unit) {
        val cal = Calendar.getInstance()
        DatePickerDialog(
            requireContext(),
            { _, year, month, dayOfMonth ->
                val formatted = String.format(Locale.US, "%04d-%02d-%02d", year, month + 1, dayOfMonth)
                onDateSelected(formatted)
            },
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH),
            cal.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    private fun getTodayFormatted(): String {
        val cal = Calendar.getInstance()
        return String.format(
            Locale.US,
            "%04d-%02d-%02d",
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH) + 1,
            cal.get(Calendar.DAY_OF_MONTH)
        )
    }

    private fun loadTournaments() {
        val tournaments = repository.getAllTournaments()
        adapter.submitList(tournaments)
        binding.tvEmptyState.isVisible = tournaments.isEmpty()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}