package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.core.theme.PaperTheme
import com.example.data.local.UserPreferences
import com.example.ui.navigation.PaperApp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val container = (application as PaperPrepApplication).container

        setContent {
            val preferences by container.preferencesManager.preferences
                .collectAsStateWithLifecycle(initialValue = UserPreferences())

            PaperTheme(themeMode = preferences.themeMode) {
                PaperApp(
                    container = container,
                    preferences = preferences
                )
            }
        }
    }
}
