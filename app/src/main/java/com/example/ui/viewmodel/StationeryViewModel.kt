package com.example.ui.viewmodel

import android.app.Application
import android.content.Context
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.local.StationeryItem
import com.example.data.repository.StationeryRepository
import com.example.util.ExcelImportUtil
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class StationeryViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: StationeryRepository

    val searchQuery = MutableStateFlow("")

    var activeScannedItem = MutableStateFlow<StationeryItem?>(null)
        private set

    var unmatchedBarcode = MutableStateFlow<String?>(null)
        private set

    var showAllProductsMode = MutableStateFlow(false)
        private set

    @OptIn(ExperimentalCoroutinesApi::class)
    val stationeryItems: StateFlow<List<StationeryItem>>

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    var isAddEditOpen = MutableStateFlow(false)
        private set

    var itemToEdit = MutableStateFlow<StationeryItem?>(null)
        private set

    var prefilledBarcode = MutableStateFlow<String?>(null)
        private set

    var isScannerOpen = MutableStateFlow(true)
        private set

    init {
        val database = AppDatabase.getDatabase(application, viewModelScope)
        repository = StationeryRepository(database.stationeryDao())

        stationeryItems = searchQuery
            .flatMapLatest { query ->
                repository.searchItems(query)
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = emptyList()
            )
    }

    fun onSearchQueryChanged(query: String) {
        searchQuery.value = query
        val trimmed = query.trim()

        if (trimmed.isEmpty()) {
            activeScannedItem.value = null
            unmatchedBarcode.value = null
        } else {
            val match = stationeryItems.value.find { it.barcode == trimmed }
            if (match != null) {
                activeScannedItem.value = match
                unmatchedBarcode.value = null
            }
        }
    }

    fun onBarcodeRead(barcode: String) {
        val trimmed = barcode.trim()
        if (trimmed.isEmpty()) return

        val match = stationeryItems.value.find { it.barcode == trimmed }

        if (match != null) {
            activeScannedItem.value = match
            unmatchedBarcode.value = null
            _toastMessage.value = "تم العثور على المنتج: ${match.name}"
        } else {
            activeScannedItem.value = null
            unmatchedBarcode.value = trimmed
            _toastMessage.value = "الباركود ($trimmed) غير مسجل"
        }

        showAllProductsMode.value = false
    }

    fun setScannedProduct(item: StationeryItem) {
        activeScannedItem.value = item
        unmatchedBarcode.value = null
        showAllProductsMode.value = false
    }

    fun clearActiveScannedProduct() {
        activeScannedItem.value = null
        unmatchedBarcode.value = null
        searchQuery.value = ""
    }

    fun toggleShowAllProducts(show: Boolean? = null) {
        showAllProductsMode.value = show ?: !showAllProductsMode.value
    }

    fun openAddProductDialog(
        item: StationeryItem? = null,
        initialBarcode: String? = null
    ) {
        itemToEdit.value = item
        prefilledBarcode.value = initialBarcode
        isAddEditOpen.value = true
    }

    fun closeAddProductDialog() {
        isAddEditOpen.value = false
        itemToEdit.value = null
        prefilledBarcode.value = null
    }

    fun openScanner() {
        isScannerOpen.value = true
    }

    fun closeScanner() {
        isScannerOpen.value = false
    }

    fun clearToastMessage() {
        _toastMessage.value = null
    }

    fun saveProduct(
        productCode: String,
        barcode: String,
        name: String,
        price: Double,
        imageUrl: String
    ) {
        viewModelScope.launch {

            val existing = itemToEdit.value

            if (existing != null) {

                val updated = existing.copy(
                    productCode = productCode,
                    barcode = barcode,
                    name = name,
                    price = price,
                    imageUrl = imageUrl
                )

                repository.update(updated)
                activeScannedItem.value = updated
                unmatchedBarcode.value = null
                _toastMessage.value = "تم تعديل بيانات المنتج بنجاح"

            } else {

                val newItem = StationeryItem(
                    productCode = productCode,
                    barcode = barcode,
                    name = name,
                    price = price,
                    imageUrl = imageUrl
                )

                repository.insert(newItem)
                activeScannedItem.value = newItem
                unmatchedBarcode.value = null
                _toastMessage.value = "تمت إضافة المنتج بنجاح"
            }

            closeAddProductDialog()
        }
    }

    fun deleteProduct(item: StationeryItem) {
        viewModelScope.launch {
            repository.delete(item)
            _toastMessage.value = "تم حذف المنتج"
        }
    }

    fun importProductsFromExcel(context: Context, uri: Uri) {
        viewModelScope.launch {
            val items = ExcelImportUtil.parseProductsFromUri(context, uri)

            if (items.isNotEmpty()) {
                repository.insertAll(items)
                _toastMessage.value = "تم استيراد ${items.size} منتج"
            } else {
                _toastMessage.value = "لم يتم العثور على منتجات للاستيراد"
            }
        }
    }
}