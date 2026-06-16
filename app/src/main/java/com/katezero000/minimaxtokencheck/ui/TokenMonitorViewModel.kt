package com.katezero000.minimaxtokencheck.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.katezero000.minimaxtokencheck.data.AppDatabase
import com.katezero000.minimaxtokencheck.data.UsageRepository
import com.katezero000.minimaxtokencheck.data.UsageSnapshot
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private const val DEFAULT_REFRESH_MINUTES_TEXT = "15"
private const val DEFAULT_REFRESH_MINUTES = 15L

class TokenMonitorViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = UsageRepository(AppDatabase.getInstance(application).usageSnapshotDao())

    private val _uiState = MutableStateFlow(TokenMonitorUiState())
    val uiState: StateFlow<TokenMonitorUiState> = _uiState.asStateFlow()

    private var monitorJob: Job? = null
    private val formatter = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())

    init {
        loadHistory()
    }

    fun updateApiKey(value: String) {
        _uiState.update { it.copy(apiKey = value.trim()) }
    }

    fun updateRefreshMinutes(value: String) {
        _uiState.update { it.copy(refreshMinutes = value.filter { c -> c.isDigit() }) }
    }

    fun updateHistoryQuery(value: String) {
        _uiState.update { state ->
            val filtered = state.history.filter { formatter.format(Date(it.createdAtMillis)).contains(value) }
            state.copy(historyQuery = value, filteredHistory = filtered)
        }
    }

    fun startMonitoring() {
        val state = uiState.value
        if (state.apiKey.isBlank()) {
            _uiState.update { it.copy(error = "请先输入密钥") }
            return
        }
        monitorJob?.cancel()
        monitorJob = viewModelScope.launch {
            while (isActive) {
                refreshNow()
                val refreshMinutes =
                    uiState.value.refreshMinutes.toLongOrNull()?.coerceAtLeast(1L) ?: DEFAULT_REFRESH_MINUTES
                delay(refreshMinutes * 60_000L)
            }
        }
    }

    fun stopMonitoring() {
        monitorJob?.cancel()
    }

    fun refreshNow() {
        val apiKey = uiState.value.apiKey
        if (apiKey.isBlank()) {
            _uiState.update { it.copy(error = "请先输入密钥") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isRefreshing = true, error = null) }
            runCatching {
                repository.refresh(apiKey)
            }.onSuccess {
                loadHistory()
            }.onFailure { throwable ->
                _uiState.update {
                    it.copy(isRefreshing = false, error = throwable.message ?: "刷新失败")
                }
            }
        }
    }

    private fun loadHistory() {
        viewModelScope.launch {
            val history = repository.history()
            val query = uiState.value.historyQuery
            val filtered = if (query.isBlank()) history else history.filter {
                formatter.format(Date(it.createdAtMillis)).contains(query)
            }
            _uiState.update {
                it.copy(
                    isRefreshing = false,
                    latest = history.firstOrNull(),
                    history = history,
                    filteredHistory = filtered
                )
            }
        }
    }
}

data class TokenMonitorUiState(
    val apiKey: String = "",
    val refreshMinutes: String = DEFAULT_REFRESH_MINUTES_TEXT,
    val historyQuery: String = "",
    val latest: UsageSnapshot? = null,
    val history: List<UsageSnapshot> = emptyList(),
    val filteredHistory: List<UsageSnapshot> = emptyList(),
    val isRefreshing: Boolean = false,
    val error: String? = null
)
