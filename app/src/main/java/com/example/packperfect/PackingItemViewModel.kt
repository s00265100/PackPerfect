package com.example.packperfect

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.packperfect.data.PackPerfectDatabase
import com.example.packperfect.data.PackingItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class PackingItemViewModel(application: Application) :
    AndroidViewModel(application) {

    private val database = PackPerfectDatabase.getDatabase(application)
    private val packingItemDao = database.packingItemDao()

    private val _packingItems =
        MutableStateFlow<List<PackingItem>>(emptyList())

    val packingItems: StateFlow<List<PackingItem>> =
        _packingItems.asStateFlow()

    // load items for selected trip
    fun loadPackingItems(tripId: Int) {
        viewModelScope.launch {
            _packingItems.value = packingItemDao.getPackingItems(tripId)
        }
    }

    // add new item
    fun addItem(item: PackingItem) {
        viewModelScope.launch {
            packingItemDao.insert(item)
            _packingItems.value =
                packingItemDao.getPackingItems(item.tripId)
        }
    }

    // update packing item
    fun updateItem(item: PackingItem) {
        viewModelScope.launch {
            packingItemDao.update(item)
            _packingItems.value =
                packingItemDao.getPackingItems(item.tripId)
        }
    }

    // delete packing item
    fun deleteItem(item: PackingItem) {
        viewModelScope.launch {
            packingItemDao.delete(item)
            _packingItems.value =
                packingItemDao.getPackingItems(item.tripId)
        }
    }
}