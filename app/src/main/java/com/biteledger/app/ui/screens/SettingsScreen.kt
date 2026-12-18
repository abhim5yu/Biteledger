package com.biteledger.app.ui.screens

import android.app.DownloadManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.Settings
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.biteledger.app.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

private data class AppUpdate(
    val versionName: String,
    val versionCode: Int,
    val apkUrl: String
)

@Composable
fun SettingsScreen(
    theme: String,
    onTheme: (String) -> Unit,
    onBack: () -> Unit,
    onTransactions: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var checking by remember { mutableStateOf(false) }
    var downloading by remember { mutableStateOf(false) }
    var update by remember { mutableStateOf<AppUpdate?>(null) }
    var downloadUri by remember { mutableStateOf<Uri?>(null) }
    var downloadId by remember { mutableLongStateOf(-1L) }
    var message by remember { mutableStateOf("Check GitHub for the latest BiteLedger release.") }

    DisposableEffect(context, downloadId) {
        if (downloadId < 0L) {
            onDispose { }
        } else {
            val receiver = object : BroadcastReceiver() {
                override fun onReceive(ctx: Context?, intent: Intent?) {
                    val completedId = intent?.getLongExtra(DownloadManager.EXTRA_DOWNLOAD_ID, -1L)
                    if (completedId == downloadId) {
                        val manager = context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
                        val uri = manager.getUriForDownloadedFile(downloadId)
                        downloading = false
                        if (uri != null) {
                            downloadUri = uri
                            message = "Update downloaded. Tap Install update to continue."
                        } else {
                            message = "Download failed. Check your connection and try again."
                        }
                    }
                }
            }
            val filter = IntentFilter(DownloadManager.ACTION_DOWNLOAD_COMPLETE)
            if (Build.VERSION.SDK_INT >= 33) {
                context.registerReceiver(receiver, filter, Context.RECEIVER_EXPORTED)
            } else {
                @Suppress("DEPRECATION")
                context.registerReceiver(receiver, filter)
            }
            onDispose {
                try {
                    context.unregisterReceiver(receiver)
                } catch (_: IllegalArgumentException) {
                }
            }
        }
    }

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 22.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(22.dp)
    ) {
        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(onClick = onBack) {
                Icon(Icons.Filled.ArrowBack, contentDescription = null, tint = MaterialTheme.colorScheme.onBackground)
                Text("Back", color = MaterialTheme.colorScheme.onBackground)
            }
            Text(
                "Settings",
                modifier = Modifier.weight(1f),
                fontSize = 27.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.8).sp,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Appearance", fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("system", "light", "dark").forEach { mode ->
                    val selected = theme == mode
                    Surface(
                        onClick = { onTheme(mode) },
                        modifier = Modifier.weight(1f).height(50.dp),
                        shape = RoundedCornerShape(50),
                        color = if (selected) MaterialTheme.colorScheme.secondaryContainer
                        else MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        androidx.compose.foundation.layout.Box(
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                mode.replaceFirstChar { it.uppercase() },
                                color = if (selected) MaterialTheme.colorScheme.onSecondaryContainer
                                else MaterialTheme.colorScheme.onSurface,
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                                fontSize = 14.sp
                            )
                        }
                    }
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Money insights", fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Text("Search transactions from a bank statement you choose to import.", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            PrimaryAction(label = "Open transaction search", enabled = true, onClick = onTransactions)
        }

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("App updates", fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
            ) {
                Column(
                    Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("BiteLedger", fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                    Text(
                        "Installed version  ${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        message,
                        fontSize = 13.sp,
                        lineHeight = 19.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    if (update == null) {
                        PrimaryAction(
                            label = if (checking) "Checking…" else "Check for updates",
                            enabled = !checking
                        ) {
                            checking = true
                            message = "Checking the latest release…"
                            scope.launch {
                                val result = withContext(Dispatchers.IO) { fetchLatestUpdate() }
                                checking = false
                                if (result == null) {
                                    message = "Couldn't check for updates. Try again when you're online."
                                } else if (result.versionCode > BuildConfig.VERSION_CODE) {
                                    update = result
                                    message = "Version ${result.versionName} is available."
                                } else {
                                    message = "You're using the latest version."
                                }
                            }
                        }
                    } else if (downloadUri == null) {
                        PrimaryAction(
                            label = if (downloading) "Downloading…" else "Download update",
                            enabled = !downloading
                        ) {
                            val request = DownloadManager.Request(Uri.parse(update!!.apkUrl))
                                .setTitle("BiteLedger ${update!!.versionName}")
                                .setDescription("Downloading app update")
                                .setMimeType("application/vnd.android.package-archive")
                                .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                                .setAllowedOverMetered(true)
                                .setAllowedOverRoaming(false)
                                .setDestinationInExternalFilesDir(
                                    context,
                                    Environment.DIRECTORY_DOWNLOADS,
                                    "BiteLedger-update.apk"
                                )
                            val manager = context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
                            downloadUri = null
                            downloadId = manager.enqueue(request)
                            downloading = true
                            message = "Downloading version ${update!!.versionName}…"
                        }
                    } else {
                        PrimaryAction(label = "Install update", enabled = true) {
                            val installerAllowed = if (Build.VERSION.SDK_INT >= 26) {
                                context.packageManager.canRequestPackageInstalls()
                            } else true
                            if (!installerAllowed) {
                                message = "Allow BiteLedger to install app updates, then tap Install update again."
                                context.startActivity(
                                    Intent(
                                        Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                                        Uri.parse("package:${context.packageName}")
                                    ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                )
                            } else {
                                val installIntent = Intent(Intent.ACTION_VIEW).apply {
                                    setDataAndType(downloadUri, "application/vnd.android.package-archive")
                                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                }
                                context.startActivity(installIntent)
                            }
                        }
                    }
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("About", fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Text(
                "BiteLedger helps you keep track of shared food expenses.",
                fontSize = 13.sp,
                lineHeight = 19.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun PrimaryAction(
    label: String,
    enabled: Boolean,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(50),
        color = MaterialTheme.colorScheme.primary
    ) {
        Text(
            label,
            modifier = Modifier.padding(horizontal = 22.dp, vertical = 16.dp),
            color = MaterialTheme.colorScheme.onPrimary,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

private fun fetchLatestUpdate(): AppUpdate? {
    val connection = (URL("https://api.github.com/repos/abhim5yu/Biteledger/releases/latest")
        .openConnection() as HttpURLConnection)
    return try {
        connection.requestMethod = "GET"
        connection.connectTimeout = 12_000
        connection.readTimeout = 12_000
        connection.setRequestProperty("Accept", "application/vnd.github+json")
        connection.setRequestProperty("User-Agent", "BiteLedger-Android")
        if (connection.responseCode !in 200..299) return null
        val json = JSONObject(connection.inputStream.bufferedReader().use { it.readText() })
        val tag = json.optString("tag_name")
        val versionCode = tag.substringAfterLast('.').toIntOrNull() ?: return null
        val assets = json.optJSONArray("assets") ?: return null
        var apkUrl: String? = null
        for (index in 0 until assets.length()) {
            val asset = assets.getJSONObject(index)
            if (asset.optString("name").endsWith(".apk", ignoreCase = true)) {
                apkUrl = asset.optString("browser_download_url")
                break
            }
        }
        val url = apkUrl?.takeIf { it.startsWith("https://") } ?: return null
        AppUpdate(tag.removePrefix("v"), versionCode, url)
    } catch (_: Exception) {
        null
    } finally {
        connection.disconnect()
    }
}
