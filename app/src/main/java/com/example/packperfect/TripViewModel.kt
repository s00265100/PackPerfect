package com.example.packperfect

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.packperfect.data.PackPerfectDatabase
import com.example.packperfect.data.Trip
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class TripViewModel(application: Application) : AndroidViewModel(application) {

    // connect to databas
    private val database = PackPerfectDatabase.getDatabase(application)
    private val tripDao = database.tripDao()
    private val packingItemDao = database.packingItemDao()

    // state flow
    private val _trips = MutableStateFlow<List<Trip>>(emptyList())
    val trips: StateFlow<List<Trip>> = _trips.asStateFlow()

    init {
        loadTrips()
    }

    // load saved trips
    private fun loadTrips() {
        viewModelScope.launch {
            _trips.value = tripDao.getAllTrips()
        }
    }

    // save new trip
    fun addTrip(trip: Trip) {
        viewModelScope.launch {
            tripDao.insert(trip)
            _trips.value = tripDao.getAllTrips()
        }
    }
    // update existing trip
    fun updateTrip(trip: Trip) {
        viewModelScope.launch {
            tripDao.update(trip)
            _trips.value = tripDao.getAllTrips()
        }
    }
    // delete trip and its packing items
    fun deleteTrip(trip: Trip) {
        viewModelScope.launch {
            packingItemDao.deleteItemsByTripId(trip.id)
            tripDao.delete(trip)
            _trips.value = tripDao.getAllTrips()
        }
    }
}