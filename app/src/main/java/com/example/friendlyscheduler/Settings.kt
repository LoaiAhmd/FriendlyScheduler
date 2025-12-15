package com.example.friendlyscheduler

import android.Manifest
import android.annotation.TargetApi
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.content.res.Resources
import android.os.Build
import android.os.Build.VERSION.SDK_INT
import android.os.Bundle
import android.preference.PreferenceManager
import android.view.MenuItem
import android.widget.RadioButton
import android.widget.RadioGroup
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


class Settings : BaseActivity() {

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
        val langGroup = findViewById<RadioGroup>(R.id.langGroup)
        val rbAr = findViewById<RadioButton>(R.id.rbAr)
        val rbEn = findViewById<RadioButton>(R.id.rbEn)

        when (LocaleHelper.getLanguage(this)) {
            "ar" -> rbAr.isChecked = true
            "en" -> rbEn.isChecked = true
        }

        langGroup.setOnCheckedChangeListener { _, checkedId ->
            when (checkedId) {
                R.id.rbAr -> {
                    LocaleHelper.setLocale(this, "ar")
                    startActivity(Intent(this, MainActivity::class.java))
                }
                R.id.rbEn -> {
                    LocaleHelper.setLocale(this, "en")
                    startActivity(Intent(this, MainActivity::class.java))
                }
            }
        }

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
            finish()
            return true
        }
        return super.onOptionsItemSelected(item)
    }
}

object LocaleHelper {
    private const val SELECTED_LANGUAGE = "Locale.Helper.Selected.Language"
    fun onAttach(context: Context): Context {
        val lang = getPersistedData(context, Locale.getDefault().getLanguage())
        return setLocale(context, lang)
    }

    fun onAttach(context: Context, defaultLanguage: String?): Context {
        val lang = getPersistedData(context, defaultLanguage)
        return setLocale(context, lang)
    }

    fun getLanguage(context: Context?): String? {
        return getPersistedData(context, Locale.getDefault().getLanguage())
    }

    fun setLocale(context: Context, language: String?): Context {
        persist(context, language)
        if (SDK_INT >= Build.VERSION_CODES.N) {
            return updateResources(context, language)
        }
        return updateResourcesLegacy(context, language)
    }

    private fun getPersistedData(context: Context?, defaultLanguage: String?): String? {
        val preferences = PreferenceManager.getDefaultSharedPreferences(context)
        return preferences.getString(SELECTED_LANGUAGE, defaultLanguage)
    }

    private fun persist(context: Context?, language: String?) {
        val preferences = PreferenceManager.getDefaultSharedPreferences(context)
        val editor = preferences.edit()
        editor.putString(SELECTED_LANGUAGE, language)
        editor.apply()
    }

    @TargetApi(Build.VERSION_CODES.N)
    private fun updateResources(context: Context, language: String?): Context {
        val locale: Locale = Locale(language)
        Locale.setDefault(locale)
        val configuration: Configuration = context.getResources().getConfiguration()
        configuration.setLocale(locale)
        configuration.setLayoutDirection(locale)
        return context.createConfigurationContext(configuration)
    }

    @Suppress("deprecation")
    private fun updateResourcesLegacy(context: Context, language: String?): Context {
        val locale: Locale = Locale(language)
        Locale.setDefault(locale)
        val resources: Resources = context.getResources()
        val configuration: Configuration = resources.getConfiguration()
        configuration.locale = locale
        if (SDK_INT >= Build.VERSION_CODES.JELLY_BEAN_MR1) {
            configuration.setLayoutDirection(locale)
        }
        resources.updateConfiguration(configuration, resources.getDisplayMetrics())
        return context
    }
}