package com.example.packperfect

import org.junit.Test
import org.junit.Assert.*
import com.example.packperfect.data.PackingItem

/**
 * Example local unit test, which will execute on the development machine (host).
 *
 * See [testing documentation](http://d.android.com/tools/testing).
 */
class ExampleUnitTest {

    @Test
    fun emptyPackingList_returnsZero() {
        val progress = calculatePackingProgress(emptyList())

        assertEquals(0, progress)
    }

    @Test
    fun halfPackedItems_returnsFifty() {
        val items = listOf(
            PackingItem(
                tripId = 1,
                itemName = "Passport",
                quantity = 1,
                category = "Essential",
                isPacked = true
            ),
            PackingItem(
                tripId = 1,
                itemName = "Charger",
                quantity = 1,
                category = "Essential",
                isPacked = false
            )
        )

        assertEquals(50, calculatePackingProgress(items))
    }

    @Test
    fun noPackedItems_returnsZero() {
        val items = listOf(
            PackingItem(
                tripId = 1,
                itemName = "Passport",
                quantity = 1,
                category = "Essential",
                isPacked = false
            ),
            PackingItem(
                tripId = 1,
                itemName = "Charger",
                quantity = 1,
                category = "Essential",
                isPacked = false
            )
        )

        assertEquals(0, calculatePackingProgress(items))
    }

    @Test
    fun allPackedItems_returnsHundred() {
        val items = listOf(
            PackingItem(
                tripId = 1,
                itemName = "Passport",
                quantity = 1,
                category = "Essential",
                isPacked = true
            ),
            PackingItem(
                tripId = 1,
                itemName = "Charger",
                quantity = 1,
                category = "Essential",
                isPacked = true
            )
        )

        assertEquals(100, calculatePackingProgress(items))
    }
}