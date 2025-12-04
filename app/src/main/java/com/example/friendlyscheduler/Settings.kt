package com.example.friendlyscheduler

import android.content.SharedPreferences
import android.os.Bundle
import android.view.MenuItem
import android.widget.ArrayAdapter
import android.widget.Spinner
import android.widget.Switch
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.appcompat.widget.Toolbar
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class Settings : AppCompatActivity() {

    private lateinit var spinner : Spinner
    private lateinit var sp : SharedPreferences
    private var dm : Boolean = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_settings)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val toolbar = findViewById<Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.setDisplayShowHomeEnabled(true)

        sp = getSharedPreferences("DarkMode", MODE_PRIVATE)
        val darkmode_switch = findViewById<Switch>(R.id.id_darkmode_switch)
        darkMode(darkmode_switch)

        spinner = findViewById<Spinner>(R.id.spinner)
        val listitems = listOf<String>("\uD83C\uDDEA\uD83C\uDDEC اللغة العربية", "English \uD83C\uDFC8")
        val arrayAdapter = ArrayAdapter(this, R.layout.spinner_item, listitems)
        arrayAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinner.adapter = arrayAdapter
    }

    private fun darkMode(switch: Switch) {
        dm = sp.getBoolean("dark", false)
        if (dm) {
            switch.setChecked(true)
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
        }
        switch.setOnClickListener{
            dm = switch.isChecked
            sp.edit().putBoolean("dark", dm).apply()
            AppCompatDelegate.setDefaultNightMode(if(dm) AppCompatDelegate.MODE_NIGHT_YES else AppCompatDelegate.MODE_NIGHT_NO)
        }
    }
    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == android.R.id.home) {
            onBackPressed()
            return true
        }
        return super.onOptionsItemSelected(item)
    }
}