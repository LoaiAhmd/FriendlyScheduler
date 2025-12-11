package com.example.friendlyscheduler

import android.content.Intent
import android.content.res.ColorStateList
import android.os.Bundle
import android.widget.ImageButton
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import com.example.friendlyscheduler.fragments.FilterFragment
import com.example.friendlyscheduler.fragments.ReminderFragment

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {

        val sp = getSharedPreferences("DarkMode", MODE_PRIVATE)
        var darkmode : Boolean = sp.getBoolean("DarkMode", false)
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
        val btn_filter = findViewById<ImageButton>(R.id.id_btn_filter_fragment)
        val fab = findViewById<ImageButton>(R.id.fab)
        val btn_settings = findViewById<ImageButton>(R.id.id_settings)

        btn_settings.setOnClickListener {
            startActivity(Intent(this, Settings::class.java))
        }
        replaceFragment(ReminderFragment())
        btn_reminder.setOnClickListener {
            replaceFragment(ReminderFragment())
        }
        btn_filter.setOnClickListener {
            replaceFragment(FilterFragment() )
        }
        supportFragmentManager.registerFragmentLifecycleCallbacks(
            object : FragmentManager.FragmentLifecycleCallbacks() {
                override fun onFragmentResumed(fm: FragmentManager, f: Fragment) {
                    when (f) {
                        is ReminderFragment -> {
                            btn_reminder.setImageResource(R.drawable.reminder_full)
                            btn_filter.setImageResource(R.drawable.todo_empty)
                            fab.setImageResource(android.R.drawable.ic_input_add)
                        }
                        is FilterFragment -> {
                            btn_filter.setImageResource(R.drawable.todo_full)
                            btn_reminder.setImageResource(R.drawable.reminder_empty)
                            fab.setImageResource(R.drawable.backup_sync)
                        }
                    }
                }
            }, true
        )
        fab.setOnClickListener {
            val currentFragment = supportFragmentManager.findFragmentById(R.id.fragmentContainerView)
            when(currentFragment){
                is ReminderFragment -> {
                    currentFragment.onClickFAB(false, null)
                }
                is FilterFragment -> {
                    currentFragment.onFabClick()
                }
            }
        }
    }

    private fun replaceFragment(fragment: Fragment) {
        val fragmentManager = supportFragmentManager
        val fragmentTransaction = fragmentManager.beginTransaction()
        fragmentTransaction.replace(R.id.fragmentContainerView, fragment)
        fragmentTransaction.commit()
    }
}
