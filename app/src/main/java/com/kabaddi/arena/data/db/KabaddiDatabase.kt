package com.kabaddi.arena.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import com.kabaddi.arena.data.model.EventType
import com.kabaddi.arena.data.model.Match
import com.kabaddi.arena.data.model.MatchEvent

class Converters {
    @TypeConverter
    fun fromEventType(value: EventType): String = value.name

    @TypeConverter
    fun toEventType(value: String): EventType = EventType.valueOf(value)
}

@Database(
    entities = [Match::class, MatchEvent::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class KabaddiDatabase : RoomDatabase() {
    abstract fun matchDao(): MatchDao
    abstract fun eventDao(): EventDao

    companion object {
        @Volatile
        private var INSTANCE: KabaddiDatabase? = null

        fun getDatabase(context: Context): KabaddiDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    KabaddiDatabase::class.java,
                    "kabaddi_arena_db"
                ).fallbackToDestructiveMigration().build()
                INSTANCE = instance
                instance
            }
        }
    }
}
