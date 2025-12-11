package com.example.friendlyscheduler.fragments

import android.app.AlertDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.ListView
import android.widget.Spinner
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.friendlyscheduler.R
import com.example.friendlyscheduler.data.SchedularDatabase
import com.google.android.material.button.MaterialButton
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Locale

class FilterFragment : Fragment() {

    private lateinit var db: SchedularDatabase
    private lateinit var spinner: Spinner
    // Initialize Firestore
    private val firestoreDb = FirebaseFirestore.getInstance()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_filter, container, false)
        spinner = view.findViewById(R.id.spinnerFilteredReminders)
        val btnFilter = view.findViewById<MaterialButton>(R.id.btnApplyFilter)
        val listView = view.findViewById<ListView>(R.id.id_listview_filter)

        db = SchedularDatabase.getInstance(requireContext())

        // Populate Spinner (Your existing code)
        lifecycleScope.launch {
            val dbDates = withContext(Dispatchers.IO) { db.schedulerDao().getAllDays() }
            val uiDates = dbDates.map { dbDate ->
                val inFmt = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                val outFmt = SimpleDateFormat("d MMMM yyyy", Locale.getDefault())
                outFmt.format(inFmt.parse(dbDate)!!)
            }
            spinner.adapter = ArrayAdapter(requireContext(), R.layout.spinner_item, uiDates)
        }

        // Filter Button (Your existing code)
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
                listView.adapter = ArrayAdapter(requireContext(), android.R.layout.simple_list_item_1, finalList)
            }
        }
        return view
    }


    fun onFabClick() {
        if (spinner.adapter == null || spinner.adapter.count == 0) {
            Toast.makeText(requireContext(), "No data available", Toast.LENGTH_SHORT).show()
            return
        }

        val builder = AlertDialog.Builder(requireContext())
        builder.setTitle("Backup to Firestore")
        builder.setMessage("Do you want to upload ALL data, or just the SELECTED date?")

        builder.setPositiveButton("Upload ALL") { _, _ ->
            uploadToFirestore(uploadAll = true)
        }

        builder.setNegativeButton("Selected Only") { _, _ ->
            uploadToFirestore(uploadAll = false)
        }
        builder.setNeutralButton("Cancel", null)
        builder.show()
    }

    private fun uploadToFirestore(uploadAll: Boolean) {
        lifecycleScope.launch {
            val remindersToUpload = withContext(Dispatchers.IO) {
                if (uploadAll) {
                    db.schedulerDao().getAllReminders()
                } else {
                    val selected = spinner.selectedItem.toString()
                    val uiFmt = SimpleDateFormat("d MMMM yyyy", Locale.getDefault())
                    val selectedDate = uiFmt.parse(selected)!!
                    db.schedulerDao().getRemindersByDay(selectedDate)
                }
            }

            if (remindersToUpload.isEmpty()) {
                Toast.makeText(requireContext(), "Nothing to upload", Toast.LENGTH_SHORT).show()
                return@launch
            }


            val batch = firestoreDb.batch()
            val collectionRef = firestoreDb.collection("RemindersBackup")

            for (reminder in remindersToUpload) {
                val docRef = collectionRef.document()
                batch.set(docRef, reminder)
            }


            batch.commit()
                .addOnSuccessListener {
                    Toast.makeText(requireContext(), "Success! Uploaded ${remindersToUpload.size} items.", Toast.LENGTH_SHORT).show()
                }
                .addOnFailureListener { e ->
                    Toast.makeText(requireContext(), "Upload Failed: ${e.message}", Toast.LENGTH_LONG).show()
                }
        }
    }
}