package com.example.friendlyscheduler.data.Dao

import androidx.room.*
import com.example.friendlyscheduler.data.entities.RemindersEntity
import java.util.Date

@Dao
interface SchedulerDao {
    @Query("SELECT * FROM TBL_Reminders ORDER BY reminderid ASC")
    fun readAllReminders(): List<RemindersEntity>
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun addReminder(reminder : RemindersEntity)

    @Query("SELECT reminderid FROM TBL_Reminders WHERE reminderdate = :rem_date")
    suspend fun getReminderID(rem_date : Date) : Int

    @Update
    suspend fun updateReminder(reminder: RemindersEntity)

    @Delete
    suspend fun deleteReminder(reminder: RemindersEntity)

    /********************************/
    @Query("SELECT DISTINCT date(reminderdate/1000, 'unixepoch', 'localtime') FROM TBL_Reminders")
    fun getAllDays(): List<String>

    @Query("""
    SELECT * FROM TBL_Reminders 
    WHERE date(reminderdate/1000, 'unixepoch', 'localtime') 
    = date(:selectedDate/1000, 'unixepoch', 'localtime')
    """)
    fun getRemindersByDay(selectedDate: Date): List<RemindersEntity>

    /***************************/

    @Query("SELECT * FROM TBL_Reminders")
    fun getAllReminders(): List<RemindersEntity>
}