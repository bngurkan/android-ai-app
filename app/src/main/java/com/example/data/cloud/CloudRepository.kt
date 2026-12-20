package com.example.data.cloud

import android.content.Context
import com.example.R
import com.example.data.local.BookmarkEntity
import com.example.data.local.QuestionHistoryEntity
import com.example.firebase.OperationType
import com.example.firebase.handleFirestoreError
import com.google.firebase.Firebase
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
import java.util.UUID

class CloudRepository(private val db: FirebaseFirestore) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private val auth = Firebase.auth

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("Bu işlem için Google hesabıyla giriş yapmalısınız.")
    }

    private fun safeDocId(raw: String): String {
        val cleaned = raw.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(120)
        return cleaned.ifBlank { UUID.randomUUID().toString().replace("-", "") }
    }

    suspend fun upsertUserProfile(displayName: String, email: String?, photoUrl: String?): Result<Unit> {
        var docPath = "users/unauthenticated"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid)
            docPath = ref.path
            val existing = ref.get().await()
            val safeName = displayName.trim().ifBlank { "Hakikat Kullanıcısı" }.take(80)
            if (existing.exists()) {
                val updateMap = mutableMapOf<String, Any?>(
                    "displayName" to safeName,
                    "email" to email?.take(160),
                    "photoUrl" to photoUrl?.take(500),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                ref.update(updateMap).await()
            } else {
                val createMap = mutableMapOf<String, Any?>(
                    "userId" to uid,
                    "displayName" to safeName,
                    "email" to email?.take(160),
                    "photoUrl" to photoUrl?.take(500),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                ref.set(createMap).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun syncBookmark(bookmark: BookmarkEntity): Result<Unit> {
        var docPath = "users/unauthenticated/bookmarks"
        return try {
            val uid = requireUserId()
            val docId = safeDocId(bookmark.id)
            val ref = db.collection("users").document(uid).collection("bookmarks").document(docId)
            docPath = ref.path
            val existing = ref.get().await()
            if (existing.exists()) {
                val updateMap = mutableMapOf<String, Any?>(
                    "title" to bookmark.title.take(200).ifBlank { "Kayıt" },
                    "subtitle" to bookmark.subtitle.take(200).ifBlank { "HAKİKAT" },
                    "bodyPreview" to bookmark.bodyPreview.take(2000).ifBlank { "-" },
                    "arabicText" to bookmark.arabicText.take(2000).ifBlank { null },
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                ref.update(updateMap).await()
            } else {
                val createMap = mutableMapOf<String, Any?>(
                    "userId" to uid,
                    "itemType" to bookmark.itemType,
                    "refKey" to safeDocId(bookmark.refKey),
                    "title" to bookmark.title.take(200).ifBlank { "Kayıt" },
                    "subtitle" to bookmark.subtitle.take(200).ifBlank { "HAKİKAT" },
                    "bodyPreview" to bookmark.bodyPreview.take(2000).ifBlank { "-" },
                    "arabicText" to bookmark.arabicText.take(2000).ifBlank { null },
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                ref.set(createMap).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteCloudBookmark(bookmarkId: String): Result<Unit> {
        var docPath = "users/unauthenticated/bookmarks"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid).collection("bookmarks").document(safeDocId(bookmarkId))
            docPath = ref.path
            ref.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun syncQuestion(question: QuestionHistoryEntity): Result<Unit> {
        var docPath = "users/unauthenticated/questions"
        return try {
            val uid = requireUserId()
            val docId = safeDocId(question.id)
            val ref = db.collection("users").document(uid).collection("questions").document(docId)
            docPath = ref.path
            val existing = ref.get().await()
            if (existing.exists()) {
                ref.update(
                    mapOf(
                        "helpful" to question.helpfulMarked,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                val payload = mapOf(
                    "userId" to uid,
                    "questionText" to question.questionText.trim().take(500).padEnd(3, '.'),
                    "shortAnswer" to question.shortAnswer.take(4000).ifBlank { "-" },
                    "conclusion" to question.conclusion.take(2500).ifBlank { "-" },
                    "sourceRefs" to question.bibliography.take(3000),
                    "verified" to question.sourceFound,
                    "helpful" to question.helpfulMarked,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                ref.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun submitErrorReport(
        questionText: String,
        answerSnippet: String,
        reason: String
    ): Result<Unit> {
        var docPath = "error_reports"
        return try {
            val uid = requireUserId()
            val cleanReason = reason.trim()
            require(cleanReason.length >= 5) { "Lütfen en az 5 karakterlik bir açıklama yazın." }
            val ref = db.collection("error_reports").document()
            docPath = ref.path
            val payload = mapOf(
                "userId" to uid,
                "questionText" to questionText.trim().take(500).ifBlank { "Belirtilmedi" },
                "answerSnippet" to answerSnippet.trim().take(1500).ifBlank { "-" },
                "reason" to cleanReason.take(1000),
                "status" to "OPEN",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            ref.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    fun observeErrorReportsForAdmin(): Flow<List<CloudErrorReport>> = flow {
        val uid = requireUserId()
        val path = "error_reports"
        emitAll(
            db.collection(path)
                .snapshots()
                .map { snap ->
                    snap.toObjects(
                        CloudErrorReport::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(fsError ?: error, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeCuratedSources(isAdmin: Boolean): Flow<List<CloudCuratedSource>> = flow {
        val uid = requireUserId()
        val path = "curated_sources"
        val query = if (isAdmin) {
            db.collection(path)
        } else {
            db.collection(path).whereEqualTo("verified", true)
        }
        emitAll(
            query.snapshots()
                .map { snap ->
                    snap.toObjects(
                        CloudCuratedSource::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.updatedAt?.seconds ?: 0L }
                }
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(fsError ?: error, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeAuditLogsForAdmin(): Flow<List<CloudAuditLog>> = flow {
        val uid = requireUserId()
        val path = "audit_logs"
        emitAll(
            db.collection(path)
                .snapshots()
                .map { snap ->
                    snap.toObjects(
                        CloudAuditLog::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(fsError ?: error, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun updateErrorReportStatus(
        reportId: String,
        status: String,
        adminNote: String
    ): Result<Unit> {
        var docPath = "error_reports/$reportId"
        return try {
            val uid = requireUserId()
            val ref = db.collection("error_reports").document(safeDocId(reportId))
            docPath = ref.path
            val map = mutableMapOf<String, Any?>(
                "status" to status,
                "adminNote" to adminNote.trim().take(1000).ifBlank { null },
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }
            ref.update(map).await()
            logAuditAction(uid, "REPORT_$status", docPath, "Rapor durumu güncellendi: $status")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun addCuratedSource(
        sourceType: String,
        title: String,
        sourceBook: String,
        reference: String,
        arabicText: String,
        turkishText: String,
        licenseInfo: String,
        verified: Boolean
    ): Result<Unit> {
        var docPath = "curated_sources"
        return try {
            val uid = requireUserId()
            require(title.trim().length >= 2) { "Başlık en az 2 karakter olmalıdır." }
            require(sourceBook.trim().length >= 2) { "Kaynak eser adı gereklidir." }
            require(turkishText.trim().length >= 2) { "Türkçe içerik gereklidir." }
            val ref = db.collection("curated_sources").document()
            docPath = ref.path
            val payload = mutableMapOf<String, Any?>(
                "authorUid" to uid,
                "sourceType" to sourceType,
                "title" to title.trim().take(200),
                "sourceBook" to sourceBook.trim().take(200),
                "reference" to reference.trim().take(120).ifBlank { "Belirtilmedi" },
                "arabicText" to arabicText.trim().take(2500).ifBlank { null },
                "turkishText" to turkishText.trim().take(5000),
                "licenseInfo" to licenseInfo.trim().take(300).ifBlank { "Editoryal Doğrulanmış Kayıt" },
                "verified" to verified,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }
            ref.set(payload).await()
            logAuditAction(uid, "ADD_SOURCE", docPath, "Yeni kaynak eklendi: ${title.trim().take(80)}")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun toggleCuratedSourceVerified(sourceId: String, verified: Boolean): Result<Unit> {
        var docPath = "curated_sources/$sourceId"
        return try {
            val uid = requireUserId()
            val ref = db.collection("curated_sources").document(safeDocId(sourceId))
            docPath = ref.path
            ref.update(
                mapOf(
                    "verified" to verified,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            logAuditAction(uid, if (verified) "VERIFY_SOURCE" else "UNVERIFY_SOURCE", docPath, "Kaynak doğrulama: $verified")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteUserCloudData(): Result<Unit> {
        var docPath = "users/unauthenticated"
        return try {
            val uid = requireUserId()
            val userRef = db.collection("users").document(uid)
            docPath = userRef.path
            val bookmarks = userRef.collection("bookmarks").get().await()
            bookmarks.documents.forEach { it.reference.delete().await() }
            val questions = userRef.collection("questions").get().await()
            questions.documents.forEach { it.reference.delete().await() }
            userRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    private suspend fun logAuditAction(actorUid: String, action: String, targetPath: String, summary: String) {
        try {
            db.collection("audit_logs").document().set(
                mapOf(
                    "actorUid" to actorUid,
                    "action" to action.take(80),
                    "targetPath" to targetPath.take(240),
                    "summary" to summary.take(500),
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "audit_logs")
        }
    }
}
