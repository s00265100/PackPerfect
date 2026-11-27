package com.example.packperfect

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.packperfect.data.Trip

@Composable
fun TripDetailsScreen(
    trip: Trip,
    onPackingListClicked: () -> Unit,
    onBackClicked: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // trip details
        Text(
            text = trip.tripName,
            style = MaterialTheme.typography.headlineLarge
        )

        Text(text = trip.destination)

        Text(text = "${trip.departureDate} - ${trip.returnDate}")

        Text("Packing progress: 0%")

        Button(
            onClick = onPackingListClicked,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("View Packing List")
        }

        OutlinedButton(
            onClick = {},
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Edit Trip")
        }

        OutlinedButton(
            onClick = {},
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Delete Trip")
        }

        OutlinedButton(
            onClick = onBackClicked,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Back")
        }
    }
}
