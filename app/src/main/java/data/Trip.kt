package com.example.packperfect.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "trips")
data class Trip(
    @PrimaryKey(true)
    val id: Int = 0,
    val tripName: String,
    val destination: String,
    val departureDate: String,
    val returnDate: String
)