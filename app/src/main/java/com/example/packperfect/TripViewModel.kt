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
}