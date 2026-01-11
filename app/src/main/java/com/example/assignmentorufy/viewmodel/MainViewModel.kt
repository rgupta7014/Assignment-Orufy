package com.example.assignmentorufy.viewmodel

import android.util.Patterns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.assignmentorufy.data.HistoryDao
import com.example.assignmentorufy.data.HistoryEntity
import com.example.assignmentorufy.data.RetrofitInstance
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class MainViewModel(private val historyDao: HistoryDao) : ViewModel() {

    val historyList = historyDao.getAllHistory()

    private val _urlInput = MutableStateFlow("")
    val urlInput = _urlInput.asStateFlow()

    fun updateUrlInput(input: String) {
        _urlInput.value = input
    }

    fun validateAndProcessUrl(input: String): String? {
        var processedUrl = input.trim()
        if (processedUrl.isEmpty()) return null

        if (!processedUrl.startsWith("http://") && !processedUrl.startsWith("https://")) {
            processedUrl = "https://$processedUrl"
        }

        return if (Patterns.WEB_URL.matcher(processedUrl).matches()) processedUrl else null
    }

    fun saveUrlToHistory(validUrl: String) {
        val timeStamp = SimpleDateFormat("hh:mm a, dd MMM yy", Locale.getDefault()).format(Date())
        viewModelScope.launch {
            historyDao.insert(HistoryEntity(url = validUrl, timestamp = timeStamp))
        }
    }

    fun clearHistory() {
        viewModelScope.launch { historyDao.deleteAll() }
    }

    fun uploadHistory(onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            try {
                val currentList = historyList.firstOrNull() ?: emptyList()
                if (currentList.isNotEmpty()) {
                    RetrofitInstance.api.uploadHistory(currentList)
                    onResult(true)
                } else {
                    onResult(false)
                }
            } catch (e: Exception) {
                e.printStackTrace()
                onResult(false)
            }
        }
    }
}