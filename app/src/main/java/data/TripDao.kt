package com.example.packperfect.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import androidx.room.Delete

@Dao
interface TripDao {

    // save trip
    @Insert
    suspend fun insert(trip: Trip)

    // get saved tripss
    @Query("SELECT * FROM trips ORDER BY id DESC")
    suspend fun getAllTrips(): List<Trip>

    // edit trip
    @Update
    suspend fun update(trip: Trip)

    // delete trip
    @Delete
    suspend fun delete(trip: Trip)
}