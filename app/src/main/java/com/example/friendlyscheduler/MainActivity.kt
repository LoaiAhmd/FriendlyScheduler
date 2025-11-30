package com.example.friendlyscheduler

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.ImageButton
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.Fragment

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {

        val sp = getSharedPreferences("DarkMode", MODE_PRIVATE)
        var darkmode : Boolean = sp.getBoolean("dark", false)
        if(darkmode)
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
        else
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)

        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val btn_reminder = findViewById<ImageButton>(R.id.id_btn_reminder_fragment)
        val btn_todo = findViewById<ImageButton>(R.id.id_btn_todo_fragment)
        val btn_settings = findViewById<ImageButton>(R.id.id_settings)

        replaceFragment(ReminderFragment())

        btn_reminder.setOnClickListener {
            replaceFragment(ReminderFragment())
        }
        btn_todo.setOnClickListener {
            replaceFragment(TodoFragment())
        }
        btn_settings.setOnClickListener {
            startActivity(Intent(this, Settings::class.java))
        }
    }

    private fun replaceFragment(fragment: Fragment) {
        val fragmentManager = supportFragmentManager
        val fragmentTransaction = fragmentManager.beginTransaction()
        fragmentTransaction.replace(R.id.fragmentContainerView, fragment)
        fragmentTransaction.commit()
    }
}
