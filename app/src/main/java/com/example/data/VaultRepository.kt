package com.example.data

import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class VaultRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {

    private fun requireUserId(expectedUserId: String? = null): String {
        val uid = auth.currentUser?.uid
            ?: throw IllegalStateException("রেকর্ড সংরক্ষণ করতে Google দিয়ে সাইন-ইন করুন।")
        if (expectedUserId != null && uid != expectedUserId) {
            throw IllegalStateException("অ্যাকাউন্ট পরিবর্তিত হয়েছে। অনুগ্রহ করে পুনরায় চেষ্টা করুন।")
        }
        return uid
    }

    // ---- Phone Records ----
    fun observePhoneRecords(userId: String): Flow<List<PhoneRecord>> = flow {
        val path = "users/$userId/phone_records"
        emitAll(
            db.collection("users").document(userId).collection("phone_records")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        PhoneRecord::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.updatedAt?.toDate()?.time ?: 0L }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun savePhoneRecord(record: PhoneRecord): Result<String> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/phone_records"
        return try {
            val uid = requireUserId()
            val label = record.deviceLabel.trim()
            val brand = record.brandModel.trim()
            val imei1 = record.imei1.filter { it.isDigit() }
            val imei2 = record.imei2.filter { it.isDigit() }
            val purchaseDate = record.purchaseDate.trim()
            val invoice = record.invoiceNumber.trim()
            val notes = record.notes.trim()

            require(label.isNotEmpty() && label.length <= 60) {
                "ফোনের নাম ১ থেকে ৬০ অক্ষরের মধ্যে হতে হবে।"
            }
            require(brand.length <= 80) { "মডেলের নাম সর্বোচ্চ ৮০ অক্ষর হতে পারে।" }
            require(imei1.length == 15) { "IMEI 1 অবশ্যই ঠিক ১৫ ডিজিটের হতে হবে।" }
            require(imei2.isEmpty() || imei2.length == 15) {
                "IMEI 2 খালি রাখুন অথবা ঠিক ১৫ ডিজিট লিখুন।"
            }
            require(purchaseDate.length <= 30) { "ক্রয়ের তারিখ সর্বোচ্চ ৩০ অক্ষর।" }
            require(invoice.length <= 60) { "ইনভয়েস নম্বর সর্বোচ্চ ৬০ অক্ষর।" }
            require(notes.length <= 300) { "নোট সর্বোচ্চ ৩০০ অক্ষর হতে পারে।" }

            val imei1Valid = ImeiValidator.analyze(imei1).isLuhnValid
            val imei2Valid = if (imei2.isNotEmpty()) ImeiValidator.analyze(imei2).isLuhnValid else false

            val collectionRef = db.collection("users").document(uid).collection("phone_records")
            val isNew = record.id.isBlank()
            val docRef = if (isNew) collectionRef.document() else collectionRef.document(record.id)
            docPath = docRef.path

            val safeStatus = RecordStatus.fromRaw(record.recordStatus).name

            if (isNew) {
                val payload = mapOf(
                    "userId" to uid,
                    "deviceLabel" to label,
                    "brandModel" to brand,
                    "imei1" to imei1,
                    "imei2" to imei2,
                    "imei1Valid" to imei1Valid,
                    "imei2Valid" to imei2Valid,
                    "purchaseDate" to purchaseDate,
                    "invoiceNumber" to invoice,
                    "notes" to notes,
                    "recordStatus" to safeStatus,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
            } else {
                val updates = mapOf(
                    "deviceLabel" to label,
                    "brandModel" to brand,
                    "imei1" to imei1,
                    "imei2" to imei2,
                    "imei1Valid" to imei1Valid,
                    "imei2Valid" to imei2Valid,
                    "purchaseDate" to purchaseDate,
                    "invoiceNumber" to invoice,
                    "notes" to notes,
                    "recordStatus" to safeStatus,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.update(updates).await()
            }
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (record.id.isBlank()) OperationType.CREATE else OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateRecordStatus(recordId: String, newStatus: RecordStatus): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/phone_records/$recordId"
        return try {
            val uid = requireUserId()
            require(recordId.isNotBlank()) { "অবৈধ রেকর্ড আইডি।" }
            val docRef = db.collection("users").document(uid)
                .collection("phone_records").document(recordId)
            docPath = docRef.path
            docRef.update(
                mapOf(
                    "recordStatus" to newStatus.name,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deletePhoneRecord(recordId: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/phone_records/$recordId"
        return try {
            val uid = requireUserId()
            require(recordId.isNotBlank()) { "অবৈধ রেকর্ড আইডি।" }
            val docRef = db.collection("users").document(uid)
                .collection("phone_records").document(recordId)
            docPath = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    // ---- Secure IMEI Verification History ----
    fun observeHistory(userId: String): Flow<List<ImeiHistoryItem>> = flow {
        val path = "users/$userId/imei_history"
        emitAll(
            db.collection("users").document(userId).collection("imei_history")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        ImeiHistoryItem::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.updatedAt?.toDate()?.time ?: 0L }
                        .take(30)
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun upsertHistory(result: ImeiAnalysisResult, sourceLabel: String = "ম্যানুয়াল যাচাই"): Result<Unit> {
        if (!result.isValidLength) return Result.success(Unit)
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/imei_history/${result.cleanedDigits}"
        return try {
            val uid = requireUserId()
            val digits = result.cleanedDigits
            require(digits.matches(Regex("^[0-9]{15}$"))) { "অবৈধ IMEI নম্বর।" }
            val safeRbi = result.rbiAuthority.ifBlank { "অনির্ধারিত" }.take(100)
            val safeSource = sourceLabel.trim().take(60)
            val docRef = db.collection("users").document(uid)
                .collection("imei_history").document(digits)
            docPath = docRef.path

            val existing = docRef.get().await()
            if (existing.exists()) {
                docRef.update(
                    mapOf(
                        "luhnValid" to result.isLuhnValid,
                        "rbiAuthority" to safeRbi,
                        "sourceLabel" to safeSource,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "digits" to digits,
                        "luhnValid" to result.isLuhnValid,
                        "rbiAuthority" to safeRbi,
                        "sourceLabel" to safeSource,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteHistoryItem(historyId: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/imei_history/$historyId"
        return try {
            val uid = requireUserId()
            require(historyId.isNotBlank()) { "অবৈধ হিস্ট্রি আইডি।" }
            val docRef = db.collection("users").document(uid)
                .collection("imei_history").document(historyId)
            docPath = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    // ---- Interactive Checklists ----
    fun observeChecklistStates(userId: String): Flow<Map<ChecklistType, ChecklistState>> = flow {
        val path = "users/$userId/checklist_states"
        emitAll(
            db.collection("users").document(userId).collection("checklist_states")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        ChecklistState::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).associateBy { ChecklistType.fromRaw(it.checklistType) }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun saveChecklistProgress(
        type: ChecklistType,
        completedStepIds: List<String>,
        caseNote: String? = null
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/checklist_states/${type.docId}"
        return try {
            val uid = requireUserId()
            val boundedSteps = completedStepIds.distinct().take(30)
            val safeNote = caseNote?.trim()?.take(300)
            val docRef = db.collection("users").document(uid)
                .collection("checklist_states").document(type.docId)
            docPath = docRef.path

            val existing = docRef.get().await()
            if (existing.exists()) {
                val updates = mutableMapOf<String, Any>(
                    "completedStepIds" to boundedSteps,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (safeNote != null) {
                    updates["caseNote"] = safeNote
                }
                docRef.update(updates).await()
            } else {
                val payload = mutableMapOf<String, Any>(
                    "userId" to uid,
                    "checklistType" to type.name,
                    "completedStepIds" to boundedSteps,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (safeNote != null) {
                    payload["caseNote"] = safeNote
                }
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }
}
