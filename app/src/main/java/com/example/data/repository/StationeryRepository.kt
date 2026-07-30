package com.example.data.repository

import com.example.data.local.StationeryDao
import com.example.data.local.StationeryItem
import kotlinx.coroutines.flow.Flow

class StationeryRepository(private val dao: StationeryDao) {

    val allItems: Flow<List<StationeryItem>> = dao.getAllItems()

    fun searchItems(query: String): Flow<List<StationeryItem>> {
        return if (query.isBlank()) {
            dao.getAllItems()
        } else {
            dao.searchItems(query)
        }
    }

    suspend fun findByBarcode(barcode: String): StationeryItem? {
        return dao.getItemByBarcode(barcode)
    }

    suspend fun insert(item: StationeryItem): Long {
        return dao.insertItem(item)
    }

    suspend fun insertAll(items: List<StationeryItem>) {
        dao.insertAll(items)
    }

    suspend fun update(item: StationeryItem) {
        dao.updateItem(item)
    }

    suspend fun delete(item: StationeryItem) {
        dao.deleteItem(item)
    }
}
