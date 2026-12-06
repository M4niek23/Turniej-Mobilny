package com.example.turniejmobilny

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.example.turniejmobilny.databinding.ActivityMainBinding
import com.example.turniejmobilny.ui.PlaceholderFragment

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupBottomNavigation()

        if (savedInstanceState == null) {
            replaceFragment(PlaceholderFragment.newInstance(getString(R.string.menu_tournaments)))
        }
    }

    private fun setupBottomNavigation() {
        binding.bottomNavigation.setOnItemSelectedListener { item ->
            val title = when (item.itemId) {
                R.id.nav_tournaments -> getString(R.string.menu_tournaments)
                R.id.nav_teams -> getString(R.string.menu_teams)
                R.id.nav_matches -> getString(R.string.menu_matches)
                R.id.nav_settings -> getString(R.string.menu_settings)
                else -> return@setOnItemSelectedListener false
            }
            replaceFragment(PlaceholderFragment.newInstance(title))
            true
        }
    }

    private fun replaceFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragmentContainer, fragment)
            .commit()
    }
}