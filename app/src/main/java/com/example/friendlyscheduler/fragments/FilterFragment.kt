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
import com.example.friendlyscheduler.data.entities.RemindersEntity
import com.google.android.material.button.MaterialButton
import com.google.firebase.auth.FirebaseAuth // Import Auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Locale

class FilterFragment : Fragment() {

    private lateinit var db: SchedularDatabase
    private lateinit var spinner: Spinner
    private val firestoreDb = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_filter, container, false)
        spinner = view.findViewById(R.id.spinnerFilteredReminders)
        val btnFilter = view.findViewById<MaterialButton>(R.id.btnApplyFilter)
        val listView = view.findViewById<ListView>(R.id.id_listview_filter)

        db = SchedularDatabase.getInstance(requireContext())


        if (auth.currentUser == null) {
            auth.signInAnonymously().addOnCompleteListener { task ->
                if (task.isSuccessful) {
                } else {
                    Toast.makeText(requireContext(), "Auth Failed", Toast.LENGTH_SHORT).show()
                }
            }
        }

        lifecycleScope.launch {
            refreshSpinner()
        }
        btnFilter.setOnClickListener {
            if (spinner.adapter == null || spinner.adapter.count == 0) {
                Toast.makeText(requireContext(), R.string.string_firebase_toast_nothing_tofilter, Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val selected = spinner.selectedItem.toString()
            val uiFmt = SimpleDateFormat("d MMMM yyyy", Locale.getDefault())
            val selectedDate = uiFmt.parse(selected)!!

            lifecycleScope.launch {
                val reminders = withContext(Dispatchers.IO) {
                    db.schedulerDao().getRemindersByDay(selectedDate)
                }
                val finalList = reminders.map { r ->
                    val timeFmt = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
                    "${r.remindername} - ${timeFmt.format(java.util.Date(r.reminderdate))}"
                }
                listView.adapter = ArrayAdapter(requireContext(), android.R.layout.simple_list_item_1, finalList)
            }
        }
        return view
    }

    fun onFabClick() {
        if (auth.currentUser == null) {
            Toast.makeText(requireContext(), R.string.string_firebase_logging, Toast.LENGTH_SHORT).show()
            auth.signInAnonymously()
            return
        }

        val options = arrayOf(
            requireContext().getString(R.string.string_firebase_backup_all),
            requireContext().getString(R.string.string_firebase_backup_selected),
            requireContext().getString(R.string.string_firebase_restore)
        )
        val builder = AlertDialog.Builder(requireContext())
        builder.setTitle(requireContext().getString(R.string.string_firebase_dialog_title))
        builder.setItems(options) { _, which ->
            when (which) {
                0 -> uploadToFirestore(uploadAll = true)
                1 -> {
                    if (spinner.adapter != null && spinner.adapter.count > 0) {
                        uploadToFirestore(uploadAll = false)
                    } else {
                        Toast.makeText(requireContext(), R.string.string_firebase_toast_nodate, Toast.LENGTH_SHORT).show()
                    }
                }
                2 -> restoreFromFirestore()
            }
        }
        builder.show()
    }

    private fun uploadToFirestore(uploadAll: Boolean) {
        val userId = auth.currentUser?.uid ?: return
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
                Toast.makeText(requireContext(), R.string.string_firebase_toast_nothing_toupload, Toast.LENGTH_SHORT).show()
                return@launch
            }

            val batch = firestoreDb.batch()

            // CHANGE: Path is now users/{userId}/reminders
            val collectionRef = firestoreDb.collection("users")
                .document(userId)
                .collection("reminders")

            for (reminder in remindersToUpload) {
                val docRef = collectionRef.document(reminder.reminderid.toString())
                batch.set(docRef, reminder)
            }

            batch.commit()
                .addOnSuccessListener {
                    Toast.makeText(requireContext(), R.string.string_firebase_toast_backup_successful, Toast.LENGTH_SHORT).show()
                }
                .addOnFailureListener { e ->
                    Toast.makeText(requireContext(), "${R.string.string_firebase_toast_backup_failed} ${e.message}", Toast.LENGTH_SHORT).show()
                }
        }
    }

    private fun restoreFromFirestore() {
        val userId = auth.currentUser?.uid ?: return

        // CHANGE: Read from users/{userId}/reminders
        firestoreDb.collection("users")
            .document(userId)
            .collection("reminders")
            .get()
            .addOnSuccessListener { result ->
                if (result.isEmpty) {
                    Toast.makeText(requireContext(), R.string.string_firebase_toast_backup_notfound, Toast.LENGTH_SHORT).show()
                    return@addOnSuccessListener
                }

                lifecycleScope.launch {
                    var count = 0
                    withContext(Dispatchers.IO) {
                        for (document in result) {
                            try {
                                val id = document.getLong("reminderid")?.toInt() ?: 0
                                val name = document.getString("remindername") ?: "Untitled"
                                val dateField = document.get("reminderdate")
                                val dateLong: Long = when (dateField) {
                                    is Long -> dateField
                                    is com.google.firebase.Timestamp -> dateField.toDate().time
                                    else -> System.currentTimeMillis()
                                }

                                val reminder = RemindersEntity(id, name, dateLong)
                                db.schedulerDao().addReminder(reminder)
                                count++
                            } catch (e: Exception) {
                                e.printStackTrace()
                            }
                        }
                    }
                    Toast.makeText(requireContext(), "$count ${requireContext().getString(R.string.string_firebase_toast_restore_number)}", Toast.LENGTH_SHORT).show()
                    refreshSpinner()
                }
            }
            .addOnFailureListener { e ->
                Toast.makeText(requireContext(), "${R.string.string_firebase_toast_restore_failed} ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }

    private suspend fun refreshSpinner() {
        val dbDates = withContext(Dispatchers.IO) { db.schedulerDao().getAllDays() }
        val uiDates = dbDates.map { dbDate ->
            val inFmt = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            val outFmt = SimpleDateFormat("d MMMM yyyy", Locale.getDefault())
            outFmt.format(inFmt.parse(dbDate)!!)
        }
        withContext(Dispatchers.Main) {
            spinner.adapter = ArrayAdapter(requireContext(), R.layout.spinner_item, uiDates)
        }
    }
}