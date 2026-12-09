package app.globalbangla.panchang.system

import android.Manifest
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import app.globalbangla.panchang.data.Prefs

fun Context.findActivity(): ComponentActivity? {
    var c: Context = this
    while (c is ContextWrapper) {
        if (c is ComponentActivity) return c
        c = c.baseContext
    }
    return null
}

fun openAppSettings(ctx: Context) {
    try {
        val i = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", ctx.packageName, null))
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        ctx.startActivity(i)
    } catch (e: Exception) {
        // Nothing else to do; Settings app unavailable.
    }
}

class PermState(
    val read: Boolean,
    val write: Boolean,
    /** The user chose "Don't ask again" (or the system will no longer show the dialog). */
    val blocked: Boolean,
    val request: () -> Unit
) {
    val granted: Boolean get() = read && write
}

/** Live READ_CALENDAR / WRITE_CALENDAR state; refreshes whenever the app resumes (e.g. back from system Settings). */
@Composable
fun rememberCalendarPermission(): PermState {
    val ctx = LocalContext.current
    val activity = ctx.findActivity()
    val prefs = remember { Prefs(ctx) }
    var tick by remember { mutableIntStateOf(0) }

    DisposableEffect(activity) {
        val obs = LifecycleEventObserver { _, ev -> if (ev == Lifecycle.Event.ON_RESUME) tick++ }
        activity?.lifecycle?.addObserver(obs)
        onDispose { activity?.lifecycle?.removeObserver(obs) }
    }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { tick++ }

    val t = tick
    val read = ContextCompat.checkSelfPermission(ctx, Manifest.permission.READ_CALENDAR) == PackageManager.PERMISSION_GRANTED
    val write = ContextCompat.checkSelfPermission(ctx, Manifest.permission.WRITE_CALENDAR) == PackageManager.PERMISSION_GRANTED
    val rationale = activity?.let {
        it.shouldShowRequestPermissionRationale(Manifest.permission.READ_CALENDAR) ||
            it.shouldShowRequestPermissionRationale(Manifest.permission.WRITE_CALENDAR)
    } ?: false
    val blocked = !(read && write) && prefs.calAsked && !rationale && t >= 0

    return PermState(read, write, blocked) {
        if (blocked) {
            openAppSettings(ctx)
        } else {
            prefs.calAsked = true
            launcher.launch(arrayOf(Manifest.permission.READ_CALENDAR, Manifest.permission.WRITE_CALENDAR))
        }
    }
}

class NotifPermState(val granted: Boolean, val blocked: Boolean, val request: () -> Unit)

@Composable
fun rememberNotificationPermission(): NotifPermState {
    val ctx = LocalContext.current
    val activity = ctx.findActivity()
    val prefs = remember { Prefs(ctx) }
    var tick by remember { mutableIntStateOf(0) }

    DisposableEffect(activity) {
        val obs = LifecycleEventObserver { _, ev -> if (ev == Lifecycle.Event.ON_RESUME) tick++ }
        activity?.lifecycle?.addObserver(obs)
        onDispose { activity?.lifecycle?.removeObserver(obs) }
    }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { tick++ }

    val t = tick
    if (Build.VERSION.SDK_INT < 33) {
        return NotifPermState(true, false) {}
    }
    val granted = ContextCompat.checkSelfPermission(ctx, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
    val rationale = activity?.shouldShowRequestPermissionRationale(Manifest.permission.POST_NOTIFICATIONS) ?: false
    val blocked = !granted && prefs.notifAsked && !rationale && t >= 0
    return NotifPermState(granted, blocked) {
        if (blocked) {
            openAppSettings(ctx)
        } else {
            prefs.notifAsked = true
            launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }
}
