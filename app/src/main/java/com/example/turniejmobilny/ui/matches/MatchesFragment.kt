package com.example.turniejmobilny.ui.matches

import android.app.DatePickerDialog
import android.app.TimePickerDialog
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
import com.example.turniejmobilny.data.model.Match
import com.example.turniejmobilny.data.model.Team
import com.example.turniejmobilny.data.model.Tournament
import com.example.turniejmobilny.data.model.repository.MatchRepository
import com.example.turniejmobilny.data.model.repository.TeamRepository
import com.example.turniejmobilny.data.model.repository.TournamentRepository
import com.example.turniejmobilny.databinding.DialogAddMatchBinding
import com.example.turniejmobilny.databinding.DialogAddTeamBinding
import com.example.turniejmobilny.databinding.FragmentMatchesBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import java.util.Calendar
import java.util.Locale
import android.content.Intent
class MatchesFragment : Fragment() {

    private var _binding: FragmentMatchesBinding? = null
    private val binding get() = _binding!!

    private lateinit var tournamentRepository: TournamentRepository
    private lateinit var teamRepository: TeamRepository
    private lateinit var matchRepository: MatchRepository
    private lateinit var adapter: MatchAdapter

    private var tournaments: List<Tournament> = emptyList()
    private var teams: List<Team> = emptyList()
    private var selectedTournamentId: Long = -1L
    private var selectedFilterTeamId: Long = -1L

    private var pendingFilerTeamId: Long = -1L


    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMatchesBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        tournamentRepository = TournamentRepository(requireContext())
        teamRepository = TeamRepository(requireContext())
        matchRepository = MatchRepository(requireContext())
        selectedTournamentId = savedInstanceState?.getLong(KEY_SELECTED_TOURNAMENT_ID, -1L) ?: -1L
        pendingFilerTeamId = savedInstanceState?.getLong(KEY_SELECTED_TOURNAMENT_ID, -1L) ?: -1L

