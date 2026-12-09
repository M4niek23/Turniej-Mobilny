package com.example.turniejmobilny

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.example.turniejmobilny.databinding.ActivityMainBinding
import com.example.turniejmobilny.ui.start.PlaceholderFragment
import com.example.turniejmobilny.ui.settings.SettingsFragment
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.turniejmobilny.data.model.repository.TournamentRepository
import com.example.turniejmobilny.ui.teams.TeamsFragment
import com.example.turniejmobilny.ui.tournaments.TournamentsFragment
import com.example.turniejmobilny.ui.matches.MatchesFragment
import com.example.turniejmobilny.ui.standings.StandingsAdapter
import com.example.turniejmobilny.ui.standings.StandingsFragment

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(binding.fragmentContainer) { view, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(systemBars.left, systemBars.top, systemBars.right, 0)
            insets
        }

        setupBottomNavigation()

        if (savedInstanceState == null) {
            supportFragmentManager.beginTransaction()
                .replace(R.id.fragmentContainer, TournamentsFragment())
                .commit()
        }
    }

    private fun setupBottomNavigation() {
        binding.bottomNavigation.setOnItemSelectedListener { item ->
            val fragment: Fragment = when (item.itemId) {
                R.id.nav_tournaments -> TournamentsFragment()
                R.id.nav_teams -> TeamsFragment()
                R.id.nav_matches -> MatchesFragment()
                R.id.nav_standings -> StandingsFragment()
                R.id.nav_settings -> SettingsFragment()
                else -> return@setOnItemSelectedListener false
            } as Fragment
            replaceFragment(fragment)
            true
        }
    }

    private fun replaceFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragmentContainer, fragment)
            .commit()
    }
}