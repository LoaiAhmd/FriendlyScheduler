package com.example.friendlyscheduler.fragments

import android.app.Activity
import android.content.Context
import android.content.Context.MODE_PRIVATE
import android.content.SharedPreferences
import android.os.Build
import android.os.Bundle
import android.view.Gravity
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.DatePicker
import android.widget.TimePicker
import android.widget.EditText
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.ListView
import android.widget.PopupMenu
import android.widget.TextView
import android.widget.Toast
import android.widget.ToggleButton
import androidx.appcompat.app.AlertDialog
import android.view.ContextThemeWrapper
import androidx.annotation.RequiresApi
import androidx.compose.ui.window.Dialog
import com.google.android.material.snackbar.Snackbar
import androidx.lifecycle.lifecycleScope
import com.example.friendlyscheduler.R
import com.example.friendlyscheduler.data.Dao.SchedulerDao
import com.example.friendlyscheduler.data.SchedularDatabase
import com.example.friendlyscheduler.data.entities.RemindersEntity
import com.example.friendlyscheduler.notification.Notification
import com.google.android.material.textfield.TextInputEditText
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Calendar
import java.util.Date
import java.util.Locale

lateinit var spNotifications: SharedPreferences
class ReminderFragment : Fragment() {
    private lateinit var db : SchedularDatabase
    private lateinit var noRemindersText: View
    private lateinit var listView: ListView
    private lateinit var reminders: MutableList<RemindersEntity>

    @RequiresApi(Build.VERSION_CODES.O)
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        val view = inflater.inflate(R.layout.fragment_reminder, container, false)

        db = SchedularDatabase.getInstance(requireContext())

        listView = view.findViewById(R.id.id_listview)
        noRemindersText = view.findViewById(R.id.id_noreminders)

        spNotifications = requireContext().getSharedPreferences("Notification", MODE_PRIVATE)
        loadReminders()
//        actionClickListItem()

        Notification().createNotificationChannel(requireContext() as Context)

