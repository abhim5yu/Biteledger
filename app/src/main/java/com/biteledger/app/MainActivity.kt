package com.biteledger.app

import android.content.Context
import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.core.view.WindowCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.biteledger.app.data.BiteDatabase
import com.biteledger.app.ui.BiteScreen
import com.biteledger.app.ui.BiteViewModel
import com.biteledger.app.ui.theme.BiteTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val prefs = getSharedPreferences("biteledger", Context.MODE_PRIVATE)
        setContent {
            var theme by remember { mutableStateOf(prefs.getString("theme", "system") ?: "system") }
            val dao = remember { BiteDatabase.get(applicationContext).dao() }
            val vm: BiteViewModel = viewModel(factory = BiteViewModel.factory(dao))
            val dark = when (theme) {
                "dark" -> true
                "light" -> false
                else -> isSystemInDarkTheme()
            }

            // Edge-to-edge system bars that follow the in-app theme (not just the OS theme):
            // light mode -> dark status bar icons, dark mode -> light status bar icons.
            DisposableEffect(dark) {
                val barStyle = if (dark) {
                    SystemBarStyle.dark(AndroidColor.TRANSPARENT)
                } else {
                    SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
                }
                enableEdgeToEdge(statusBarStyle = barStyle, navigationBarStyle = barStyle)
                WindowCompat.getInsetsController(window, window.decorView).apply {
                    isAppearanceLightStatusBars = !dark
                    isAppearanceLightNavigationBars = !dark
                }
                onDispose { }
            }

            BiteTheme(dark = dark, dynamicColor = false) {
                BiteScreen(vm, theme) { choice ->
                    theme = choice
                    prefs.edit().putString("theme", choice).apply()
                }
            }
        }
    }
}
