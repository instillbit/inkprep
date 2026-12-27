package com.example.data.repository

import com.example.data.model.AppStats
import com.example.data.model.ChunkAttempt
import com.example.data.model.ChunkPage
import com.example.data.model.Question
import com.example.data.model.SavedEntry
import com.example.data.model.SubjectTaxonomy
import com.example.data.model.sanitizeFirestoreId
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class QuestionRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    private var cachedSubjects: List<SubjectTaxonomy>? = null
    private var cachedStats: AppStats? = null

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")

    suspend fun upsertUserProfile(
        userId: String,
        displayName: String,
        email: String?,
        photoUrl: String?
    ): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Authenticated user mismatch." }
            val docRef = db.collection("users").document(userId)
            val safeName = displayName.trim().ifBlank { "Aspirant" }.take(100)
            val existing = docRef.get().await()
            if (existing.exists()) {
                val updates = mapOf<String, Any?>(
                    "displayName" to safeName,
                    "email" to email?.take(200),
                    "photoUrl" to photoUrl?.take(500),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                docRef.update(updates).await()
            } else {
                val payload = mapOf<String, Any?>(
                    "userId" to userId,
                    "displayName" to safeName,
                    "email" to email?.take(200),
                    "photoUrl" to photoUrl?.take(500),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun getAppStats(forceRefresh: Boolean = false): Result<AppStats> {
        if (!forceRefresh && cachedStats != null) return Result.success(cachedStats!!)
        val path = "metadata/app_stats"
        return try {
            requireUserId()
            val snap = db.collection("metadata").document("app_stats").get().await()
            val stats = snap.toObject(AppStats::class.java) ?: AppStats()
            cachedStats = stats
            Result.success(stats)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, path)
            Result.failure(e)
        }
    }

    suspend fun getSubjects(forceRefresh: Boolean = false): Result<List<SubjectTaxonomy>> {
        if (!forceRefresh && cachedSubjects != null) return Result.success(cachedSubjects!!)
        val path = "taxonomy_subjects"
        return try {
            requireUserId()
            val snap = db.collection("taxonomy_subjects").get().await()
            val list = snap.toObjects(SubjectTaxonomy::class.java)
                .map { subject ->
                    val slug = subject.subjectSlug.ifBlank { subject.docId }
                    subject.copy(
                        subjectSlug = slug,
                        topics = subject.topics.sortedBy { it.topicName }
                    )
                }
                .sortedBy { it.subjectName }
            cachedSubjects = list
            Result.success(list)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.LIST, path)
            Result.failure(e)
        }
    }

    suspend fun getTopicChunk(
        subjectSlug: String,
        topicSlug: String,
        chunkSize: Int,
        startAfterQuestionIndex: Int? = null
    ): Result<ChunkPage> {
        val path = "questions"
        return try {
            requireUserId()
            var query: Query = db.collection("questions")
                .whereEqualTo("subjectSlug", subjectSlug)
                .whereEqualTo("topicSlug", topicSlug)
                .orderBy("questionIndex", Query.Direction.ASCENDING)

            if (startAfterQuestionIndex != null) {
                query = query.startAfter(startAfterQuestionIndex)
            }

            val docs = query.limit(chunkSize.toLong() + 1).get().await()
                .toObjects(Question::class.java)

            val hasMore = docs.size > chunkSize
            val pageItems = if (hasMore) docs.take(chunkSize) else docs
            Result.success(
                ChunkPage(
                    questions = pageItems,
                    lastQuestionIndex = pageItems.lastOrNull()?.questionIndex,
                    hasMore = hasMore
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.LIST, path)
            Result.failure(e)
        }
    }

    suspend fun getPyqChunk(
        section: String,
        examYear: Int? = null,
        chunkSize: Int,
        lastExamYear: Int? = null,
        lastQuestionIndex: Int? = null
    ): Result<ChunkPage> {
        val path = "questions"
        return try {
            requireUserId()
            var query: Query = db.collection("questions")
                .whereEqualTo("section", section.lowercase())
                .whereEqualTo("isPyq", true)

            if (examYear != null) {
                query = query.whereEqualTo("examYear", examYear)
                    .orderBy("questionIndex", Query.Direction.ASCENDING)
                if (lastQuestionIndex != null) {
                    query = query.startAfter(lastQuestionIndex)
                }
            } else {
                query = query.orderBy("examYear", Query.Direction.DESCENDING)
                    .orderBy("questionIndex", Query.Direction.ASCENDING)
                if (lastExamYear != null && lastQuestionIndex != null) {
                    query = query.startAfter(lastExamYear, lastQuestionIndex)
                }
            }

            val docs = query.limit(chunkSize.toLong() + 1).get().await()
                .toObjects(Question::class.java)

            val hasMore = docs.size > chunkSize
            val pageItems = if (hasMore) docs.take(chunkSize) else docs
            Result.success(
                ChunkPage(
                    questions = pageItems,
                    lastQuestionIndex = pageItems.lastOrNull()?.questionIndex,
                    lastExamYear = pageItems.lastOrNull()?.examYear,
                    hasMore = hasMore
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.LIST, path)
            Result.failure(e)
        }
    }

    fun observeBookmarks(userId: String): Flow<List<SavedEntry>> = flow {
        val path = "users/$userId/bookmarks"
        emitAll(
            db.collection("users").document(userId).collection("bookmarks")
                .orderBy("updatedAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        SavedEntry::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == userId) {
                        handleFirestoreError(firestoreError ?: error, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeAttempts(userId: String, limit: Long = 25): Flow<List<ChunkAttempt>> = flow {
        val path = "users/$userId/attempts"
        emitAll(
            db.collection("users").document(userId).collection("attempts")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(limit)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        ChunkAttempt::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == userId) {
                        handleFirestoreError(firestoreError ?: error, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun recordAttempt(
        userId: String,
        subjectSlug: String,
        topicSlug: String,
        topicName: String,
        totalQuestions: Int,
        correctCount: Int,
        wrongCount: Int,
        skippedCount: Int,
        score: Double,
        maxScore: Double,
        pyqSet: Boolean,
        negativeMarking: Boolean
    ): Result<Unit> {
        var path = "users/$userId/attempts"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Authenticated user mismatch." }
            val docRef = db.collection("users").document(userId).collection("attempts").document()
            path = docRef.path
            val payload = mapOf<String, Any>(
                "userId" to userId,
                "subjectSlug" to subjectSlug.ifBlank { "general" }.take(128),
                "topicSlug" to topicSlug.ifBlank { "set" }.take(128),
                "topicName" to topicName.ifBlank { "Practice Set" }.take(160),
                "totalQuestions" to totalQuestions.coerceIn(1, 50),
                "correctCount" to correctCount.coerceIn(0, totalQuestions.coerceIn(1, 50)),
                "wrongCount" to wrongCount.coerceIn(0, totalQuestions.coerceIn(1, 50)),
                "skippedCount" to skippedCount.coerceIn(0, totalQuestions.coerceIn(1, 50)),
                "score" to score.coerceIn(-100.0, 200.0),
                "maxScore" to maxScore.coerceIn(0.0, 200.0),
                "pyqSet" to pyqSet,
                "negativeMarking" to negativeMarking,
                "createdAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun saveEntry(
        userId: String,
        question: Question,
        type: String
    ): Result<Unit> {
        val docId = sanitizeFirestoreId(question.id)
        val path = "users/$userId/bookmarks/$docId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Authenticated user mismatch." }
            require(type == SavedEntry.TYPE_BOOKMARK || type == SavedEntry.TYPE_MISTAKE) {
                "Invalid saved entry type"
            }
            val docRef = db.collection("users").document(userId).collection("bookmarks").document(docId)
            val existing = docRef.get().await()
            if (existing.exists()) {
                val updates = mapOf<String, Any?>(
                    "type" to type,
                    "question" to question.question.take(8000),
                    "options" to question.options.take(8),
                    "answer" to question.answer.take(1000),
                    "answerIndex" to question.resolvedAnswerIndex.coerceIn(-1, 7),
                    "answerLetter" to question.answerLetter.take(4),
                    "explanation" to question.explanation.take(12000),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                docRef.update(updates).await()
            } else {
                val payload = buildSavedEntryCreateMap(userId, question, type)
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun logMistakesBatch(
        userId: String,
        wrongQuestions: List<Question>
    ): Result<Unit> {
        if (wrongQuestions.isEmpty()) return Result.success(Unit)
        val path = "users/$userId/bookmarks"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Authenticated user mismatch." }
            val batch = db.batch()
            val col = db.collection("users").document(userId).collection("bookmarks")
            wrongQuestions.take(25).forEach { q ->
                val docId = sanitizeFirestoreId(q.id)
                val docRef = col.document(docId)
                val existing = docRef.get().await()
                if (existing.exists()) {
                    val updates = mapOf<String, Any?>(
                        "type" to SavedEntry.TYPE_MISTAKE,
                        "question" to q.question.ifBlank { "Untitled question" }.take(8000),
                        "options" to q.options.take(8),
                        "answer" to q.answer.take(1000),
                        "answerIndex" to q.resolvedAnswerIndex.coerceIn(-1, 7),
                        "answerLetter" to q.answerLetter.take(4),
                        "explanation" to q.explanation.take(12000),
                        "updatedAt" to FieldValue.serverTimestamp()
                    ).filterValues { it != null }
                    batch.update(docRef, updates)
                } else {
                    batch.set(docRef, buildSavedEntryCreateMap(userId, q, SavedEntry.TYPE_MISTAKE))
                }
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteSavedEntry(
        userId: String,
        documentId: String
    ): Result<Unit> {
        val docId = sanitizeFirestoreId(documentId)
        val path = "users/$userId/bookmarks/$docId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Authenticated user mismatch." }
            db.collection("users").document(userId).collection("bookmarks").document(docId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    private fun buildSavedEntryCreateMap(
        userId: String,
        q: Question,
        type: String
    ): Map<String, Any> {
        val validYear = q.examYear?.takeIf { it in 1950..2100 }
        return mapOf<String, Any?>(
            "userId" to userId,
            "questionId" to q.id.ifBlank { "unknown" }.take(256),
            "type" to type,
            "question" to q.question.ifBlank { "Untitled question" }.take(8000),
            "options" to q.options.take(8),
            "answer" to q.answer.take(1000),
            "answerIndex" to q.resolvedAnswerIndex.coerceIn(-1, 7),
            "answerLetter" to q.answerLetter.take(4),
            "explanation" to q.explanation.take(12000),
            "subjectSlug" to q.subjectSlug.ifBlank { "general" }.take(128),
            "subjectName" to q.subjectName.ifBlank { "General" }.take(160),
            "topicSlug" to q.topicSlug.ifBlank { "misc" }.take(128),
            "topicName" to q.topicName.ifBlank { "General" }.take(160),
            "section" to q.section.ifBlank { "upsc" }.take(64),
            "pyq" to q.isPyq,
            "examYear" to validYear,
            "paper" to q.paper?.take(100),
            "questionFormat" to q.questionFormat.take(80),
            "hasExplanation" to q.hasExplanation,
            "hasImage" to q.hasImage,
            "imageUrl" to q.imageUrl?.take(1000),
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        ).filterValues { it != null } as Map<String, Any>
    }
}
