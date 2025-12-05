package com.example.friendlyscheduler.data.entities
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey


@Entity(
    tableName = "TBL_Tasks",
//    foreignKeys = [
//        ForeignKey(
//            entity = RemindersEntity::class,
//            parentColumns = ["uid"],
//            childColumns = ["topic_id"],
//            onDelete = ForeignKey.CASCADE
//        )
//    ],
//    indices = [
//        Index(value = ["topic_id"])
//    ]
)

data class TaskEntity(
    @PrimaryKey(autoGenerate = true)
    val taskid: Int = 0,
    val taskname: String,
    val taskstatus: Boolean = false,
)
