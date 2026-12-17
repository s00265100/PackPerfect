
package com.example.packperfect
import androidx.navigation.NavType
import androidx.navigation.navArgument
import androidx.activity.viewModels
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.packperfect.ui.theme.PackPerfectTheme
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.packperfect.data.Trip
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.*
import com.example.packperfect.data.PackingItem
import androidx.compose.material3.windowsizeclass.calculateWindowSizeClass
import androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi
// This is the main activity of my PackPerfect
// It starts the app and displays the home scree
class MainActivity : ComponentActivity() {
    private val tripViewModel: TripViewModel by viewModels()
    private val packingItemViewModel: PackingItemViewModel by viewModels()
    @OptIn(ExperimentalMaterial3WindowSizeClassApi::class)
    // This function runs when my app is opened.

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Allows my app to draw behind the system bars.
        enableEdgeToEdge()

        // set up UI
        setContent {
            PackPerfectTheme {
                val windowSize = calculateWindowSizeClass(this)

                // Scaffold provides the basic screen layout.
                Scaffold(
                    modifier = Modifier.fillMaxSize()
                ) { innerPadding ->

                    // Creates the navigation controller.
                    val navController = rememberNavController()

// Defines the screens and navigation routes
                    NavHost(
                        navController = navController,
                        startDestination = PackPerfectScreen.Home.name,
                        modifier = Modifier.padding(innerPadding)
                    ) {
                        // Displays the home scree
                        composable(route = PackPerfectScreen.Home.name) {

                            val trips by tripViewModel.trips.collectAsStateWithLifecycle()

                            val packingItems by packingItemViewModel
                                .allPackingItems.collectAsStateWithLifecycle()

                            HomeScreen(
                                trips = trips,
                                packingItems = packingItems,
                                onAddTripButtonClicked = {
                                    navController.navigate(PackPerfectScreen.AddTrip.name)
                                },
                                onTripClicked = { trip ->
                                    navController.navigate(
                                        "${PackPerfectScreen.TripDetails.name}/${trip.id}"
                                    )
                                }
                            )
                        }

                        composable(route = PackPerfectScreen.AddTrip.name) {
                            AddTripScreen(
                                onCancelButtonClicked = {
                                    navController.popBackStack()
                                },
                                onSaveTrip = { trip ->
                                    tripViewModel.addTrip(trip)
                                    navController.popBackStack()
                                }
                            )
                        }
                        composable(
                            route = "${PackPerfectScreen.EditTrip.name}/{tripId}",
                            arguments = listOf(
                                navArgument("tripId") {
                                    type = NavType.IntType
                                }
                            )
                        ) { backStackEntry ->

                            val tripId = backStackEntry.arguments?.getInt("tripId")

                            val trips by tripViewModel.trips.collectAsStateWithLifecycle()

                            val selectedTrip = trips.find { trip ->
                                trip.id == tripId
                            }

                            if (selectedTrip != null) {
                                AddTripScreen(
                                    existingTrip = selectedTrip,
                                    onSaveTrip = { trip ->
                                        tripViewModel.updateTrip(trip)
                                        navController.popBackStack()
                                    },
                                    onCancelButtonClicked = {
                                        navController.popBackStack()
                                    }
                                )
                            }
                        }
                        composable(
                            route = "${PackPerfectScreen.TripDetails.name}/{tripId}",
                            arguments = listOf(
                                navArgument("tripId") {
                                    type = NavType.IntType
                                }
                            )
                        ) { backStackEntry ->

                            val tripId = backStackEntry.arguments?.getInt("tripId")

                            val trips by tripViewModel.trips.collectAsStateWithLifecycle()

                            val selectedTrip = trips.find { trip -> trip.id == tripId }

                            if (selectedTrip != null) {

                                LaunchedEffect(selectedTrip.id) {
                                    packingItemViewModel.loadPackingItems(selectedTrip.id)
                                }

                                val packingItems by packingItemViewModel
                                    .packingItems.collectAsStateWithLifecycle()

                                TripDetailsScreen(
                                    trip = selectedTrip,
                                    packingItems = packingItems.filter {
                                        it.tripId == selectedTrip.id
                                    },
                                    onPackingListClicked = {
                                        navController.navigate(
                                            "${PackPerfectScreen.PackingList.name}/${selectedTrip.id}"
                                        )
                                    },
                                    onEditTripClicked = {
                                        navController.navigate(
                                            "${PackPerfectScreen.EditTrip.name}/${selectedTrip.id}"
                                        )
                                    },
                                    onDeleteTripClicked = {
                                        tripViewModel.deleteTrip(selectedTrip)
                                        navController.popBackStack()
                                    },
                                    onBackClicked = {
                                        navController.popBackStack()
                                    }
                                )
                            }
                        }
                        composable(
                            route = "${PackPerfectScreen.PackingList.name}/{tripId}",
                            arguments = listOf(
                                navArgument("tripId") {
                                    type = NavType.IntType
                                }
                            )
                        ) { backStackEntry ->

                            val tripId = backStackEntry.arguments?.getInt("tripId")

                            if (tripId != null) {

                                LaunchedEffect(tripId) {
                                    packingItemViewModel.loadPackingItems(tripId)
                                }

                                val packingItems by packingItemViewModel
                                    .packingItems.collectAsStateWithLifecycle()

                                PackingListScreen(
                                    windowSize = windowSize.widthSizeClass,
                                    tripId = tripId,
                                    packingItems = packingItems.filter {
                                        it.tripId == tripId
                                    },
                                    onAddItemClicked = {
                                        navController.navigate(
                                            "${PackPerfectScreen.AddItem.name}/$tripId"
                                        )
                                    },
                                    onItemChecked = { item ->
                                        packingItemViewModel.updateItem(item)
                                    },
                                    onDeleteItemClicked = { item ->
                                        packingItemViewModel.deleteItem(item)
                                    },
                                    onEditItemClicked = { item ->
                                        navController.navigate(
                                            "${PackPerfectScreen.EditItem.name}/${item.id}"
                                        )
                                    },

                                    onBackClicked = {
                                        navController.popBackStack()
                                    }

                                )
                            }
                        }
                        composable(
                            route = "${PackPerfectScreen.AddItem.name}/{tripId}",
                            arguments = listOf(
                                navArgument("tripId") {
                                    type = NavType.IntType
                                }
                            )
                        ) { backStackEntry ->

                            val tripId = backStackEntry.arguments?.getInt("tripId")

                            if (tripId != null) {
                                AddItemScreen(
                                    tripId = tripId,
                                    onSaveItem = { item ->
                                        packingItemViewModel.addItem(item)
                                        navController.popBackStack()
                                    },
                                    onCancelClicked = {
                                        navController.popBackStack()
                                    }
                                )
                            }
                        }
                        composable(
                            route = "${PackPerfectScreen.EditItem.name}/{itemId}",
                            arguments = listOf(
                                navArgument("itemId") {
                                    type = NavType.IntType
                                }
                            )
                        ) { backStackEntry ->

                            val itemId = backStackEntry.arguments?.getInt("itemId")

                            val packingItems by packingItemViewModel
                                .allPackingItems.collectAsStateWithLifecycle()

                            val selectedItem = packingItems.find { item ->
                                item.id == itemId
                            }

                            if (selectedItem != null) {
                                AddItemScreen(
                                    tripId = selectedItem.tripId,
                                    existingItem = selectedItem,
                                    onSaveItem = { item ->
                                        packingItemViewModel.updateItem(item)
                                        navController.popBackStack()
                                    },
                                    onCancelClicked = {
                                        navController.popBackStack()
                                    }
                                )
                            }
                        }

                    }
                }
            }
        }
    }
}

