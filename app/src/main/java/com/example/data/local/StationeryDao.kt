package com.example.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface StationeryDao {

    @Query("SELECT * FROM stationery_items ORDER BY id DESC")
    fun getAllItems(): Flow<List<StationeryItem>>

    @Query("""
        SELECT * FROM stationery_items
        WHERE
            name LIKE '%' || :query || '%'
            OR barcode LIKE '%' || :query || '%'
            OR productCode LIKE '%' || :query || '%'
        ORDER BY name ASC
    """)
    fun searchItems(query: String): Flow<List<StationeryItem>>

    @Query("SELECT * FROM stationery_items WHERE barcode = :barcode LIMIT 1")
    suspend fun getItemByBarcode(barcode: String): StationeryItem?

    @Query("SELECT * FROM stationery_items WHERE productCode = :productCode LIMIT 1")
    suspend fun getItemByProductCode(productCode: String): StationeryItem?

    @Query("SELECT COUNT(*) FROM stationery_items")
    suspend fun getItemCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertItem(item: StationeryItem): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<StationeryItem>)

    @Update
    suspend fun updateItem(item: StationeryItem)

    @Delete
    suspend fun deleteItem(item: StationeryItem)
}