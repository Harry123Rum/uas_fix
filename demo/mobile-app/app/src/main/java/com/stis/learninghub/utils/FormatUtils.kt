package com.stis.learninghub.utils

import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.*

object FormatUtils {
    
    // Format currency
    fun formatPrice(price: Double): String {
        val formatter = NumberFormat.getCurrencyInstance(Locale("id", "ID"))
        return formatter.format(price)
    }
    
    // Format date from ISO format
    fun formatDate(dateString: String): String {
        return try {
            val inputFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault())
            val outputFormat = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale("id", "ID"))
            val date = inputFormat.parse(dateString)
            date?.let { outputFormat.format(it) } ?: dateString
        } catch (e: Exception) {
            dateString
        }
    }
    
    // Format date only
    fun formatDateOnly(dateString: String): String {
        return try {
            val inputFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault())
            val outputFormat = SimpleDateFormat("dd MMM yyyy", Locale("id", "ID"))
            val date = inputFormat.parse(dateString)
            date?.let { outputFormat.format(it) } ?: dateString
        } catch (e: Exception) {
            dateString
        }
    }
    
    // Format date time (alias for formatDate for consistency)
    fun formatDateTime(dateString: String?): String {
        if (dateString.isNullOrBlank()) return "-"
        return try {
            // Try multiple formats
            val inputFormats = listOf(
                SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault()),
                SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()),
                SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            )
            val outputFormat = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale("id", "ID"))
            
            for (inputFormat in inputFormats) {
                try {
                    val date = inputFormat.parse(dateString)
                    return date?.let { outputFormat.format(it) } ?: dateString
                } catch (e: Exception) {
                    continue
                }
            }
            dateString
        } catch (e: Exception) {
            dateString
        }
    }
    
    // Payment status color helper
    fun getPaymentStatusColor(status: String): Int {
        return when (status) {
            "PENDING" -> android.R.color.holo_orange_light
            "UPLOADED" -> android.R.color.holo_blue_light
            "VERIFIED" -> android.R.color.holo_green_light
            "REJECTED" -> android.R.color.holo_red_light
            else -> android.R.color.darker_gray
        }
    }
    
    // Payment status text
    fun getPaymentStatusText(status: String): String {
        return when (status) {
            "PENDING" -> "Menunggu Upload"
            "UPLOADED" -> "Menunggu Verifikasi"
            "VERIFIED" -> "Terverifikasi"
            "REJECTED" -> "Ditolak"
            else -> status
        }
    }
}
