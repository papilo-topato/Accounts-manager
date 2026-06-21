package com.example.accounts_manager

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.example.accounts_manager.ui.AccountsNavHost
import com.example.accounts_manager.ui.theme.Accounts_ManagerTheme
import com.example.accounts_manager.util.ThemePreferences

class MainActivity : ComponentActivity() {
    private lateinit var themePreferences: ThemePreferences

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        themePreferences = ThemePreferences(this)
        enableEdgeToEdge()
        setContent {
            var isDarkTheme by remember { mutableStateOf(themePreferences.isDarkMode) }

            Accounts_ManagerTheme(darkTheme = isDarkTheme) {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    AccountsNavHost(
                        isDarkTheme = isDarkTheme,
                        onThemeToggle = {
                            val newMode = !isDarkTheme
                            themePreferences.isDarkMode = newMode
                            isDarkTheme = newMode
                        },
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}