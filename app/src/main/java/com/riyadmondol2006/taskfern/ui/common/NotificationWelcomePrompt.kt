package com.riyadmondol2006.taskfern.ui.common

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import com.riyadmondol2006.taskfern.R
import androidx.compose.ui.res.stringResource

/** Explain notification value on first open; Android still requires the user to grant runtime permission. */
@Composable
fun NotificationWelcomePrompt() {
    val context = LocalContext.current
    var visible by remember { mutableStateOf(false) }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }

    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val prefs = context.getSharedPreferences("ritmo_onboarding", android.content.Context.MODE_PRIVATE)
            val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
            if (!granted && !prefs.getBoolean("notification_prompt_seen", false)) {
                prefs.edit().putBoolean("notification_prompt_seen", true).apply()
                visible = true
            }
        }
    }

    if (visible) {
        AlertDialog(
            onDismissRequest = { visible = false },
            title = { Text(stringResource(R.string.notification_intro_title)) },
            text = { Text(stringResource(R.string.notification_intro_body)) },
            confirmButton = {
                Button(onClick = {
                    visible = false
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
                }) { Text(stringResource(R.string.notification_intro_enable)) }
            },
            dismissButton = {
                TextButton(onClick = { visible = false }) { Text(stringResource(R.string.notification_intro_later)) }
            },
        )
    }
}
