package com.example.packperfect

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.packperfect.data.Trip
import com.example.packperfect.data.PackingItem

@Composable
fun TripDetailsScreen(
    trip: Trip,
    packingItems: List<PackingItem>,
    onPackingListClicked: () -> Unit,
    onEditTripClicked: () -> Unit,
    onDeleteTripClicked: () -> Unit,
    onBackClicked: () -> Unit,
    modifier: Modifier = Modifier
) {
    // calculate packing progress
    val progress = calculatePackingProgress(packingItems)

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

        // display packing progress
        Text("Packing progress: $progress%")

        Button(
            onClick = onPackingListClicked,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("View Packing List")
        }

        // edit existing trip
        OutlinedButton(
            onClick = onEditTripClicked,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Edit Trip")
        }

        // delete existing trip
        OutlinedButton(
            onClick = onDeleteTripClicked,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "Delete Trip",
                color = MaterialTheme.colorScheme.error
            )
        }

        OutlinedButton(
            onClick = onBackClicked,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Back")
        }
    }
}

// calculate percentage of packed items
fun calculatePackingProgress(packingItems: List<PackingItem>): Int {
    val totalItems = packingItems.size
    val packedItems = packingItems.count { it.isPacked }

    return if (totalItems > 0) {
        packedItems * 100 / totalItems
    } else {
        0
    }
}