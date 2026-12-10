package com.example.turniejmobilny

import androidx.appcompat.app.AppCompatActivity
import com.example.turniejmobilny.databinding.ActivityStartBinding
import android.os.Bundle
import android.content.Intent
import com.example.turniejmobilny.data.model.preferences.SettingsManager
import android.widget.Toast
import com.example.turniejmobilny.data.model.db.DatabaseSeederForDemoVer

class StartActivity : AppCompatActivity() {
    private lateinit var binding: ActivityStartBinding

    override fun onCreate(savedInstantState: Bundle?){
        SettingsManager(this).applySavedTheme()
        super.onCreate(savedInstantState)
        binding = ActivityStartBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnStart.setOnClickListener {
            startActivity(Intent(this, MainActivity::class.java))
            finish()
        }
        binding.btnDemoData.setOnClickListener {
            DatabaseSeederForDemoVer.resetAndSeed(this)
            Toast.makeText(this, R.string.demo_data_loaded, Toast.LENGTH_SHORT).show()
            startActivity(Intent(this, MainActivity::class.java))
            finish()
        }
    }

}