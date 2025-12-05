package com.example.friendlyscheduler.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import com.example.friendlyscheduler.data.Dao.SchedulerDao
import com.example.friendlyscheduler.data.entities.TaskEntity
import com.example.friendlyscheduler.data.entities.RemindersEntity
import java.util.Date

@Database(
    entities = [
        RemindersEntity::class,
        TaskEntity::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class SchedularDatabase : RoomDatabase() {

    abstract fun schedulerDao(): SchedulerDao

    companion object {
        @Volatile
        private var INSTANCE: SchedularDatabase? = null

        fun getInstance(context: Context): SchedularDatabase {
            return INSTANCE ?: synchronized(this) {
                Room.databaseBuilder(
                    context.applicationContext,
                    SchedularDatabase::class.java,
                    "friendly_scheduler_db"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}

class Converters {
    @TypeConverter
    fun fromTimestamp(value: Long?): Date? {
        return value?.let { Date(it) }
    }

    @TypeConverter
    fun dateToTimestamp(date: Date?): Long? {
        return date?.time
    }
}