        setupRecyclerView()
        setupListeners()
        loadTournaments()
    }

    override fun onResume() {
        super.onResume()
        if(selectedTournamentId > 0 && teams.size >= 2){
            loadMatches()
        }
    }
    private fun setupRecyclerView() {
        adapter = MatchAdapter(
            onMatchClick = { match ->
                val intent = Intent(requireContext(), MatchDetailsActivity::class.java).apply {
                    putExtra(MatchDetailsActivity.EXTRA_MATCH_ID, match.id)
                }
                startActivity(intent)
            },
            onDeleteClick = { match -> showDeleteConfirmation(match) }
        )
        binding.rvMatches.layoutManager = LinearLayoutManager(requireContext())
        binding.rvMatches.adapter = adapter
    }

    private fun setupListeners() {
        binding.fabAddMatch.setOnClickListener {
            if (selectedTournamentId > 0 && teams.size >= 2) {
                showAddMatchDialog()
            }
        }
    }

    private fun loadTournaments() {
        tournaments = tournamentRepository.getAllTournaments()

        if (tournaments.isEmpty()) {
            selectedTournamentId = -1L
            binding.tvMatchesTournamentLabel.isVisible = false
            binding.spinnerMatchesTournament.isVisible = false
            binding.tvMatchesFilterLabel.isVisible = false
            binding.spinnerFilterTeam.isVisible = false
            binding.fabAddMatch.isVisible = false
            binding.tvEmptyMatches.text = getString(R.string.teams_no_tournaments)
            binding.tvEmptyMatches.isVisible = true
            adapter.submitList(emptyList(), emptyMap())
            return
        }

        binding.tvMatchesTournamentLabel.isVisible = true
        binding.spinnerMatchesTournament.isVisible = true

        val spinnerAdapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_spinner_item,
            tournaments.map { "${it.name} (${it.date})" }
        ).apply {
            setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        }

        binding.spinnerMatchesTournament.adapter = spinnerAdapter
        val savedIndex = tournaments.indexOfFirst { it.id == selectedTournamentId }
        if (savedIndex >= 0) {
            binding.spinnerMatchesTournament.setSelection(savedIndex, false)
        }
        binding.spinnerMatchesTournament.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                selectedTournamentId = tournaments[position].id
                loadTeamsForFilter()
            }

            override fun onNothingSelected(parent: AdapterView<*>?) = Unit
        }
    }

    private fun loadTeamsForFilter() {
        teams = teamRepository.getTeamsByTournament(selectedTournamentId)
        selectedFilterTeamId = -1L

        if (teams.size < 2) {
            binding.tvMatchesFilterLabel.isVisible = false
            binding.spinnerFilterTeam.isVisible = false
            binding.fabAddMatch.isVisible = false
            binding.tvEmptyMatches.text = getString(R.string.matches_need_two_teams)
            binding.tvEmptyMatches.isVisible = true
            adapter.submitList(emptyList(), emptyMap())
            return
        }

        binding.tvMatchesFilterLabel.isVisible = true
        binding.spinnerFilterTeam.isVisible = true
        binding.fabAddMatch.isVisible = true

        val filterOptions = listOf(getString(R.string.matches_all_teams)) + teams.map { it.name }
        val filterAdapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_spinner_item,
            filterOptions
        ).apply {
            setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        }

        binding.spinnerFilterTeam.adapter = filterAdapter
        if (pendingFilerTeamId > 0) {
            val teamIndex = teams.indexOfFirst { it.id == pendingFilerTeamId }
            if (teamIndex >= 0) {
                selectedFilterTeamId = pendingFilerTeamId
                binding.spinnerFilterTeam.setSelection(teamIndex + 1, false)
            }
            pendingFilerTeamId = -1L
        }
        binding.spinnerFilterTeam.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                selectedFilterTeamId = if (position == 0) -1L else teams[position - 1].id
                loadMatches()
            }

            override fun onNothingSelected(parent: AdapterView<*>?) = Unit
        }
    }

    private fun loadMatches() {
        val matches = if (selectedFilterTeamId > 0) {
            matchRepository.getMatchesByTeam(selectedTournamentId, selectedFilterTeamId)
        } else {
            matchRepository.getMatchesByTournament(selectedTournamentId)
        }

        val teamNames = teams.associate { it.id to it.name }
        adapter.submitList(matches, teamNames)
        binding.tvEmptyMatches.text = getString(R.string.matches_empty)
        binding.tvEmptyMatches.isVisible = matches.isEmpty()
    }

    private fun showAddMatchDialog() {
        val dialogBinding = DialogAddMatchBinding.inflate(layoutInflater)

        val teamNames = teams.map { it.name }
        val teamAdapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_spinner_item,
            teamNames
        ).apply {
            setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        }

        dialogBinding.spinnerHomeTeam.adapter = teamAdapter
        dialogBinding.spinnerAwayTeam.adapter = teamAdapter
        if (teams.size >= 2) {
            dialogBinding.spinnerAwayTeam.setSelection(1)
        }

        dialogBinding.etMatchDateTime.setOnClickListener {
            showDateTimePicker { selectedDateTime ->
                dialogBinding.etMatchDateTime.setText(selectedDateTime)
                dialogBinding.tilMatchDateTime.error = null
            }
        }

        val dialog = MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.add_match_title)
            .setView(dialogBinding.root)
            .setNegativeButton(R.string.action_cancel, null)
            .setPositiveButton(R.string.action_add, null)
            .create()

        dialog.setOnShowListener {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                val homeTeam = teams[dialogBinding.spinnerHomeTeam.selectedItemPosition]
                val awayTeam = teams[dialogBinding.spinnerAwayTeam.selectedItemPosition]
                val dateTime = dialogBinding.etMatchDateTime.text?.toString()?.trim().orEmpty()
                val pitch = dialogBinding.etMatchDateTime.text?.toString()?.trim().orEmpty()

                var isValid = true

                if (homeTeam.id == awayTeam.id) {
                    dialogBinding.tvTeamError.text = getString(R.string.error_same_team)
                    dialogBinding.tvTeamError.isVisible = true
                    isValid = false
                } else {
                    dialogBinding.tvTeamError.isVisible = false
                }

                if (dateTime.isEmpty()) {
                    dialogBinding.tilMatchDateTime.error = getString(R.string.error_empty_datetime)
                    isValid = false
                } else {
                    dialogBinding.tilMatchDateTime.error = null
                }

                if (pitch.isEmpty()) {
                    dialogBinding.tilMatchPitch.error = getString(R.string.error_empty_pitch)
                    isValid = false
                } else {
                    dialogBinding.tilMatchPitch.error = null
                }

                if (isValid && matchRepository.hasPitchConflict(selectedTournamentId, dateTime, pitch)) {
                    dialogBinding.tilMatchPitch.error = getString(R.string.error_pitch_conflict)
                    isValid = false
                }

                if (!isValid) return@setOnClickListener

                matchRepository.insertMatch(
                    Match(
                        tournamentId = selectedTournamentId,
                        homeTeamId = homeTeam.id,
                        awayTeamId = awayTeam.id,
                        matchDateTime = dateTime,
                        pitch = pitch
                    )
                )
                loadMatches()
                dialog.dismiss()
            }
        }

        dialog.show()
    }

    private fun showDateTimePicker(onSelected: (String) -> Unit) {
        val cal = Calendar.getInstance()
        DatePickerDialog(
            requireContext(),
            { _, year, month, dayOfMonth ->
                TimePickerDialog(
                    requireContext(),
                    { _, hourOfDay, minute ->
                        val formatted = String.format(
                            Locale.US,
                            "%04d-%02d-%02d %02d:%02d",
                            year,
                            month + 1,
                            dayOfMonth,
                            hourOfDay,
                            minute
                        )
                        onSelected(formatted)
                    },
                    cal.get(Calendar.HOUR_OF_DAY),
                    cal.get(Calendar.MINUTE),
                    true
                ).show()
            },
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH),
            cal.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    private fun showDeleteConfirmation(match: Match) {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.delete_match_title)
            .setMessage(R.string.delete_match_message)
            .setNegativeButton(R.string.action_cancel, null)
            .setPositiveButton(R.string.action_delete) { _, _ ->
                matchRepository.deleteMatch(match.id)
                loadMatches()
            }
            .show()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putLong(KEY_SELECTED_TOURNAMENT_ID, selectedTournamentId)
        outState.putLong(KEY_SELECTED_FILTER_TEAM_ID, selectedFilterTeamId)
    }

    companion object {
        private const val KEY_SELECTED_TOURNAMENT_ID = "key_selected_tournament_id"
        private const val KEY_SELECTED_FILTER_TEAM_ID = "key_selected_filter_team_id"
    }
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}