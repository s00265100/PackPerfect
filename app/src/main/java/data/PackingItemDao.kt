package com.example.packperfect.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import androidx.room.Delete

@Dao
interface PackingItemDao {

    @Insert
    suspend fun insert(item: PackingItem)

    // gets packing items for the selected trip
    @Query("SELECT * FROM packing_items WHERE tripId = :tripId ORDER BY id DESC")
    suspend fun getPackingItems(tripId: Int): List<PackingItem>

    @Update
    suspend fun update(item: PackingItem)

    @Delete
    suspend fun delete(item: PackingItem)
    @Query("SELECT * FROM packing_items")
    suspend fun getAllPackingItems(): List<PackingItem>
    // delete all packing items belonging to a trip
    @Query("DELETE FROM packing_items WHERE tripId = :tripId")
    suspend fun deleteItemsByTripId(tripId: Int)
}