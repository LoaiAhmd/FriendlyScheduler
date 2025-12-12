package com.example.friendlyscheduler.fragments

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.tooling.preview.Preview
import com.example.friendlyscheduler.fragments.ui.theme.FriendlySchedulerTheme

class JPCFilterFragment : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FriendlySchedulerTheme {
                Scaffold(
                    modifier = Modifier.fillMaxSize()
                ) { innerPadding ->
                    FilterScreen(
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FilterScreen(modifier: Modifier = Modifier) {
    // Fake reminder options (replace with your real list)
    val options = listOf("All Reminders", "Today", "Tomorrow", "This Week")

    var expanded by remember { mutableStateOf(false) }
    var selectedText by remember { mutableStateOf(options[0]) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .fillMaxHeight()
            .padding(16.dp)
    ) {

        // Spinner Equivalent
        ExposedDropdownMenuBox(
            expanded = expanded,
            onExpandedChange = { expanded = !expanded }
        ) {
            TextField(
                value = selectedText,
                onValueChange = {},
                readOnly = true,
                label = { Text("Select Reminder") },
                modifier = Modifier
                    .fillMaxWidth()
//                    .menuAnchor()
            )

            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false }
            ) {
                options.forEach { option ->
                    DropdownMenuItem(
                        text = { Text(option) },
                        onClick = {
                            selectedText = option
                            expanded = false
                        }
                    )
                }
            }
        }

        // Button
        Button(
            onClick = {
                // Handle filter click
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp)
        ) {
            Text("filter")
        }

        // ListView Equivalent
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp)
        ) {
//            items(ReminderFragment().reminders.size) { index ->
//                Card(
//                    modifier = Modifier
//                        .fillMaxWidth()
//                        .padding(vertical = 6.dp),
//                    elevation = CardDefaults.cardElevation(4.dp)
//                ) {
//                    Text(
//                        text = ReminderFragment().reminders[index].remindername,
//                        modifier = Modifier.padding(16.dp)
//                    )
//                }
//            }
        }
    }

}


@Preview(showBackground = true)
@Composable
fun FilterPreview() {
    FriendlySchedulerTheme {
        FilterScreen()
    }
}
