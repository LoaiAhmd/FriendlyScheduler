package com.example.friendreminder

import android.content.SharedPreferences
import android.os.Bundle
import android.widget.CheckBox
import android.widget.LinearLayout
import android.widget.Switch
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate

class ToDoActivity : AppCompatActivity() {

    lateinit var prefs: SharedPreferences

    override fun onCreate(savedInstanceState: Bundle?) {
        prefs = getSharedPreferences("SETTINGS", MODE_PRIVATE)
        applySettings()

        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_todo)

        val title = intent.getStringExtra("title") ?: "To Do"
        findViewById<android.widget.TextView>(R.id.todoTitle).text = title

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

        val container = findViewById<LinearLayout>(R.id.todoContainer)

        findViewById<android.widget.ImageButton>(R.id.btnAddTodo).setOnClickListener {
            val cb = CheckBox(this)
            cb.text = "$title Task"
            cb.textSize = 20f
            container.addView(cb)
        }
    }

    fun applySettings() {
        if (prefs.getBoolean("dark", false)) {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
        } else {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
        }
    }
}
