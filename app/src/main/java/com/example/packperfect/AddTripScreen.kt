package com.example.packperfect

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import com.example.packperfect.data.Trip
// Displayed the form for adding a new trip
@Composable
fun AddTripScreen(
    onCancelButtonClicked: () -> Unit,
    onSaveTrip: (Trip) -> Unit,
    modifier: Modifier = Modifier
) {

    // Stores the information entered by the user.
    var tripName by remember { mutableStateOf("") }
    var destination by remember { mutableStateOf("") }
    var departureDate by remember { mutableStateOf("") }
    var returnDate by remember { mutableStateOf("") }

    // Scrollablee layout for portrait and landscape
    var showDatePicker by remember { mutableStateOf(false) }

// format dates
    val dateFormat = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
    dateFormat.timeZone = TimeZone.getTimeZone("UTC")

// Scrollablee layout for portrait and landscape

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Add Trip",
            style = MaterialTheme.typography.headlineMedium
        )

        // Allowss the user to enter a trip name
        OutlinedTextField(
            value = tripName,
            onValueChange = { tripName = it },
            label = { Text("Trip Name") },
            modifier = Modifier.fillMaxWidth()
        )

        // Allo the user to enter a destination
        OutlinedTextField(
            value = destination,
            onValueChange = { destination = it },
            label = { Text("Destination") },
            modifier = Modifier.fillMaxWidth()
        )

        // select travel dates
        OutlinedButton(
            onClick = { showDatePicker = true },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Select Travel Dates")
        }
        Text("Departure Date: $departureDate")
        Text("Return Date: $returnDate")
        if (showDatePicker) {
            DateRangePickerModal(
                onDateRangeSelected = { dates ->
                    departureDate = dates.first?.let {
                        dateFormat.format(Date(it))
                    } ?: ""

                    returnDate = dates.second?.let {
                        dateFormat.format(Date(it))
                    } ?: ""
                },
                onDismiss = {
                    showDatePicker = false
                }
            )
        }

        // save trip
        Button(
            onClick = {
                onSaveTrip(
                    Trip(
                        tripName = tripName,
                        destination = destination,
                        departureDate = departureDate,
                        returnDate = returnDate
                    )
                )
            },
            enabled = tripName.isNotBlank() &&
                    destination.isNotBlank() &&
                    departureDate.isNotBlank() &&
                    returnDate.isNotBlank(),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Save Trip")
        }

        // Returns the user to the previous screen
        OutlinedButton(
            onClick = onCancelButtonClicked,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Cancel")
        }
    }
}

