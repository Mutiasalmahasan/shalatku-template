package com.example.shalatku.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "prayer_log", primaryKeys = ["prayerName", "date"])
data class PrayerLogEntry(
    val prayerName: String,
    val date: String,
    val isDone: Boolean
)

@Dao
interface PrayerLogDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entry: PrayerLogEntry)

    @Query("SELECT * FROM prayer_log WHERE date = :date")
    fun observeByDate(date: String): Flow<List<PrayerLogEntry>>

    @Query("DELETE FROM prayer_log WHERE date = :date")
    suspend fun clearDate(date: String)
}

@Database(entities = [PrayerLogEntry::class], version = 1, exportSchema = false)
abstract class SalatKuDatabase : RoomDatabase() {
    abstract fun prayerLogDao(): PrayerLogDao
}

object DatabaseProvider {
    @Volatile
    private var instance: SalatKuDatabase? = null

    fun getDatabase(context: Context): SalatKuDatabase =
        instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(
                context.applicationContext, SalatKuDatabase::class.java, "salatku-db"
            ).build().also { instance = it }
        }
}