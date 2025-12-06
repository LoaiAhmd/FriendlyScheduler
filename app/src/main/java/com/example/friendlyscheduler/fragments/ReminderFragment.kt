package com.example.friendlyscheduler.fragments

import android.app.Activity
import android.content.Context
import android.content.Context.MODE_PRIVATE
import android.content.SharedPreferences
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
import com.google.android.material.snackbar.Snackbar
import androidx.lifecycle.lifecycleScope
import com.example.friendlyscheduler.R
import com.example.friendlyscheduler.data.Dao.SchedulerDao
import com.example.friendlyscheduler.data.SchedularDatabase
import com.example.friendlyscheduler.data.entities.RemindersEntity
import com.example.friendlyscheduler.notification.Notification
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Calendar
import java.util.Date

class ReminderFragment : Fragment() {
    private lateinit var db : SchedularDatabase
    private lateinit var reminderDao : SchedulerDao
    private lateinit var noRemindersText: View
    private lateinit var listView: ListView
    private lateinit var reminders: MutableList<RemindersEntity>
    private lateinit var sp: SharedPreferences
    public val notification = Notification()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        val view = inflater.inflate(R.layout.fragment_reminder, container, false)

        db = SchedularDatabase.getInstance(requireContext())
        reminderDao = db.schedulerDao()

        listView = view.findViewById(R.id.id_listview)
        noRemindersText = view.findViewById(R.id.id_noreminders)

        sp = requireContext().getSharedPreferences("ID", MODE_PRIVATE)
        loadReminders()
//        actionClickListItem()

        notification.createNotificationChannel(requireContext() as Context)

        return view
    }

    fun onClickFAB(isUpdate : Boolean, position : Int?) {
        var pos = position ?: 0
        val alertDialog = AlertDialog.Builder(requireContext())
        val et_newReminderName = EditText(requireContext()).apply {
            if(isUpdate)
                setText(reminders[pos].remindername)
            else
                hint = getString(R.string.string_alertdialog_edittext)

        }
        val btn_showDatePicker = ToggleButton(requireContext()).apply {
            textOn = "Hide Date"
            textOff = "Add Date"
            isChecked = false
        }
        val spinnerDatePicker = ContextThemeWrapper(requireContext(), R.style.SpinnerDatePicker)
        val datePicker = DatePicker(spinnerDatePicker).apply {
            visibility = View.GONE
        }

        val timePicker = TimePicker(requireContext()).apply {
            visibility = View.GONE
        }

        val horizontalLayout = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.VERTICAL
            addView(datePicker)
            addView(timePicker)
        }

        val layout = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.VERTICAL
            addView(et_newReminderName)
            addView(horizontalLayout)
            addView(btn_showDatePicker)
        }

        btn_showDatePicker.setOnCheckedChangeListener { buttonView, isChecked ->
            if(isChecked) {
                datePicker.visibility = View.VISIBLE
                timePicker.visibility = View.VISIBLE
            }
            else{
                datePicker.visibility = View.GONE
                timePicker.visibility = View.GONE
            }
        }

        alertDialog.setTitle(R.string.string_alertdialog_title)
            .setCancelable(false)
            .setView(layout)
            .setPositiveButton(R.string.string_alertdialog_positive_button) { _, _ ->
                if(isUpdate){
                    sp.edit().putInt("id", reminders[pos].reminderid).apply()
                }
                val text = et_newReminderName.text.toString().trim()
                if (text.isNotEmpty()) {
                        val calender = Calendar.getInstance()
                        calender.set(
                            datePicker.year,
                            datePicker.month,
                            datePicker.dayOfMonth,
                            timePicker.hour, timePicker.minute, 0)
                        lifecycleScope.launch {
                            withContext(Dispatchers.IO) {
                                var date : Date = calender.time
                                if(isUpdate)
                                    db.schedulerDao().updateReminder(
                                        RemindersEntity(
                                            sp.getInt("id", 0),
                                            text,
                                            date
                                        )
                                    )
                                else
                                    db.schedulerDao().addReminder(RemindersEntity(remindername = text, reminderdate = date))
                            }
                            withContext(Dispatchers.Main) {
                                if (isUpdate)
                                    Snackbar.make(
                                        requireView(),
                                        R.string.string_snackbar_update,
                                        Snackbar.LENGTH_SHORT
                                    ).show()
                                else
                                    Snackbar.make(
                                        requireView(),
                                        R.string.string_snackbar_add,
                                        Snackbar.LENGTH_SHORT
                                    ).show()
                            }
                            notification.createNotification(
                                requireContext() as Context,
                                text,
                                calender
                                )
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
                reminders[position].reminderid,
                reminders[position].remindername,
                reminders[position].reminderdate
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
        txt_reminderdate.text = arraylist[position].reminderdate.toString()

        btn_remindericon.setOnClickListener {
            val popupmenu = PopupMenu(context, view, Gravity.START)
            popupmenu.menu.add(context.getString(R.string.string_popmenu_udate))
            popupmenu.menu.add(context.getString(R.string.string_popmenu_delete))
            popupmenu.show()
            popupmenu.setOnMenuItemClickListener { item ->
                when(item.title){
                    context.getString(R.string.string_popmenu_udate) -> listener.updateReminder(position)
                    context.getString(R.string.string_popmenu_delete) -> listener.deleteReminder(position)
                }
                true
            }
        }
        return view
    }
}