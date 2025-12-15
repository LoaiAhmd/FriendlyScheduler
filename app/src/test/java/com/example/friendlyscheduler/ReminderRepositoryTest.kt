package com.example.friendlyscheduler

import com.example.friendlyscheduler.data.Dao.SchedulerDao
import com.example.friendlyscheduler.data.ReminderRepository
import com.example.friendlyscheduler.data.entities.RemindersEntity
import kotlinx.coroutines.test.runTest
import org.junit.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.mock
import org.mockito.kotlin.never
import org.mockito.kotlin.verify

class ReminderRepositoryTest {


    private val mockDao: SchedulerDao = mock()

    private val repository = ReminderRepository(mockDao)

    @Test
    fun `addNewReminder should save to DAO when name is valid`() = runTest {

        val validName = "Buy Groceries"
        val timestamp = System.currentTimeMillis()

        val expectedReminder = RemindersEntity(
            reminderid = 0,
            remindername = validName,
            reminderdate = timestamp
        )
        repository.addNewReminder(validName, timestamp)
        verify(mockDao).addReminder(expectedReminder)
    }

    @Test
    fun `addNewReminder should NOT save when name is empty`() = runTest {
        val emptyName = ""
        val timestamp = System.currentTimeMillis()
        repository.addNewReminder(emptyName, timestamp)
        verify(mockDao, never()).addReminder(any())
    }
}