package app.globalbangla.panchang.system

import android.Manifest
import android.content.ContentUris
import android.content.ContentValues
import android.content.Context
import android.content.pm.PackageManager
import android.provider.CalendarContract
import androidx.core.content.ContextCompat
import java.time.LocalDate
import java.time.ZoneId

/**
 * Bridge to the phone's native Calendar Provider. Every call re-checks the real Android permission state and
 * degrades to an empty / false result when permission is missing. The app's own calendar never depends on it.
 */
object DeviceCalendar {
    class Cal(val id: Long, val name: String, val account: String, val writable: Boolean)
    class DevEvent(val title: String, val allDay: Boolean, val begin: Long, val end: Long)

    fun canRead(ctx: Context): Boolean =
        ContextCompat.checkSelfPermission(ctx, Manifest.permission.READ_CALENDAR) == PackageManager.PERMISSION_GRANTED

    fun canWrite(ctx: Context): Boolean =
        ContextCompat.checkSelfPermission(ctx, Manifest.permission.WRITE_CALENDAR) == PackageManager.PERMISSION_GRANTED

    fun listCalendars(ctx: Context): List<Cal> {
        if (!canRead(ctx)) return emptyList()
        val out = ArrayList<Cal>()
        try {
            val proj = arrayOf(
                CalendarContract.Calendars._ID,
                CalendarContract.Calendars.CALENDAR_DISPLAY_NAME,
                CalendarContract.Calendars.ACCOUNT_NAME,
                CalendarContract.Calendars.CALENDAR_ACCESS_LEVEL
            )
            ctx.contentResolver.query(CalendarContract.Calendars.CONTENT_URI, proj, null, null, null)?.use { c ->
                while (c.moveToNext()) {
                    val level = c.getInt(3)
                    out.add(Cal(c.getLong(0), c.getString(1) ?: "", c.getString(2) ?: "", level >= CalendarContract.Calendars.CAL_ACCESS_CONTRIBUTOR))
                }
            }
        } catch (e: Exception) {
            return emptyList()
        }
        return out
    }

    fun eventsOnDay(ctx: Context, epochDay: Long): List<DevEvent> {
        if (!canRead(ctx)) return emptyList()
        val out = ArrayList<DevEvent>()
        try {
            val zone = ZoneId.systemDefault()
            val d = LocalDate.ofEpochDay(epochDay)
            val start = d.atStartOfDay(zone).toInstant().toEpochMilli()
            val end = d.plusDays(1).atStartOfDay(zone).toInstant().toEpochMilli()
            val builder = CalendarContract.Instances.CONTENT_URI.buildUpon()
            ContentUris.appendId(builder, start)
            ContentUris.appendId(builder, end)
            val proj = arrayOf(
                CalendarContract.Instances.TITLE, CalendarContract.Instances.ALL_DAY,
                CalendarContract.Instances.BEGIN, CalendarContract.Instances.END
            )
            ctx.contentResolver.query(builder.build(), proj, null, null, CalendarContract.Instances.BEGIN + " ASC")?.use { c ->
                while (c.moveToNext()) {
                    val allDay = c.getInt(1) == 1
                    val b = c.getLong(2)
                    // All-day events are stored in UTC; keep only those whose UTC date is this day.
                    if (allDay && Math.floorDiv(b, 86400000L) != epochDay) continue
                    out.add(DevEvent(c.getString(0) ?: "", allDay, b, c.getLong(3)))
                }
            }
        } catch (e: Exception) {
            return emptyList()
        }
        return out
    }

    private fun exists(ctx: Context, calId: Long, title: String, epochDay: Long): Boolean {
        try {
            val sel = "${CalendarContract.Events.CALENDAR_ID} = ? AND ${CalendarContract.Events.TITLE} = ? AND ${CalendarContract.Events.DTSTART} = ? AND ${CalendarContract.Events.DELETED} = 0"
            val args = arrayOf(calId.toString(), title, (epochDay * 86400000L).toString())
            ctx.contentResolver.query(CalendarContract.Events.CONTENT_URI, arrayOf(CalendarContract.Events._ID), sel, args, null)?.use { c ->
                return c.count > 0
            }
        } catch (e: Exception) {
            return false
        }
        return false
    }

    /** Returns 1 = added, 0 = already present, -1 = failed / no permission. */
    fun addAllDayEvent(ctx: Context, calId: Long, title: String, description: String, epochDay: Long): Int {
        if (!canWrite(ctx) || !canRead(ctx)) return -1
        if (exists(ctx, calId, title, epochDay)) return 0
        return try {
            val v = ContentValues().apply {
                put(CalendarContract.Events.CALENDAR_ID, calId)
                put(CalendarContract.Events.TITLE, title)
                put(CalendarContract.Events.DESCRIPTION, description)
                put(CalendarContract.Events.DTSTART, epochDay * 86400000L)
                put(CalendarContract.Events.DTEND, (epochDay + 1) * 86400000L)
                put(CalendarContract.Events.ALL_DAY, 1)
                put(CalendarContract.Events.EVENT_TIMEZONE, "UTC")
            }
            if (ctx.contentResolver.insert(CalendarContract.Events.CONTENT_URI, v) != null) 1 else -1
        } catch (e: Exception) {
            -1
        }
    }
}
