package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "stationery_items")
data class StationeryItem(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val productCode: String,
    val barcode: String,
    val name: String,
    val price: Double,
    val imageUrl: String = ""
)