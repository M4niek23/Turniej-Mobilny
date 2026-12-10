package com.example.turniejmobilny.ui.teams

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import androidx.appcompat.app.AlertDialog
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.turniejmobilny.R
import com.example.turniejmobilny.data.model.Team
import com.example.turniejmobilny.data.model.Tournament
import com.example.turniejmobilny.data.model.repository.TeamRepository
import com.example.turniejmobilny.data.model.repository.TournamentRepository
import com.example.turniejmobilny.databinding.DialogAddTeamBinding
import com.example.turniejmobilny.databinding.FragmentTeamsBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder

class TeamsFragment : Fragment() {

    private var _binding: FragmentTeamsBinding? = null
    private val binding get() = _binding!!

    private lateinit var tournamentRepository: TournamentRepository
    private lateinit var teamRepository: TeamRepository
    private lateinit var adapter: TeamAdapter

    private var tournaments: List<Tournament> = emptyList()
    private var selectedTournamentId: Long = -1L

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentTeamsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        selectedTournamentId = savedInstanceState?.getLong(KEY_SELECTED_TOURNAMENT_ID, -1L) ?: -1L
        tournamentRepository = TournamentRepository(requireContext())
        teamRepository = TeamRepository(requireContext())

        setupRecyclerView()
        setupListeners()
        loadTournaments()
    }

    private fun setupRecyclerView() {
        adapter = TeamAdapter(
            onDeleteClick = { team -> showDeleteConfirmation(team) }
        )
        binding.rvTeams.layoutManager = LinearLayoutManager(requireContext())
        binding.rvTeams.adapter = adapter
    }

    private fun setupListeners() {
        binding.fabAddTeam.setOnClickListener {
            if (selectedTournamentId > 0) {
                showAddTeamDialog()
            }
        }
    }

    private fun loadTournaments() {
        tournaments = tournamentRepository.getAllTournaments()

        if (tournaments.isEmpty()) {
            selectedTournamentId = -1L
            binding.spinnerTournaments.isVisible = false
            binding.tvSelectTournamentLabel.isVisible = false
            binding.fabAddTeam.isVisible = false
            binding.tvEmptyTeams.text = getString(R.string.teams_no_tournaments)
            binding.tvEmptyTeams.isVisible = true
            adapter.submitList(emptyList())
            return
        }

        binding.spinnerTournaments.isVisible = true
        binding.tvSelectTournamentLabel.isVisible = true
        binding.fabAddTeam.isVisible = true

        val spinnerAdapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_spinner_item,
            tournaments.map { "${it.name} (${it.date})" }
        ).apply {
            setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        }

        binding.spinnerTournaments.adapter = spinnerAdapter
        val savedIndex = tournaments.indexOfFirst { it.id == selectedTournamentId }
        if (savedIndex >= 0) {
            binding.spinnerTournaments.setSelection(savedIndex, false)
        }
        binding.spinnerTournaments.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                selectedTournamentId = tournaments[position].id
                loadTeams()
            }

            override fun onNothingSelected(parent: AdapterView<*>?) = Unit
        }
    }

    private fun loadTeams() {
        val teams = teamRepository.getTeamsByTournament(selectedTournamentId)
        adapter.submitList(teams)
        binding.tvEmptyTeams.text = getString(R.string.teams_empty)
        binding.tvEmptyTeams.isVisible = teams.isEmpty()
    }

    private fun showAddTeamDialog() {
        val dialogBinding = DialogAddTeamBinding.inflate(layoutInflater)

        val dialog = MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.add_team_title)
            .setView(dialogBinding.root)
            .setNegativeButton(R.string.action_cancel, null)
            .setPositiveButton(R.string.action_add, null)
            .create()

        dialog.setOnShowListener {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                val name = dialogBinding.etTeamName.text?.toString()?.trim().orEmpty()

                when {
                    name.isEmpty() -> {
                        dialogBinding.tilTeamName.error = getString(R.string.error_empty_team_name)
                    }
                    teamRepository.teamExistsInTournament(selectedTournamentId, name) -> {
                        dialogBinding.tilTeamName.error = getString(R.string.error_duplicate_team_name)
                    }
                    else -> {
                        dialogBinding.tilTeamName.error = null
                        teamRepository.insertTeam(
                            Team(tournamentId = selectedTournamentId, name = name)
                        )
                        loadTeams()
                        dialog.dismiss()
                    }
                }
            }
        }

        dialog.show()
    }

    private fun showDeleteConfirmation(team: Team) {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.delete_team_title)
            .setMessage(R.string.delete_team_message)
            .setNegativeButton(R.string.action_cancel, null)
            .setPositiveButton(R.string.action_delete) { _, _ ->
                teamRepository.deleteTeam(team.id)
                loadTeams()
            }
            .show()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putLong(KEY_SELECTED_TOURNAMENT_ID, selectedTournamentId)
    }
    companion object {
        private const val KEY_SELECTED_TOURNAMENT_ID = "key_selected_tournament_id"
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

}