// This function displays the main home screen of my app.
// It shows the app name, trip information and Add Trip button.
@Composable
fun HomeScreen(
    trips: List<Trip> = emptyList(),
    packingItems: List<PackingItem> = emptyList(),
    onAddTripButtonClicked: () -> Unit = {},
    onTripClicked: (Trip) -> Unit = {},
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "PackPerfect",
            style = MaterialTheme.typography.headlineLarge
        )

        Text(text = "Your Smart Travel Packing Planner")

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "My Trips",
            style = MaterialTheme.typography.titleLarge
        )

        Spacer(modifier = Modifier.height(16.dp))

        // display saved trips
        LazyColumn(
            modifier = Modifier.weight(1f)
        ) {
            items(
                items = trips,
                key = { trip -> trip.id }
            ) { trip ->

                TripCard(
                    trip = trip,
                    packingItems = packingItems.filter {
                        it.tripId == trip.id
                    },
                    onTripClicked = {
                        onTripClicked(trip)
                    }
                )

                Spacer(modifier = Modifier.height(8.dp))
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = onAddTripButtonClicked,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(text = "Add Trip")
        }
    }
}

// display trip information
@Composable
fun TripCard(
    trip: Trip,
    packingItems: List<PackingItem>,
    onTripClicked: () -> Unit
) {
    // calculate packing progress
    val totalItems = packingItems.size
    val packedItems = packingItems.count { it.isPacked }

    val progress = if (totalItems > 0) {
        packedItems * 100 / totalItems
    } else {
        0
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onTripClicked() }
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = trip.tripName,
                style = MaterialTheme.typography.titleMedium
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(text = trip.destination)

            Spacer(modifier = Modifier.height(8.dp))

            Text(text = "${trip.departureDate} - ${trip.returnDate}")

            Spacer(modifier = Modifier.height(8.dp))

            Text(text = "Packing progress: $progress%")
        }
    }
}

@Preview(showBackground = true)
@Composable
fun HomeScreenPreview() {
    PackPerfectTheme {
        HomeScreen()
    }
}


