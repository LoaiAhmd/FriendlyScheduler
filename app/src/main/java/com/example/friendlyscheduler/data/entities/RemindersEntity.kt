package com.example.friendlyscheduler.data.entities

import android.widget.DatePicker
import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Date

@Entity(tableName = "TBL_Reminders")
data class RemindersEntity(
    @PrimaryKey(autoGenerate = true)
    val reminderid: Int = 0,
    val remindername: String,
    val reminderdate: Date

)