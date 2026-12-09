package com.example.packperfect

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import com.example.packperfect.data.Trip

@Composable
fun AddTripScreen(
    onCancelButtonClicked: () -> Unit,
    onSaveTrip: (Trip) -> Unit,
    modifier: Modifier = Modifier,
    existingTrip: Trip? = null
) {

    // stores trip information
    var tripName by rememberSaveable {
        mutableStateOf(existingTrip?.tripName ?: "")
    }

    var destination by rememberSaveable {
        mutableStateOf(existingTrip?.destination ?: "")
    }

    var departureDate by rememberSaveable {
        mutableStateOf(existingTrip?.departureDate ?: "")
    }

    var returnDate by rememberSaveable {
        mutableStateOf(existingTrip?.returnDate ?: "")
    }

    var showDatePicker by remember {
        mutableStateOf(false)
    }

    // format dates
    val dateFormat = SimpleDateFormat(
        "dd MMM yyyy", Locale.getDefault()
    )
    dateFormat.timeZone = TimeZone.getTimeZone("UTC")

    // scrollable layout for portrait and landscape
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = if (existingTrip == null)
                "Add Trip"
            else
                "Edit Trip",
            style = MaterialTheme.typography.headlineMedium
        )

        // enter trip name
        OutlinedTextField(
            value = tripName,
            onValueChange = { tripName = it },
            label = { Text("Trip Name") },
            modifier = Modifier.fillMaxWidth()
        )

        // enter destination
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

        // save new or existing trip
        Button(
            onClick = {
                onSaveTrip(
                    Trip(
                        id = existingTrip?.id ?: 0,
                        tripName = tripName.trim(),
                        destination = destination.trim(),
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
            Text(
                if (existingTrip == null) "Save Trip"
                else "Update Trip"
            )
        }

        // return to previous screen
        OutlinedButton(
            onClick = onCancelButtonClicked,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Cancel")
        }
    }
}