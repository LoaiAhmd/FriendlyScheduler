package com.example.friendlyscheduler.notification

import android.Manifest
import android.annotation.SuppressLint
import android.app.Activity
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Build.VERSION.SDK_INT
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.result.ActivityResultLauncher
import androidx.annotation.RequiresApi
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.example.friendlyscheduler.MainActivity
import com.example.friendlyscheduler.R
import java.util.Calendar

const val NOTIFICATIN_ID = 1
const val CHANNEL_ID = "Channel ID"
const val TITLE_EXTRA = "Title Extra"
const val MESSAGE_EXTRA = "Message Extra"

class Notification : BroadcastReceiver() {
    override fun onReceive(context: Context?, intent: Intent?) {
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher_round)
            .setContentTitle(intent?.getStringExtra(TITLE_EXTRA))
            .setContentText(intent?.getStringExtra(MESSAGE_EXTRA))
            .build()

        val manager = context?.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.notify(NOTIFICATIN_ID, notification)
    }

    @RequiresApi(Build.VERSION_CODES.O)
    fun createNotificationChannel(context: Context){
        val name = "Channel Name"
        val description = "A Description of the Channel"
        val importance = NotificationManager.IMPORTANCE_HIGH
        val channel = NotificationChannel(CHANNEL_ID, name, importance)
        channel.description = description
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.createNotificationChannel(channel)
    }

    @SuppressLint("ScheduleExactAlarm")
    fun createNotification(context: Context, notification_id : Int, title : String, calendar: Calendar){
        val intent = Intent(context.applicationContext, Notification::class.java).apply {
            putExtra("UNIQUE_ID", notification_id)
            putExtra(TITLE_EXTRA, title)
            putExtra(MESSAGE_EXTRA, context.getString(R.string.string_notification_message) + " " + title)
        }

        val pendingIntent = PendingIntent.getBroadcast(
            context.applicationContext,
            notification_id,
            intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        if (calendar.timeInMillis <= System.currentTimeMillis()){
            Toast.makeText(context, R.string.string_notification_time_gone, Toast.LENGTH_SHORT).show()
        }
        else{
            alarmManager.setExact(
                AlarmManager.RTC_WAKEUP,
                calendar.timeInMillis,
                pendingIntent
            )
            Toast.makeText(context, R.string.string_notification_time_done, Toast.LENGTH_SHORT).show()
        }
    }

    fun cancelNotification(context: Context, notification_id: Int){
        val intent = Intent(context.applicationContext, Notification::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context.applicationContext,
            notification_id,
            intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        alarmManager.cancel(pendingIntent)
    }
}