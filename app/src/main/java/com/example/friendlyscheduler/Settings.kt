package com.example.friendlyscheduler

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.os.Build
import android.os.Build.VERSION.SDK_INT
import android.os.Bundle
import android.view.MenuItem
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Spinner
import android.widget.Switch
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.appcompat.widget.Toolbar
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import java.util.Locale

class Settings : AppCompatActivity() {

    private lateinit var spinner : Spinner
    private lateinit var spDarkMode : SharedPreferences
    private lateinit var spNotifications : SharedPreferences
    private lateinit var spLanguage : SharedPreferences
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

        spDarkMode = getSharedPreferences("DarkMode", MODE_PRIVATE)
        spNotifications = getSharedPreferences("Notification", MODE_PRIVATE)
        val darkmode_switch = findViewById<Switch>(R.id.id_darkmode_switch)
        darkMode(darkmode_switch)

        val notificationSwitch = findViewById<Switch>(R.id.id_notification_switch)
        notificationSwitch.isChecked = spNotifications.getBoolean("Notification", false)

        val requestPermissionLauncher = registerForActivityResult(
            ActivityResultContracts.RequestPermission(),
        ) { isGranted: Boolean ->
            if (isGranted) {
                Toast.makeText(this, R.string.string_notification_enabled, Toast.LENGTH_SHORT).show()
                notificationSwitch.isChecked = true
                spNotifications.edit().putBoolean("Notification", true).apply()
            } else {
                Toast.makeText(this, R.string.string_notification_disabled,Toast.LENGTH_SHORT).show()
                notificationSwitch.isChecked = false
                spNotifications.edit().putBoolean("Notification", false).apply()
            }
        }
        notificationSwitch.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                if (SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    if (ContextCompat.checkSelfPermission(
                            this,
                            Manifest.permission.POST_NOTIFICATIONS) ==
                        PackageManager.PERMISSION_GRANTED
                    )
                    {
                        Toast.makeText(this, R.string.string_notification_enabled, Toast.LENGTH_SHORT).show()
                    }
                    else {
                        requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    }
                }
                else{
                    Toast.makeText(this, R.string.string_notification_enabled, Toast.LENGTH_SHORT).show()
                }
                spNotifications.edit().putBoolean("Notification", true).apply()
            }
            else {
                Toast.makeText(this, R.string.string_notification_disabled, Toast.LENGTH_SHORT)
                    .show()
                spNotifications.edit().putBoolean("Notification", false).apply()
            }
        }

        spLanguage = getSharedPreferences("Language", MODE_PRIVATE)
        spinner = findViewById<Spinner>(R.id.spinner)
        val listitems = listOf<String>(
            getString(R.string.string_spinner_select),
            "\uD83C\uDDEA\uD83C\uDDEC اللغة العربية",
            "English \uD83C\uDFC8")
        val arrayAdapter = ArrayAdapter(this, R.layout.spinner_item, listitems)
        arrayAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinner.adapter = arrayAdapter
        val savedLang = spLanguage.getString("Language", "en")
        spinner.setSelection(
            when (savedLang) {
                "ar" -> 1
                "en" -> 2
                else -> 0
            }
        )
//        spinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
//            override fun onItemSelected(parent: AdapterView<*>, view: View?, position: Int, id: Long) {
//                when (position) {
//                    0 -> {}
//                    1 -> setLocale("ar")
//                    2 -> setLocale("en")
//                }
//            }
//            override fun onNothingSelected(parent: AdapterView<*>) {}
//        }
    }

    private fun darkMode(switch: Switch) {
        dm = spDarkMode.getBoolean("DarkMode", false)
        if (dm) {
            switch.setChecked(true)
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
        }
        switch.setOnClickListener{
            dm = switch.isChecked
            spDarkMode.edit().putBoolean("DarkMode", dm).apply()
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