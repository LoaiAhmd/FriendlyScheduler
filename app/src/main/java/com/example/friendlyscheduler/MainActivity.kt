package com.example.friendreminder

import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.widget.Switch
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate

class MainActivity : AppCompatActivity() {

    lateinit var prefs: SharedPreferences

    override fun onCreate(savedInstanceState: Bundle?) {
        prefs = getSharedPreferences("SETTINGS", MODE_PRIVATE)
        applySettings()

        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val dark = findViewById<Switch>(R.id.switchDark)
        val lang = findViewById<Switch>(R.id.switchLang)

        dark.isChecked = prefs.getBoolean("dark", false)
        lang.isChecked = prefs.getBoolean("arabic", false)

        dark.setOnCheckedChangeListener { _, b ->
            prefs.edit().putBoolean("dark", b).apply()
            AppCompatDelegate.setDefaultNightMode(
                if (b) AppCompatDelegate.MODE_NIGHT_YES else AppCompatDelegate.MODE_NIGHT_NO
            )
        }

        lang.setOnCheckedChangeListener { _, b ->
            prefs.edit().putBoolean("arabic", b).apply()
            recreate()
        }

        findViewById<android.widget.Button>(R.id.btnMedicine).setOnClickListener {
            go("Medicine")
        }
        findViewById<android.widget.Button>(R.id.btnMeeting).setOnClickListener {
            go("Meeting")
        }
        findViewById<android.widget.Button>(R.id.btnCourse).setOnClickListener {
            go("Course")
        }
        findViewById<android.widget.Button>(R.id.btnLessons).setOnClickListener {
            go("Lessons")
        }
    }

    fun go(title: String) {
        startActivity(Intent(this, ToDoActivity::class.java).putExtra("title", title))
    }

    fun applySettings() {
        if (prefs.getBoolean("dark", false)) {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
        } else {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
        }
    }
}
