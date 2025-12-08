package com.example.friendlyscheduler.fragments

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.LinearLayout
import android.widget.ListView
import android.widget.Spinner
import android.widget.TextView
import androidx.lifecycle.lifecycleScope
import com.example.friendlyscheduler.R
import com.example.friendlyscheduler.data.SchedularDatabase
import com.google.android.material.button.MaterialButton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Locale


class FilterFragment : Fragment() {

    private lateinit var db : SchedularDatabase

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_filter, container, false)

        val spinner = view.findViewById<Spinner>(R.id.spinnerFilteredReminders)
        val btnFilter = view.findViewById<MaterialButton>(R.id.btnApplyFilter)
        val listView = view.findViewById<ListView>(R.id.id_listview_filter)

        db = SchedularDatabase.getInstance(requireContext())

        lifecycleScope.launch {
            val dbDates = withContext(Dispatchers.IO) {
                db.schedulerDao().getAllDays() // Dec 8 mon hⓂ️sec GMT+2 2025
            }
            val uiDates = dbDates.map { dbDate ->
                val inFmt = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                val outFmt = SimpleDateFormat("d MMMM yyyy", Locale.getDefault())
                val date = inFmt.parse(dbDate)
                outFmt.format(date!!)
            }
            val adapter = ArrayAdapter(requireContext(), R.layout.spinner_item, uiDates)
            spinner.adapter = adapter
        }

        btnFilter.setOnClickListener {
            val selected = spinner.selectedItem.toString()

            val uiFmt = SimpleDateFormat("d MMMM yyyy", Locale.getDefault())
            val selectedDate = uiFmt.parse(selected)!!

            lifecycleScope.launch {
                val reminders = withContext(Dispatchers.IO) {
                    db.schedulerDao().getRemindersByDay(selectedDate)
                }

                val finalList = reminders.map { r ->
                    val timeFmt = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
                    "${r.remindername} - ${timeFmt.format(r.reminderdate)}"
                }

                listView.adapter =
                    ArrayAdapter(requireContext(), android.R.layout.simple_list_item_1, finalList)
            }
        }

        return view
    }
}
