package com.example.packperfect.data

import androidx.room.Entity
import androidx.room.PrimaryKey

// stores packing items for each trip
@Entity(tableName = "packing_items")
data class PackingItem(
    @PrimaryKey(true)
    val id: Int = 0,
    val tripId: Int,
    val itemName: String,
    val quantity: Int,
    val category: String,
    val isPacked: Boolean = false,
    val photoPath: String? = null
)