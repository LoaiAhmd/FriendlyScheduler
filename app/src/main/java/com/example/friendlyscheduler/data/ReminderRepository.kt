package com.example.friendlyscheduler.data

import com.example.friendlyscheduler.data.Dao.SchedulerDao
import com.example.friendlyscheduler.data.entities.RemindersEntity

class ReminderRepository(private val dao: SchedulerDao) {


    suspend fun addNewReminder(name: String, timestamp: Long) {
        if (name.isNotEmpty()) {
            val newReminder = RemindersEntity(
                remindername = name,
                reminderdate = timestamp
            )
            dao.addReminder(newReminder)
        }
    }
}