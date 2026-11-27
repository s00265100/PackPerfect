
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

// This is the main activity of my PackPerfect
// It starts the app and displays the home scree
class MainActivity : ComponentActivity() {
    private val tripViewModel: TripViewModel by viewModels()
    private val packingItemViewModel: PackingItemViewModel by viewModels()
    // This function runs when my app is opened.
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Allows my app to draw behind the system bars.
        enableEdgeToEdge()

        // set up UI
        setContent {
            PackPerfectTheme {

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

                            HomeScreen(
                                trips = trips,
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
                            route = "${PackPerfectScreen.TripDetails.name}/{tripId}",
                            arguments = listOf(
                                navArgument("tripId") {
                                    type = NavType.IntType
                                }
                            )
                        )
                        { backStackEntry ->

                            val tripId = backStackEntry.arguments?.getInt("tripId")

                            val trips by tripViewModel.trips.collectAsStateWithLifecycle()

                            val selectedTrip = trips.find { trip -> trip.id == tripId }

                            if (selectedTrip != null) {
                                TripDetailsScreen(
                                    trip = selectedTrip,
                                    onPackingListClicked = {
                                        navController.navigate(
                                            "${PackPerfectScreen.PackingList.name}/${selectedTrip.id}"
                                        )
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
                                    packingItems = packingItems,
                                    onAddItemClicked = {
                                        navController.navigate(
                                            "${PackPerfectScreen.AddItem.name}/$tripId"
                                        )
                                    },
                                    onItemChecked = { item ->
                                        packingItemViewModel.updateItem(item)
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
    onAddTripButtonClicked: () -> Unit = {},
    onTripClicked: (Trip) -> Unit = {},
    modifier: Modifier = Modifier
) {

    // Column arranges all my screen content vertically.
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {

        // Displays the name of my app.
        Text(
            text = "PackPerfect",
            style = MaterialTheme.typography.headlineLarge
        )

        // Displays a short description of my app.
        Text(
            text = "Your Smart Travel Packing Planner"
        )

        // Adds space between the title and trips section.
        Spacer(modifier = Modifier.height(24.dp))

        // Displays the heading for my saved trips.
        Text(
            text = "My Trips",
            style = MaterialTheme.typography.titleLarge
        )

        // Adds space before the trip card.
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
                    onTripClicked = { onTripClicked(trip) }
                )
                Spacer(modifier = Modifier.height(8.dp))
            }
        }

        // Adds space between the trip card and button.
        Spacer(modifier = Modifier.height(24.dp))

        // Displays a button for adding a new trip.
        // I will add the button functionality later.
        Button(
            onClick = onAddTripButtonClicked,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(text = "Add Trip")
        }
    }
}

// This function displays information about a trip.
// I can reuse this card when I add more trips later.
@Composable
fun TripCard(
    trip: Trip,
    onTripClicked: () -> Unit
) {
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

            Text(text = "Packing progress: 0%")
        }
    }
}

// This function lets me preview my home screen
// in Android Studio without running an emulator.
@Preview(showBackground = true)
@Composable
fun HomeScreenPreview() {

    // Applies my app theme to the preview.
    PackPerfectTheme {

        // Displays my home screen in the preview.
        HomeScreen()
    }
}
