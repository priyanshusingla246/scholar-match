package com.example.data

import android.content.Context
import android.content.SharedPreferences
import com.example.R
import com.example.model.SchemeHistoryItem
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.util.Date

class HistoryRepository(
    private val context: Context,
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance(
        context.getString(R.string.firestore_database_id)
    )
) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("scholarmatch_history", Context.MODE_PRIVATE)

    private val moshi = Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build()
    private val localItemType = Types.newParameterizedType(List::class.java, LocalHistoryEntry::class.java)
    private val localAdapter = moshi.adapter<List<LocalHistoryEntry>>(localItemType)

    private val _localHistory = MutableStateFlow<List<SchemeHistoryItem>>(emptyList())
    val localHistory = _localHistory.asStateFlow()

    init {
        loadFromPrefs()
    }

    private data class LocalHistoryEntry(
        val schemeId: String,
        val schemeName: String,
        val provider: String,
        val estimatedSavings: Int,
        val openedEpochMs: Long
    )

    private fun loadFromPrefs() {
        val json = prefs.getString("history_items", null) ?: return
        try {
            val list = localAdapter.fromJson(json) ?: emptyList()
            _localHistory.value = list.map { entry ->
                SchemeHistoryItem(
                    id = entry.schemeId,
                    userId = "local",
                    schemeId = entry.schemeId,
                    schemeName = entry.schemeName,
                    provider = entry.provider,
                    estimatedSavings = entry.estimatedSavings,
                    openedAt = Timestamp(Date(entry.openedEpochMs)),
                    createdAt = Timestamp(Date(entry.openedEpochMs)),
                    updatedAt = Timestamp(Date(entry.openedEpochMs))
                )
            }
        } catch (_: Exception) {
            // Safe fallback
        }
    }

    private fun saveToPrefs(items: List<SchemeHistoryItem>) {
        val entries = items.map { item ->
            LocalHistoryEntry(
                schemeId = item.schemeId,
                schemeName = item.schemeName,
                provider = item.provider,
                estimatedSavings = item.estimatedSavings,
                openedEpochMs = item.openedAt?.toDate()?.time ?: System.currentTimeMillis()
            )
        }
        val json = localAdapter.toJson(entries)
        prefs.edit().putString("history_items", json).apply()
    }

    fun observeFirestoreHistory(uid: String): Flow<List<SchemeHistoryItem>> = flow {
        val path = "users/$uid/history"
        emitAll(
            db.collection("users").document(uid).collection("history")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        SchemeHistoryItem::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.openedAt?.toDate()?.time ?: 0L }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && Firebase.auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun recordSchemeOpened(
        schemeId: String,
        schemeName: String,
        provider: String,
        estimatedSavings: Int
    ): Result<Unit> {
        val now = Timestamp.now()

        // 1. Update local cache immediately
        val currentLocal = _localHistory.value.toMutableList()
        val existingIndex = currentLocal.indexOfFirst { it.schemeId == schemeId }
        val updatedItem = SchemeHistoryItem(
            id = schemeId,
            userId = Firebase.auth.currentUser?.uid ?: "local",
            schemeId = schemeId,
            schemeName = schemeName,
            provider = provider,
            estimatedSavings = estimatedSavings,
            openedAt = now,
            createdAt = if (existingIndex >= 0) currentLocal[existingIndex].createdAt else now,
            updatedAt = now
        )

        if (existingIndex >= 0) {
            currentLocal[existingIndex] = updatedItem
        } else {
            currentLocal.add(0, updatedItem)
        }
        _localHistory.value = currentLocal
        saveToPrefs(currentLocal)

        // 2. If authenticated, sync to Firestore
        val currentUser = Firebase.auth.currentUser
        if (currentUser != null && currentUser.uid.isNotBlank()) {
            val uid = currentUser.uid
            val docRef = db.collection("users").document(uid).collection("history").document(schemeId)
            val docPath = docRef.path
            return try {
                val snapshot = docRef.get().await()
                if (snapshot.exists()) {
                    val updatePayload = mapOf(
                        "schemeName" to schemeName,
                        "provider" to provider,
                        "estimatedSavings" to estimatedSavings,
                        "openedAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                    docRef.update(updatePayload).await()
                } else {
                    val createPayload = mapOf(
                        "userId" to uid,
                        "schemeId" to schemeId,
                        "schemeName" to schemeName,
                        "provider" to provider,
                        "estimatedSavings" to estimatedSavings,
                        "openedAt" to FieldValue.serverTimestamp(),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                    docRef.set(createPayload).await()
                }
                Result.success(Unit)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                handleFirestoreError(e, OperationType.WRITE, docPath)
                Result.failure(e)
            }
        }

        return Result.success(Unit)
    }

    suspend fun clearHistory(): Result<Unit> {
        _localHistory.value = emptyList()
        prefs.edit().remove("history_items").apply()

        val currentUser = Firebase.auth.currentUser
        if (currentUser != null && currentUser.uid.isNotBlank()) {
            val uid = currentUser.uid
            val collectionRef = db.collection("users").document(uid).collection("history")
            val path = collectionRef.path
            return try {
                val docs = collectionRef.get().await()
                for (doc in docs.documents) {
                    doc.reference.delete().await()
                }
                Result.success(Unit)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                handleFirestoreError(e, OperationType.DELETE, path)
                Result.failure(e)
            }
        }
        return Result.success(Unit)
    }
}
