package app.globalbangla.panchang.system

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.work.CoroutineWorker
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import app.globalbangla.panchang.MainActivity
import app.globalbangla.panchang.R
import app.globalbangla.panchang.data.AppDb
import app.globalbangla.panchang.data.CalcSettings
import app.globalbangla.panchang.data.Prefs
import app.globalbangla.panchang.data.ReminderLog
import app.globalbangla.panchang.data.Repo
import app.globalbangla.panchang.engine.BengaliCal
import app.globalbangla.panchang.engine.FestivalDb
import app.globalbangla.panchang.engine.Kind
import app.globalbangla.panchang.i18n.Names
import app.globalbangla.panchang.i18n.Strings
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.concurrent.TimeUnit

object Notifier {
    const val CHANNEL = "reminders"
    private const val WORK_NAME = "gbp_daily_reminders"

    fun ensureChannel(ctx: Context) {
        if (Build.VERSION.SDK_INT >= 26) {
            val nm = ctx.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            if (nm.getNotificationChannel(CHANNEL) == null) {
                val ch = NotificationChannel(CHANNEL, Strings.get(Prefs(ctx).lang.ifEmpty { "en" }, "notif_channel"), NotificationManager.IMPORTANCE_DEFAULT)
                nm.createNotificationChannel(ch)
            }
        }
    }

    fun canPost(ctx: Context): Boolean {
        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(ctx, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) return false
        return NotificationManagerCompat.from(ctx).areNotificationsEnabled()
    }

    /** (Re)schedules the next daily check at the user's chosen hour. [replace] = true when settings changed. */
    fun schedule(ctx: Context, replace: Boolean, fromWorker: Boolean = false) {
        val prefs = Prefs(ctx)
        val wm = WorkManager.getInstance(ctx.applicationContext)
        if (prefs.notifGroups.isEmpty()) {
            wm.cancelUniqueWork(WORK_NAME)
            return
        }
        val now = LocalDateTime.now()
        var next = now.toLocalDate().atTime(prefs.notifHour, 0)
        if (!next.isAfter(now)) next = next.plusDays(1)
        val delay = Duration.between(now, next).toMillis()
        val req = OneTimeWorkRequestBuilder<ReminderWorker>().setInitialDelay(delay, TimeUnit.MILLISECONDS).build()
        val policy = when {
            fromWorker -> ExistingWorkPolicy.APPEND_OR_REPLACE
            replace -> ExistingWorkPolicy.REPLACE
            else -> ExistingWorkPolicy.KEEP
        }
        wm.enqueueUniqueWork(WORK_NAME, policy, req)
    }

    fun cancel(ctx: Context) {
        WorkManager.getInstance(ctx.applicationContext).cancelUniqueWork(WORK_NAME)
    }
}

class ReminderWorker(ctx: Context, params: WorkerParameters) : CoroutineWorker(ctx, params) {
    override suspend fun doWork(): Result {
        val ctx = applicationContext
        try {
            val prefs = Prefs(ctx)
            val groups = prefs.notifGroups
            if (groups.isEmpty()) return Result.success()
            if (Notifier.canPost(ctx)) {
                Notifier.ensureChannel(ctx)
                val settings = CalcSettings(prefs.placeKey, prefs.ayanamsa, prefs.bengaliMode)
                val repo = Repo(ctx)
                val log = AppDb.get(ctx).reminders()
                val today = LocalDate.now().toEpochDay()
                val offset = prefs.notifOffset
                val lang = Strings.effective(prefs.lang)
                val target = today + offset
                val year = LocalDate.ofEpochDay(target).year
                val events = repo.yearEvents(year, settings).filter { it.epochDay == target && it.kind != Kind.PRADOSH }
                for (e in events) {
                    val group = FestivalDb.groupOf(e)
                    if (group !in groups) continue
                    if (log.count(e.key, e.epochDay) > 0) continue
                    val name = Names.eventName(e, lang)
                    val bd = BengaliCal.forDay(e.epochDay, settings.bengaliMode, settings.ayanamsa)
                    val dateText = Names.weekday(e.epochDay, lang) + ", " + LocalDate.ofEpochDay(e.epochDay).toString() +
                        " (" + bd.day + " " + Names.bengaliMonth(bd.month, lang) + " " + bd.year + ")"
                    val when_ = when (offset) {
                        0 -> Strings.get(lang, "notif_today")
                        1 -> Strings.get(lang, "notif_tomorrow")
                        else -> Strings.get(lang, "notif_in_days").replace("{n}", offset.toString())
                    }
                    post(ctx, (e.key.hashCode() xor e.epochDay.toInt()), name, "$when_ - $dateText")
                    log.insert(ReminderLog(e.key, e.epochDay, System.currentTimeMillis()))
                }
                log.prune(System.currentTimeMillis() - 400L * 86400000L)
            }
        } catch (e: Exception) {
            // Never crash the worker; the next run is still scheduled below.
        }
        Notifier.schedule(ctx, replace = false, fromWorker = true)
        return Result.success()
    }

    private fun post(ctx: Context, id: Int, title: String, text: String) {
        val intent = Intent(ctx, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP)
        val pi = PendingIntent.getActivity(ctx, 0, intent, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
        val n = NotificationCompat.Builder(ctx, Notifier.CHANNEL)
            .setSmallIcon(R.drawable.ic_stat_notify)
            .setContentTitle(title)
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setContentIntent(pi)
            .setAutoCancel(true)
            .build()
        try {
            NotificationManagerCompat.from(ctx).notify(id, n)
        } catch (e: SecurityException) {
            // Permission revoked between check and post.
        }
    }
}
