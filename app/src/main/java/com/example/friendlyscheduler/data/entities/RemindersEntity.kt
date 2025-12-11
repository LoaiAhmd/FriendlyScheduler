package com.example.friendlyscheduler.data.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Date

@Entity(tableName = "TBL_Reminders")
data class RemindersEntity(
    @PrimaryKey(autoGenerate = true)
    val reminderid: Int = 0,
    val remindername: String = "",
    val reminderdate: Long = 0L
)