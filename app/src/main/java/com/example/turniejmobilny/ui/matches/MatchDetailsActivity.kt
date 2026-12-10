package com.example.turniejmobilny.ui.matches

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.Toast
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.turniejmobilny.R
import com.example.turniejmobilny.data.model.Match
import com.example.turniejmobilny.data.model.repository.MatchRepository
import com.example.turniejmobilny.data.model.repository.TeamRepository
import com.example.turniejmobilny.databinding.ActivityMatchDetailsBinding

class MatchDetailsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMatchDetailsBinding
    private lateinit var matchRepository: MatchRepository
    private lateinit var teamRepository: TeamRepository
    private var matchId: Long = -1L

    override fun onCreate(savedInstanceState: Bundle?){
        super.onCreate(savedInstanceState)
        binding = ActivityMatchDetailsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.matchDetailsRoot) { view, insets ->
            val systemBar = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(systemBar.left, systemBar.top, systemBar.right, systemBar.bottom)
            insets
        }

        matchRepository = MatchRepository(this)
        teamRepository = TeamRepository(this)
        matchId = intent.getLongExtra(EXTRA_MATCH_ID, -1L)

        val match = matchRepository.getMatchById(matchId)
        if (match == null)
        {
            finish()
            return
        }

        bindMatchDetails(match, restoreInputs = savedInstanceState == null)
        setupListeners()
    }

    private fun bindMatchDetails(match:Match, restoreInputs: Boolean) {
        val homeName = teamRepository.getTeamById(match.homeTeamId)?.name ?: "Drużyna #${match.homeTeamId}"
        val awayName = teamRepository.getTeamById(match.awayTeamId)?.name ?: "Drużyna #${match.awayTeamId}"

        binding.tvDetailsTeams.text = "$homeName vs $awayName"
        binding.tvDetailsDateTime.text = "Termin: ${match.matchDateTime}"
        binding.tvDetailsPitch.text = "Boisko: ${match.pitch}"

        binding.tilHomeScore.hint = "Wynik: $homeName"
        binding.tilAwayScore.hint = "Wynik: $awayName"

        if (restoreInputs) {
            val isPlayed = match.status == Match.STATUS_PLAYED
            binding.switchMatchPlayed.isChecked = isPlayed
            updateScoreInputsState(isPlayed)

            if (isPlayed) {
                binding.etHomeScore.setText(match.homeScore?.toString().orEmpty())
                binding.etAwayScore.setText(match.awayScore?.toString().orEmpty())
            }
        } else {
            updateScoreInputsState(binding.switchMatchPlayed.isChecked)
        }
    }

    private fun setupListeners() {
        binding.switchMatchPlayed.setOnCheckedChangeListener { _, isChecked ->
            updateScoreInputsState(isChecked)
            if (!isChecked) {
                binding.etHomeScore.text?.clear()
                binding.etAwayScore.text?.clear()
                binding.tilHomeScore.error = null
                binding.tilAwayScore.error = null
            }
        }
        binding.btnSaveScore.setOnClickListener {
            saveMatchState()
        }
    }

    private fun updateScoreInputsState(enabled: Boolean) {
        binding.tilHomeScore.isEnabled = enabled
        binding.tilAwayScore.isEnabled = enabled
    }
    private fun saveMatchState() {
        val isPlayed = binding.switchMatchPlayed.isChecked

        if (!isPlayed) {
            matchRepository.updateMatchScore(matchId, null, null, Match.STATUS_SCHEDULED)
            Toast.makeText(this, R.string.score_saved_message, Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        val homeText = binding.etHomeScore.text?.toString()?.trim().orEmpty()
        val awayText = binding.etAwayScore.text?.toString()?.trim().orEmpty()

        val homeScore = homeText.toIntOrNull()
        val awayScore = awayText.toIntOrNull()

        var isValid = true

        when {
            homeScore == null -> {
                binding.tilHomeScore.error = getString(R.string.error_invalid_score)
                isValid = false
            }
            homeScore < 0 -> {
                binding.tilHomeScore.error = getString(R.string.error_negative_score)
                isValid = false
            }
            else -> binding.tilHomeScore.error = null
        }

        when {
            awayScore == null -> {
                binding.tilAwayScore.error = getString(R.string.error_invalid_score)
                isValid = false
            }
            awayScore < 0 -> {
                binding.tilAwayScore.error = getString(R.string.error_negative_score)
                isValid = false
            }
            else -> binding.tilAwayScore.error = null
        }

        if (!isValid) return

        matchRepository.updateMatchScore(matchId, homeScore, awayScore, Match.STATUS_PLAYED)
        Toast.makeText(this, R.string.score_saved_message, Toast.LENGTH_SHORT).show()
        finish()
    }

    companion object {
        const val EXTRA_MATCH_ID = "extra_match_id"
    }
}