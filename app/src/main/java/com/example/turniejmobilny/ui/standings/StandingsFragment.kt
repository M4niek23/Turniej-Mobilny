package com.example.turniejmobilny.ui.standings

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.DividerItemDecoration
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.turniejmobilny.R
import com.example.turniejmobilny.data.model.Tournament
import com.example.turniejmobilny.data.model.repository.MatchRepository
import com.example.turniejmobilny.data.model.repository.TeamRepository
import com.example.turniejmobilny.data.model.repository.TournamentRepository
import com.example.turniejmobilny.databinding.FragmentStandingsBinding
import com.example.turniejmobilny.domain.StandingsCalculator
import com.example.turniejmobilny.ui.matches.MatchesFragment


class StandingsFragment : Fragment() {
    private var _binding: FragmentStandingsBinding? = null
    private val binding get() = _binding!!

    private lateinit var tournamentRepository: TournamentRepository
    private lateinit var teamRepository: TeamRepository
    private lateinit var matchRepository: MatchRepository
    private val calculator = StandingsCalculator()
    private lateinit var adapter: StandingsAdapter

    private var tournaments: List<Tournament> = emptyList()
    private var selectedTournamentId: Long = -1L

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentStandingsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        tournamentRepository = TournamentRepository(requireContext())
        teamRepository = TeamRepository(requireContext())
        matchRepository = MatchRepository(requireContext())
        selectedTournamentId = savedInstanceState?.getLong(KEY_SELECTED_TOURNAMENT_ID, -1L) ?: -1L

        setupRecyclerView()
        loadTournaments()
    }

    override fun onResume() {
        super.onResume()
        if (selectedTournamentId > 0) {
            loadStandings()
        }
    }

    private fun setupRecyclerView() {
        adapter = StandingsAdapter()
        val layoutManager = LinearLayoutManager(requireContext())
        binding.rvStandings.layoutManager = layoutManager
        binding.rvStandings.adapter = adapter
        binding.rvStandings.addItemDecoration(
            DividerItemDecoration(requireContext(), layoutManager.orientation)
        )
    }

    private fun loadTournaments() {
        tournaments = tournamentRepository.getAllTournaments()

        if (tournaments.isEmpty()) {
            selectedTournamentId = -1L
            binding.tvStandingsTournamentLabel.isVisible = false
            binding.spinnerStandingsTournament.isVisible = false
            binding.standingsHeader.isVisible = false
            binding.tvTieBreakerInfo.isVisible = false
            binding.tvEmptyStandings.text = getString(R.string.teams_no_tournaments)
            binding.tvEmptyStandings.isVisible = true
            adapter.submitList(emptyList())
            return
        }
        binding.tvStandingsTournamentLabel.isVisible = true
        binding.spinnerStandingsTournament.isVisible = true

        val spinnerAdapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_spinner_item,
            tournaments.map { "${it.name} (${it.date})" }
        ).apply {
            setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        }
        binding.spinnerStandingsTournament.adapter = spinnerAdapter
        val savedIndex = tournaments.indexOfFirst { it.id == selectedTournamentId }
        if (savedIndex >= 0) {
            binding.spinnerStandingsTournament.setSelection(savedIndex, false)
        }
        binding.spinnerStandingsTournament.onItemSelectedListener =
            object : AdapterView.OnItemSelectedListener {
                override fun onItemSelected(
                    parent: AdapterView<*>?,
                    view: View?,
                    position: Int,
                    id: Long
                ) {
                    selectedTournamentId = tournaments[position].id
                    loadStandings()
                }

                override fun onNothingSelected(parent: AdapterView<*>?) = Unit
            }


    }
    private fun loadStandings() {
        val teams = teamRepository.getTeamsByTournament(selectedTournamentId)
        if (teams.isEmpty())
        {
            binding.standingsHeader.isVisible = false
            binding.tvTieBreakerInfo.isVisible = false
            binding.tvEmptyStandings.text = getString(R.string.standings_empty)
            binding.tvEmptyStandings.isVisible = true
            adapter.submitList(emptyList())
            return
        }
        val matches = matchRepository.getMatchesByTournament(selectedTournamentId)
        val rows = calculator.calculate(teams, matches)
        binding.standingsHeader.isVisible = true
        binding.tvTieBreakerInfo.isVisible = true
        binding.tvEmptyStandings.isVisible = false
        adapter.submitList(rows)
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

