package com.biteledger.app

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
            BiteTheme(dark = dark, dynamicColor = true) {
                BiteScreen(vm, theme) { choice ->
                    theme = choice
                    prefs.edit().putString("theme", choice).apply()
                }
            }
        }
    }
}
