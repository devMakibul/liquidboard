package org.futo.inputmethod.latin.uix.actions

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.core.graphics.drawable.toBitmap
import org.futo.inputmethod.latin.R
import org.futo.inputmethod.latin.uix.Action

internal data class PasswordManagerAppInfo(
    val packageName: String,
    val label: String,
    val iconBitmap: ImageBitmap,
    val launchIntent: Intent
)

internal fun resolvePasswordManagerApp(context: Context, iconPx: Int = 96): PasswordManagerAppInfo? {
    val resolver = context.contentResolver
    val candidates = buildList {
        listOf("autofill_service", "credential_service_primary", "credential_service").forEach { key ->
            val raw = try { Settings.Secure.getString(resolver, key) } catch (_: Exception) { null }
            if (!raw.isNullOrBlank()) {
                raw.split(':').forEach { part ->
                    val trimmed = part.trim()
                    if (trimmed.isNotEmpty()) {
                        val pkg = ComponentName.unflattenFromString(trimmed)?.packageName
                            ?: trimmed.substringBefore('/')
                        if (pkg.isNotEmpty() && pkg != context.packageName && pkg != "android" && !contains(pkg)) {
                            add(pkg)
                        }
                    }
                }
            }
        }
    }

    val pm = context.packageManager
    for (pkg in candidates) {
        val launch = pm.getLaunchIntentForPackage(pkg)?.apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        } ?: continue
        return try {
            val appInfo = pm.getApplicationInfo(pkg, 0)
            val label = pm.getApplicationLabel(appInfo).toString().ifBlank { pkg }
            val bitmap = pm.getApplicationIcon(appInfo).toBitmap(width = iconPx, height = iconPx).asImageBitmap()
            PasswordManagerAppInfo(
                packageName = pkg,
                label = label,
                iconBitmap = bitmap,
                launchIntent = launch
            )
        } catch (_: Exception) {
            null
        } ?: continue
    }
    return null
}

val PasswordManagerAction = Action(
    icon = R.drawable.sf_key,
    name = R.string.action_password_manager_title,
    simplePressImpl = { manager, _ ->
        val context = manager.getContext()
        val appInfo = resolvePasswordManagerApp(context)
        manager.closeActionWindow()
        if (appInfo != null) {
            try {
                context.startActivity(appInfo.launchIntent)
            } catch (_: Exception) { }
        } else {
            val fallbackIntent = try {
                Intent(Settings.ACTION_REQUEST_SET_AUTOFILL_SERVICE).apply {
                    data = Uri.parse("package:${context.packageName}")
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
            } catch (_: Exception) {
                Intent(Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            try {
                context.startActivity(fallbackIntent)
            } catch (_: Exception) {
                try {
                    context.startActivity(Intent(Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                } catch (_: Exception) { }
            }
        }
    },
    windowImpl = null,
)

