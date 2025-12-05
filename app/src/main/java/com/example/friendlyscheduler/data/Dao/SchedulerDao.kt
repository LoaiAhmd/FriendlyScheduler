package com.example.friendlyscheduler.data.Dao

import androidx.lifecycle.LiveData
import androidx.room.*
import com.example.friendlyscheduler.data.entities.TaskEntity
import com.example.friendlyscheduler.data.entities.RemindersEntity
import com.example.friendlyscheduler.data.relations.TopicWithTasks
import kotlinx.coroutines.flow.Flow

@Dao
interface SchedulerDao {
    // Reminders Dao
    @Query("SELECT * FROM TBL_Reminders ORDER BY reminderid ASC")
    fun readAllReminders(): List<RemindersEntity>
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun addReminder(reminder : RemindersEntity)

    @Update
    suspend fun updateReminder(reminder: RemindersEntity)

    @Delete
    suspend fun deleteReminder(reminder: RemindersEntity)

    // Tasks Dao
    @Query("SELECT * FROM TBL_Tasks ORDER BY taskid ASC")
    fun readAllTasks(): LiveData<List<TaskEntity>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun addTask(task : TaskEntity)

    @Update
    suspend fun updateTask(task: TaskEntity)

    @Delete
    suspend fun deleteTask(task: TaskEntity)
}
