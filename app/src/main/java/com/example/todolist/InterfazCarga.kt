package com.example.todolist

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class InterfazCarga : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        // 📌 Aplicar el tema guardado de forma síncrona ANTES de setContentView para evitar parpadeos
        val syncPrefs = getSharedPreferences("user_settings_sync", Context.MODE_PRIVATE)
        val isDark = syncPrefs.getBoolean("dark_mode", false)
        val targetMode = if (isDark) AppCompatDelegate.MODE_NIGHT_YES else AppCompatDelegate.MODE_NIGHT_NO
        if (AppCompatDelegate.getDefaultNightMode() != targetMode) {
            AppCompatDelegate.setDefaultNightMode(targetMode)
        }

        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_interfaz_carga)

        val settingsDataStore = SettingsDataStore(this)
        lifecycleScope.launch {
            val langCode = settingsDataStore.languageFlow.first()

            val currentLocales = AppCompatDelegate.getApplicationLocales()
            if (currentLocales.toLanguageTags() != langCode && langCode.isNotEmpty()) {
                val appLocale = LocaleListCompat.forLanguageTags(langCode)
                AppCompatDelegate.setApplicationLocales(appLocale)
            }
        }

        Handler(Looper.getMainLooper()).postDelayed({
            val intent = Intent(this, InterfazLogin::class.java)
            startActivity(intent)
            finish()
        }, 3000)
    }
}