        return view
    }

    fun onClickFAB(isUpdate : Boolean, position : Int?) {
        var pos = position ?: 0
        val alertDialog = AlertDialog.Builder(requireContext())
        val view = layoutInflater.inflate(R.layout.dialog_layout, null)
        alertDialog.setTitle(R.string.string_alertdialog_title)
            .setCancelable(false)
            .setView(view)
        val datePicker = view.findViewById<DatePicker>(R.id.datePicker).apply {visibility = View.GONE}
        val timePicker = view.findViewById<TimePicker>(R.id.timePicker).apply {visibility = View.GONE}
        val et_newReminderName =
            view.findViewById<TextInputEditText>(R.id.textInputEditText).apply {
                if (isUpdate)
                    setText(reminders[pos].remindername)
                else
                    hint = getString(R.string.string_alertdialog_edittext)
            }
        val btn_showDatePicker = view.findViewById<ToggleButton>(R.id.toggleButton).apply {
            setOnCheckedChangeListener { _, isChecked ->
                if (isChecked) {
                    datePicker.visibility = View.VISIBLE
                    timePicker.visibility = View.VISIBLE
                } else {
                    datePicker.visibility = View.GONE
                    timePicker.visibility = View.GONE
                }
            }
            alertDialog.setPositiveButton(R.string.string_alertdialog_positive_button) { _, _ ->
                val text = et_newReminderName.text.toString().trim()
                if (text.isNotEmpty()) {
                    val calender = Calendar.getInstance()
                    calender.set(
                        datePicker.year, datePicker.month, datePicker.dayOfMonth,
                        timePicker.hour, timePicker.minute
                    )
                    lifecycleScope.launch {
                        withContext(Dispatchers.IO) {
                            var date: Date = calender.time
                            if (isUpdate) {
                                db.schedulerDao().updateReminder(
                                    RemindersEntity(
                                        reminders[pos].reminderid,
                                        remindername = text,
                                        reminderdate = date
                                    )
                                )
                            } else {
                                db.schedulerDao().addReminder(
                                    RemindersEntity(
                                        remindername = text,
                                        reminderdate = date
                                    )
                                )
                            }
                        }
                        withContext(Dispatchers.Main) {
                            if (isUpdate) {
                                Snackbar.make(
                                    requireView(),
                                    R.string.string_snackbar_update,
                                    Snackbar.LENGTH_SHORT
                                ).show()
                            } else {
                                Snackbar.make(
                                    requireView(),
                                    R.string.string_snackbar_add,
                                    Snackbar.LENGTH_SHORT
                                ).show()
                            }
                            if (spNotifications.getBoolean("Notification", false) == true) {
                                val notification = Notification()
                                notification.createNotification(
                                    requireContext() as Context,
                                    db.schedulerDao().getReminderID(calender.time),
                                    text,
                                    calender
                                )
                            } else
                                Toast.makeText(
                                    requireContext(),
                                    R.string.string_notification_warning,
                                    Toast.LENGTH_LONG
                                ).show()
                        }
                        loadReminders()
                    }

                } else {
                    Toast.makeText(
                        requireContext(),
                        R.string.string_alertdialog_toast,
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
                .setNegativeButton(R.string.string_alertdialog_negative_button, null)

            alertDialog.create().show()
        }
    }
    fun loadReminders(){
        lifecycleScope.launch(Dispatchers.IO) {
            reminders = db.schedulerDao().readAllReminders().toMutableList()

            withContext(Dispatchers.Main){
                if (reminders.isEmpty()) {
                    noRemindersText.visibility = View.VISIBLE
                    listView.visibility = View.GONE
                }
                else {
                    noRemindersText.visibility = View.GONE
                    listView.visibility = View.VISIBLE

                    val adapter = ReminderListAdapter(requireContext() as Activity, reminders, this@ReminderFragment)
                    listView.adapter = adapter
                }
            }
        }
    }

    // DOES NOT WORKING!!!! ----------------------
//    private fun actionClickListItem() {
//
//        listView.setOnItemClickListener { parent, view, position, id ->
//        Snackbar.make(
//            requireView(),
//            R.string.string_alertdialog_snackbar,
//            Snackbar.LENGTH_SHORT
//        ).show()
//
//        }
//    }

    fun updateReminder(position: Int) {
        onClickFAB(true, position)
    }

    fun deleteReminder(position: Int){
        lifecycleScope.launch(Dispatchers.IO) {
            db.schedulerDao().deleteReminder(RemindersEntity(
                reminderid =  reminders[position].reminderid,
                remindername = reminders[position].remindername,
                reminderdate = reminders[position].reminderdate
            ))
            loadReminders()
            withContext(Dispatchers.Main){
                Snackbar.make(
                    requireView(),
                    R.string.string_snackbar_delete,
                    Snackbar.LENGTH_SHORT
                ).show()
            }
        }
    }
}

class ReminderListAdapter(
    val context: Activity,
    val arraylist: MutableList<RemindersEntity>,
    private val listener: ReminderFragment
) :
    ArrayAdapter<RemindersEntity>(context, R.layout.reminder_list_item, arraylist) {
    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {

        val view: View = convertView ?: LayoutInflater.from(context)
            .inflate(R.layout.reminder_list_item, parent, false)

        val txt_remindername = view.findViewById<TextView>(R.id.id_remindername_item_txt)
        val txt_reminderdate = view.findViewById<TextView>(R.id.id_reminderdate_item_txt)
        val btn_remindericon = view.findViewById<ImageButton>(R.id.id_remindericon_item_img)

        txt_remindername.text = arraylist[position].remindername
        txt_reminderdate.text = java.text.SimpleDateFormat("d MMMM yyyy - HH:mm:ss", Locale.getDefault()).
                    format(arraylist[position].reminderdate)

        btn_remindericon.setOnClickListener {
            val popupmenu = PopupMenu(context, view, Gravity.START)
            popupmenu.menu.add(context.getString(R.string.string_popmenu_udate))
            popupmenu.menu.add(context.getString(R.string.string_popmenu_delete))
            popupmenu.show()
            popupmenu.setOnMenuItemClickListener { item ->
                when(item.title){
                    context.getString(R.string.string_popmenu_udate) -> listener.updateReminder(position)
                    context.getString(R.string.string_popmenu_delete) -> {
                        Notification().cancelNotification(context, arraylist[position].reminderid)
                        listener.deleteReminder(position)
                    }
                }
                true
            }
        }
        return view
    }
}
