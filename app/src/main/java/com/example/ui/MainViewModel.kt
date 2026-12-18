package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.example.data.BoxMatchChecker
import com.example.data.BoxMatchReport
import com.example.data.DeviceInfoProvider
import com.example.data.ImeiAnalysisResult
import com.example.data.ImeiValidator
import com.example.data.RealDeviceInfo
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

enum class AppTab(val route: String) {
    CHECKER("checker"),
    RECORDS("records"),
    CHECKLIST("checklist"),
    DEVICE("device")
}

enum class CheckerMode {
    SINGLE,
    BOX_MATCH
}

data class HistoryEntry(
    val digits: String,
    val isValid: Boolean
)

data class MainUiState(
    val currentTab: AppTab = AppTab.CHECKER,
    val checkerMode: CheckerMode = CheckerMode.SINGLE,
    val showGuide: Boolean = false,
    val imeiInput: String = "",
    val analysisResult: ImeiAnalysisResult? = null,
    val showLuhnMath: Boolean = false,
    val history: List<HistoryEntry> = emptyList(),
    val matchPhone1: String = "",
    val matchPhone2: String = "",
    val matchBox1: String = "",
    val matchBox2: String = "",
    val matchReport: BoxMatchReport? = null,
    val pendingPrefillImei: String? = null,
    val pendingPrefillImei2: String = "",
    val deviceInfo: RealDeviceInfo? = null
)

class MainViewModel @JvmOverloads constructor(application: Application) : AndroidViewModel(application) {

    private val _uiState = MutableStateFlow(
        MainUiState(deviceInfo = DeviceInfoProvider.load(application))
    )
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    fun selectTab(tab: AppTab) {
        _uiState.update { it.copy(currentTab = tab, showGuide = false) }
    }

    fun selectCheckerMode(mode: CheckerMode) {
        _uiState.update { it.copy(checkerMode = mode) }
    }

    fun setShowGuide(show: Boolean) {
        _uiState.update { it.copy(showGuide = show) }
    }

    fun openSaveRecordWithImei(imei1: String, imei2: String = "") {
        _uiState.update {
            it.copy(
                currentTab = AppTab.RECORDS,
                showGuide = false,
                pendingPrefillImei = imei1,
                pendingPrefillImei2 = imei2
            )
        }
    }

    fun consumePendingPrefill() {
        _uiState.update { it.copy(pendingPrefillImei = null, pendingPrefillImei2 = "") }
    }

    fun updateMatchPhone1(raw: String) {
        _uiState.update { it.copy(matchPhone1 = ImeiValidator.sanitizeInput(raw), matchReport = null) }
    }

    fun updateMatchPhone2(raw: String) {
        _uiState.update { it.copy(matchPhone2 = ImeiValidator.sanitizeInput(raw), matchReport = null) }
    }

    fun updateMatchBox1(raw: String) {
        _uiState.update { it.copy(matchBox1 = ImeiValidator.sanitizeInput(raw), matchReport = null) }
    }

    fun updateMatchBox2(raw: String) {
        _uiState.update { it.copy(matchBox2 = ImeiValidator.sanitizeInput(raw), matchReport = null) }
    }

    fun runBoxMatchCheck() {
        _uiState.update { state ->
            state.copy(
                matchReport = BoxMatchChecker.evaluate(
                    rawPhone1 = state.matchPhone1,
                    rawPhone2 = state.matchPhone2,
                    rawBox1 = state.matchBox1,
                    rawBox2 = state.matchBox2
                )
            )
        }
    }

    fun clearBoxMatch() {
        _uiState.update {
            it.copy(
                matchPhone1 = "",
                matchPhone2 = "",
                matchBox1 = "",
                matchBox2 = "",
                matchReport = null
            )
        }
    }

    fun onImeiInputChange(rawValue: String) {
        val cleaned = ImeiValidator.sanitizeInput(rawValue)
        _uiState.update { state ->
            // Clear stale error result as soon as the user starts typing a new number
            val autoResult = if (cleaned.length == 15) {
                ImeiValidator.analyze(cleaned)
            } else {
                null
            }
            val updatedHistory = if (autoResult != null && autoResult.isValidLength) {
                addToHistory(state.history, autoResult.cleanedDigits, autoResult.isLuhnValid)
            } else {
                state.history
            }
            state.copy(
                imeiInput = cleaned,
                analysisResult = autoResult,
                showLuhnMath = if (autoResult == null) false else state.showLuhnMath,
                history = updatedHistory
            )
        }
    }

    fun pasteImei(rawClipboard: String) {
        val cleaned = ImeiValidator.sanitizeInput(rawClipboard)
        if (cleaned.isNotEmpty()) {
            onImeiInputChange(cleaned)
            if (cleaned.length != 15) {
                analyzeCurrentInput()
            }
        }
    }

    fun analyzeCurrentInput() {
        _uiState.update { state ->
            val result = ImeiValidator.analyze(state.imeiInput)
            val updatedHistory = if (result.isValidLength) {
                addToHistory(state.history, result.cleanedDigits, result.isLuhnValid)
            } else {
                state.history
            }
            state.copy(
                analysisResult = result,
                history = updatedHistory
            )
        }
    }

    fun selectHistoryItem(digits: String) {
        onImeiInputChange(digits)
    }

    fun clearInput() {
        _uiState.update {
            it.copy(
                imeiInput = "",
                analysisResult = null,
                showLuhnMath = false
            )
        }
    }

    fun toggleLuhnMath() {
        _uiState.update { it.copy(showLuhnMath = !it.showLuhnMath) }
    }

    fun refreshDeviceInfo() {
        val info = DeviceInfoProvider.load(getApplication())
        _uiState.update { it.copy(deviceInfo = info) }
    }

    private fun addToHistory(
        current: List<HistoryEntry>,
        digits: String,
        isValid: Boolean
    ): List<HistoryEntry> {
        val withoutDuplicate = current.filterNot { it.digits == digits }
        return (listOf(HistoryEntry(digits, isValid)) + withoutDuplicate).take(5)
    }
}
