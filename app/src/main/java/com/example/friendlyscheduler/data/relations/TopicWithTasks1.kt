package com.example.friendlyscheduler.data.relations

import androidx.room.Embedded
import androidx.room.Relation
import com.example.friendlyscheduler.data.entities.TaskEntity
import com.example.friendlyscheduler.data.entities.TopicEntity

data class TopicWithTasks(
    @Embedded val topic: TopicEntity,
    @Relation(
        parentColumn = "uid",
        entityColumn = "topic_id"
    )
    val tasks: List<TaskEntity>
)
