package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ChecklistState
import com.example.data.ChecklistType
import com.example.data.ImeiAnalysisResult
import com.example.data.ImeiHistoryItem
import com.example.data.PhoneRecord
import com.example.data.RecordStatus
import com.example.data.VaultRepository
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface VaultUiState<out T> {
    data object Loading : VaultUiState<Nothing>
    data class Success<T>(val data: T) : VaultUiState<T>
    data class Error(val message: String) : VaultUiState<Nothing>
}

sealed interface VaultEvent {
    data class Message(val text: String) : VaultEvent
}

class VaultViewModel(
    private val repository: VaultRepository,
    private val currentUserId: String
) : ViewModel() {

    private val _events = MutableSharedFlow<VaultEvent>()
    val events: SharedFlow<VaultEvent> = _events.asSharedFlow()

    private val _isSaving = MutableStateFlow(false)
    val isSaving: StateFlow<Boolean> = _isSaving.asStateFlow()

    val recordsState: StateFlow<VaultUiState<List<PhoneRecord>>> =
        repository.observePhoneRecords(currentUserId)
            .map<List<PhoneRecord>, VaultUiState<List<PhoneRecord>>> { VaultUiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val root = firestoreError ?: error
                Log.w(TAG, "Error observing phone records", root)
                emit(VaultUiState.Error("ফোন রেকর্ড লোড করা যায়নি: ${root.message ?: "নেটওয়ার্ক সমস্যা"}"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = VaultUiState.Loading
            )

    val historyState: StateFlow<VaultUiState<List<ImeiHistoryItem>>> =
        repository.observeHistory(currentUserId)
            .map<List<ImeiHistoryItem>, VaultUiState<List<ImeiHistoryItem>>> { VaultUiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val root = firestoreError ?: error
                Log.w(TAG, "Error observing history", root)
                emit(VaultUiState.Error("হিস্ট্রি লোড করা যায়নি: ${root.message ?: "নেটওয়ার্ক সমস্যা"}"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = VaultUiState.Loading
            )

    val checklistsState: StateFlow<VaultUiState<Map<ChecklistType, ChecklistState>>> =
        repository.observeChecklistStates(currentUserId)
            .map<Map<ChecklistType, ChecklistState>, VaultUiState<Map<ChecklistType, ChecklistState>>> {
                VaultUiState.Success(it)
            }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val root = firestoreError ?: error
                Log.w(TAG, "Error observing checklists", root)
                emit(VaultUiState.Error("চেকলিস্ট লোড করা যায়নি: ${root.message ?: "নেটওয়ার্ক সমস্যা"}"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = VaultUiState.Loading
            )

    fun saveRecord(record: PhoneRecord, onSuccess: (savedRecordId: String) -> Unit = {}) {
        viewModelScope.launch {
            _isSaving.value = true
            val result = repository.savePhoneRecord(record)
            _isSaving.value = false
            result.onSuccess { savedId ->
                _events.emit(
                    VaultEvent.Message(
                        if (record.id.isBlank()) "ফোনের রেকর্ড নিরাপদে সংরক্ষিত হয়েছে"
                        else "ফোনের রেকর্ড আপডেট করা হয়েছে"
                    )
                )
                onSuccess(savedId)
            }.onFailure { err ->
                _events.emit(VaultEvent.Message(err.message ?: "সংরক্ষণ করা যায়নি"))
            }
        }
    }

    fun toggleRecordStatus(record: PhoneRecord) {
        val next = if (record.parsedStatus == RecordStatus.SAFE) RecordStatus.LOST else RecordStatus.SAFE
        viewModelScope.launch {
            repository.updateRecordStatus(record.id, next)
                .onSuccess {
                    _events.emit(
                        VaultEvent.Message(
                            if (next == RecordStatus.LOST) "ফোনটি 'হারিয়েছে / চুরি' হিসেবে চিহ্নিত হয়েছে"
                            else "ফোনটি 'নিরাপদ' হিসেবে আপডেট হয়েছে"
                        )
                    )
                }
                .onFailure { err ->
                    _events.emit(VaultEvent.Message(err.message ?: "স্ট্যাটাস বদলানো যায়নি"))
                }
        }
    }

    fun deleteRecord(recordId: String) {
        viewModelScope.launch {
            repository.deletePhoneRecord(recordId)
                .onSuccess { _events.emit(VaultEvent.Message("রেকর্ড মুছে ফেলা হয়েছে")) }
                .onFailure { err -> _events.emit(VaultEvent.Message(err.message ?: "মুছে ফেলা যায়নি")) }
        }
    }

    fun logHistory(result: ImeiAnalysisResult, sourceLabel: String = "যাচাই") {
        if (!result.isValidLength) return
        viewModelScope.launch {
            repository.upsertHistory(result, sourceLabel)
        }
    }

    fun deleteHistoryItem(historyId: String) {
        viewModelScope.launch {
            repository.deleteHistoryItem(historyId)
                .onSuccess { _events.emit(VaultEvent.Message("হিস্ট্রি থেকে মুছে ফেলা হয়েছে")) }
                .onFailure { err -> _events.emit(VaultEvent.Message(err.message ?: "মুছে ফেলা যায়নি")) }
        }
    }

    fun toggleChecklistStep(
        type: ChecklistType,
        stepId: String,
        currentState: ChecklistState?
    ) {
        val currentSteps = currentState?.completedStepIds.orEmpty().toMutableList()
        if (currentSteps.contains(stepId)) {
            currentSteps.remove(stepId)
        } else {
            currentSteps.add(stepId)
        }
        viewModelScope.launch {
            repository.saveChecklistProgress(type, currentSteps, caseNote = null)
                .onFailure { err ->
                    _events.emit(VaultEvent.Message(err.message ?: "চেকলিস্ট সেভ করা যায়নি"))
                }
        }
    }

    fun saveChecklistNote(
        type: ChecklistType,
        note: String,
        currentState: ChecklistState?
    ) {
        val steps = currentState?.completedStepIds.orEmpty()
        viewModelScope.launch {
            _isSaving.value = true
            repository.saveChecklistProgress(type, steps, caseNote = note)
                .onSuccess { _events.emit(VaultEvent.Message("GD / নোট নিরাপদে সংরক্ষিত হয়েছে")) }
                .onFailure { err -> _events.emit(VaultEvent.Message(err.message ?: "নোট সেভ করা যায়নি")) }
            _isSaving.value = false
        }
    }

    fun resetChecklist(type: ChecklistType) {
        viewModelScope.launch {
            repository.saveChecklistProgress(type, emptyList(), caseNote = "")
                .onSuccess { _events.emit(VaultEvent.Message("চেকলিস্ট রিসেট করা হয়েছে")) }
                .onFailure { err -> _events.emit(VaultEvent.Message(err.message ?: "রিসেট করা যায়নি")) }
        }
    }

    private companion object {
        const val TAG = "VaultViewModel"
    }
}
