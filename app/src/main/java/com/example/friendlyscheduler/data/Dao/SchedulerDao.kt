package com.example.friendlyscheduler.data.Dao

import androidx.room.*
import com.example.friendlyscheduler.data.entities.TaskEntity
import com.example.friendlyscheduler.data.entities.TopicEntity
import com.example.friendlyscheduler.data.TopicWithTasks
import kotlinx.coroutines.flow.Flow

interface SchedulerDao {


    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTopic(topic: TopicEntity): Long

    @Query("SELECT * FROM topics ORDER BY uid DESC")
    fun getAllTopics(): Flow<List<TopicEntity>>

    @Query("SELECT * FROM topics WHERE uid = :topicId LIMIT 1")
    suspend fun getTopicById(topicId: Int): TopicEntity?

    @Query("SELECT * FROM topics WHERE name = :name LIMIT 1")
    suspend fun getTopicByName(name: String): TopicEntity?

    @Delete
    suspend fun deleteTopic(topic: TopicEntity)

    @Query("DELETE FROM topics WHERE uid = :topicId")
    suspend fun deleteTopicById(topicId: Int)



    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTask(task: TaskEntity): Long

    @Query("SELECT * FROM tasks ORDER BY taskid DESC")
    fun getAllTasks(): Flow<List<TaskEntity>>

    @Query("SELECT * FROM tasks WHERE topic_id = :topicId ORDER BY taskid DESC")
    fun getTasksByTopic(topicId: Int): Flow<List<TaskEntity>>

    @Query("SELECT * FROM tasks WHERE taskid = :taskId LIMIT 1")
    suspend fun getTaskById(taskId: Int): TaskEntity?

    @Delete
    suspend fun deleteTask(task: TaskEntity)

    @Query("DELETE FROM tasks WHERE topic_id = :topicId")
    suspend fun deleteTasksByTopic(topicId: Int)

    @Query("DELETE FROM tasks")
    suspend fun deleteAllTasks()



    @Transaction
    @Query("SELECT * FROM topics")
    fun getTopicsWithTasks(): Flow<List<TopicWithTasks>>

    @Transaction
    @Query("SELECT * FROM topics WHERE uid = :topicId")
    suspend fun getTopicWithTasks(topicId: Int): TopicWithTasks?
}
