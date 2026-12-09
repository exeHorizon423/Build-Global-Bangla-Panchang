package app.globalbangla.panchang.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Index
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase

/** Cached result of the on-device Panchang engine for one year + settings combination (groupKey). */
@Entity(tableName = "events", indices = [Index("groupKey")])
data class EventEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val groupKey: String,
    val eventKey: String,
    val kind: String,
    val epochDay: Long,
    val tithi: Int,
    val lunarMonth: Int,
    val startJd: Double,
    val endJd: Double
)

/** Prevents the same reminder from being shown twice. */
@Entity(tableName = "reminder_log", primaryKeys = ["eventKey", "epochDay"])
data class ReminderLog(
    val eventKey: String,
    val epochDay: Long,
    val sentAt: Long
)

@Dao
interface EventDao {
    @Query("SELECT * FROM events WHERE groupKey = :g ORDER BY epochDay")
    suspend fun byGroup(g: String): List<EventEntity>

    @Insert
    suspend fun insertAll(list: List<EventEntity>)

    @Query("DELETE FROM events WHERE groupKey NOT LIKE :prefix")
    suspend fun deleteOtherVersions(prefix: String)

    @Query("SELECT COUNT(*) FROM events")
    suspend fun count(): Int

    @Query("DELETE FROM events")
    suspend fun clear()
}

@Dao
interface ReminderDao {
    @Query("SELECT COUNT(*) FROM reminder_log WHERE eventKey = :k AND epochDay = :d")
    suspend fun count(k: String, d: Long): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(r: ReminderLog)

    @Query("DELETE FROM reminder_log WHERE sentAt < :before")
    suspend fun prune(before: Long)
}

@Database(entities = [EventEntity::class, ReminderLog::class], version = 1, exportSchema = false)
abstract class AppDb : RoomDatabase() {
    abstract fun events(): EventDao
    abstract fun reminders(): ReminderDao

    companion object {
        @Volatile private var inst: AppDb? = null

        fun get(ctx: Context): AppDb = inst ?: synchronized(this) {
            inst ?: Room.databaseBuilder(ctx.applicationContext, AppDb::class.java, "gbp.db")
                .fallbackToDestructiveMigration()
                .build()
                .also { inst = it }
        }
    }
}
