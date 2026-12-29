package com.biteledger.app.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.Crossfade
import androidx.compose.ui.Alignment
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.biteledger.app.payment.PaymentMatchBus
import com.biteledger.app.ui.screens.AppBottomNavigation
import com.biteledger.app.ui.screens.FriendScreen
import com.biteledger.app.ui.screens.HistoryScreen
import com.biteledger.app.ui.screens.HomeScreen
import com.biteledger.app.ui.screens.PeopleScreen
import com.biteledger.app.ui.screens.SettingsScreen
import kotlinx.coroutines.launch

@Composable
fun BiteScreen(vm: BiteViewModel, theme: String, onTheme: (String) -> Unit) {
    var selected by rememberSaveable { mutableStateOf<Long?>(null) }
    var tab by rememberSaveable { mutableStateOf("Home") }
    val friends by vm.friends.collectAsStateWithLifecycle()
    val total by vm.totalOwed.collectAsStateWithLifecycle()
    val entries by vm.allEntries.collectAsStateWithLifecycle()
    val paymentMatches by PaymentMatchBus.matches.collectAsStateWithLifecycle()
    val current = friends.firstOrNull { it.friend.id == selected }

    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    BackHandler(enabled = selected != null || tab != "Home") {
        if (selected != null) selected = null else tab = "Home"
    }

    LaunchedEffect(paymentMatches.firstOrNull()?.id) {
        paymentMatches.firstOrNull()?.let { payment ->
            snackbar.showSnackbar("Google Pay: ₹${payment.amount.toPlainString()} received from ${payment.payer}")
        }
    }

    LaunchedEffect(vm) {
        vm.events.collect { ev ->
            scope.launch {
                val result = snackbar.showSnackbar(
                    message = ev.message,
                    actionLabel = "Undo",
                    duration = SnackbarDuration.Short
                )
                if (result == SnackbarResult.ActionPerformed) vm.undo(ev.entryId)
            }
        }
    }

    // Home and Person details apply the status-bar inset themselves. The other tabs get it here.
    val showingFriend = selected != null && current != null
    val screenOwnsTopInset = showingFriend || (tab != "Settings" && tab != "People" && tab != "History")

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        // Insets are applied per screen; otherwise the status bar padding is applied twice.
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            if (selected == null) {
                AppBottomNavigation(
                    selected = tab,
                    onHome = { tab = "Home" },
                    onPeople = { tab = "People" },
                    onSettings = { tab = "Settings" }
                )
            }
        }
    ) { innerPadding ->
        Box(
            Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .then(if (screenOwnsTopInset) Modifier else Modifier.statusBarsPadding())
        ) {
            Crossfade(
                targetState = if (showingFriend) "Friend:${selected}" else tab,
                label = "screen-transition"
            ) { destination ->
                when {
                    destination.startsWith("Friend:") -> {
                        val friendId = destination.substringAfter("Friend:").toLongOrNull()
                        val friend = friends.firstOrNull { it.friend.id == friendId }
                        if (friend != null) {
                            FriendScreen(
                                row = friend,
                                vm = vm,
                                onBack = { selected = null },
                                onRemoved = { selected = null },
                                onHistory = { selected = null; tab = "History" }
                            )
                        }
                    }
                    destination == "Settings" -> SettingsScreen(
                        theme = theme,
                        onTheme = onTheme,
                        onBack = { tab = "Home" }
                    )
                    destination == "People" -> PeopleScreen(
                        friends = friends,
                        onOpen = { selected = it },
                        onHome = { tab = "Home" },
                        onSettings = { tab = "Settings" }
                    )
                    destination == "History" -> HistoryScreen(
                        entries = entries,
                        friends = friends,
                        onHome = { tab = "Home" },
                        onPeople = { tab = "People" },
                        onSettings = { tab = "Settings" }
                    )
                    else -> HomeScreen(
                        friends = friends,
                        entries = entries,
                        total = total,
                        onAdd = { name, secondaryName -> vm.addFriend(name, secondaryName) },
                        onQuick = { id -> vm.toggleDailyFood(id) },
                        onOpen = { selected = it },
                        onPeople = { tab = "People" },
                        onHistory = { tab = "History" },
                        onSettings = { tab = "Settings" }
                    )
                }
            }
            SnackbarHost(
                hostState = snackbar,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .then(if (selected != null) Modifier.navigationBarsPadding() else Modifier)
                    .padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = if (selected == null) 88.dp else 16.dp)
            )
        }
    }
}
