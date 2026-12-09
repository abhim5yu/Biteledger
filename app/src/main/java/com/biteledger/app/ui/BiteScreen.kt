package com.biteledger.app.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.biteledger.app.ui.screens.FriendScreen
import com.biteledger.app.ui.screens.HomeScreen

@Composable
fun BiteScreen(vm: BiteViewModel, theme: String, onTheme: (String) -> Unit) {
    var selected by rememberSaveable { mutableStateOf<Long?>(null) }
    var showSettings by rememberSaveable { mutableStateOf(false) }
    val friends by vm.friends.collectAsStateWithLifecycle()
    val total by vm.totalOwed.collectAsStateWithLifecycle()
    val current = friends.firstOrNull { it.friend.id == selected }

    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        if (current == null) {
            HomeScreen(
                friends = friends,
                total = total,
                onAdd = vm::addFriend,
                onQuick = vm::addFood,
                onOpen = { selected = it },
                onSettings = { showSettings = true }
            )
        } else {
            FriendScreen(
                row = current,
                vm = vm,
                onBack = { selected = null },
                onRemoved = { selected = null }
            )
        }
    }

    if (showSettings) {
        SettingsDialog(theme, onTheme) { showSettings = false }
    }
}

@Composable
fun SettingsDialog(theme: String, onTheme: (String) -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = { TextButton(onClick = onDismiss) { Text("Close") } },
        title = { Text("Settings") },
        text = {
            Column {
                Text("Theme", style = MaterialTheme.typography.titleSmall)
                listOf("system", "light", "dark").forEach { mode ->
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .clickable { onTheme(mode) }
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(selected = theme == mode, onClick = null)
                        Spacer(Modifier.width(8.dp))
                        Text(mode.replaceFirstChar { it.uppercase() })
                    }
                }
            }
        }
    )
}
