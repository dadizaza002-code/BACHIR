package com.example.util

import android.content.Context
import android.net.Uri
import com.example.data.local.StationeryItem
import java.io.BufferedReader
import java.io.InputStreamReader

object ExcelImportUtil {

    /**
     * Parses a CSV / Excel exported text file from a Uri into a list of StationeryItem objects.
     */
    fun parseProductsFromUri(context: Context, uri: Uri): List<StationeryItem> {
        val items = mutableListOf<StationeryItem>()

        try {
            context.contentResolver.openInputStream(uri)?.use { inputStream ->
                val reader = BufferedReader(InputStreamReader(inputStream, "UTF-8"))
                var line: String?

                var lineIndex = 0
                while (reader.readLine().also { line = it } != null) {
                    val rawLine = line?.trim() ?: continue
                    if (rawLine.isEmpty()) continue

                    // Determine delimiter: comma, semicolon, or tab
                    val delimiter = when {
                        rawLine.contains("\t") -> "\t"
                        rawLine.contains(";") -> ";"
                        else -> ","
                    }

                    val tokens = rawLine.split(delimiter).map { it.trim().removeSurrounding("\"") }

                    // Skip header row if present
                    if (lineIndex == 0 && isHeaderRow(tokens)) {
                        lineIndex++
                        continue
                    }

                    // Parse line tokens: Barcode, Name, Price, ImageUrl (optional)
                    if (tokens.size >= 2) {
                        var barcode = ""
                        var name = ""
                        var price = 0.0
                        var imageUrl = ""

                        if (tokens.size >= 3) {
                            // Column format: [Barcode, Name, Price] or [Name, Barcode, Price]
                            if (tokens[0].all { it.isDigit() || it == '-' || it == '_' } && tokens[0].length >= 3) {
                                barcode = tokens[0]
                                name = tokens[1]
                                price = tokens[2].toDoubleOrNull() ?: 0.0
                            } else {
                                name = tokens[0]
                                barcode = tokens[1]
                                price = tokens[2].toDoubleOrNull() ?: 0.0
                            }
                            if (tokens.size >= 4) {
                                imageUrl = tokens[3]
                            }
                        } else if (tokens.size == 2) {
                            // Column format: [Barcode, Name] or [Name, Barcode]
                            if (tokens[0].all { it.isDigit() }) {
                                barcode = tokens[0]
                                name = tokens[1]
                            } else {
                                name = tokens[0]
                                barcode = tokens[1]
                            }
                        }

                        if (barcode.isBlank()) {
                            barcode = "629" + (100000000..999999999).random()
                        }

                        if (name.isNotBlank()) {
                            items.add(
                                StationeryItem(
                                    productCode = "P${System.currentTimeMillis()}",
                                    barcode = barcode,
                                    name = name,
                                    price = price,
                                    imageUrl = imageUrl
                                )
                            )
                        }
                    }

                    lineIndex++
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        return items
    }

    private fun isHeaderRow(tokens: List<String>): Boolean {
        val firstToken = tokens.firstOrNull()?.lowercase() ?: return false
        return firstToken.contains("barcode") ||
                firstToken.contains("كود") ||
                firstToken.contains("اسم") ||
                firstToken.contains("الاسم") ||
                firstToken.contains("بار") ||
                firstToken.contains("سعر") ||
                firstToken.contains("price") ||
                firstToken.contains("name")
    }
}
