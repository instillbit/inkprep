package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.PropertyName
import com.google.firebase.firestore.ServerTimestamp

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

@Keep
@IgnoreExtraProperties
data class Question(
    @DocumentId val id: String = "",
    val question: String = "",
    val options: List<String> = emptyList(),
    val answer: String = "",
    val answerIndex: Int = -1,
    val answerLetter: String = "",
    val explanation: String = "",
    val subjectSlug: String = "",
    val subjectName: String = "",
    val topicSlug: String = "",
    val topicName: String = "",
    val section: String = "upsc",
    @get:PropertyName("isPyq") @PropertyName("isPyq")
    val isPyq: Boolean = false,
    val examYear: Int? = null,
    val paper: String? = null,
    val questionFormat: String = "single-correct",
    val hasExplanation: Boolean = false,
    val hasImage: Boolean = false,
    val imageUrl: String? = null,
    val metaTags: List<String> = emptyList(),
    val questionIndex: Int = 0,
    val wordCount: Int = 0,
    val randBucket: Int = 0
) {
    val resolvedAnswerIndex: Int
        get() = if (answerIndex in options.indices) answerIndex
        else when (answerLetter.uppercase()) {
            "A" -> 0
            "B" -> 1
            "C" -> 2
            "D" -> 3
            else -> -1
        }
}

@Keep
@IgnoreExtraProperties
data class TopicSummary(
    val topicSlug: String = "",
    val topicName: String = "",
    val questionCount: Int = 0,
    val pyqCount: Int = 0
)

@Keep
@IgnoreExtraProperties
data class SubjectTaxonomy(
    @DocumentId val docId: String = "",
    val subjectSlug: String = "",
    val subjectName: String = "",
    val sections: List<String> = emptyList(),
    val totalQuestions: Int = 0,
    val pyqCount: Int = 0,
    val topicCount: Int = 0,
    val topics: List<TopicSummary> = emptyList()
)

@Keep
@IgnoreExtraProperties
data class AppStats(
    val totalQuestions: Int = 0,
    val sections: List<String> = listOf("upsc"),
    val papers: List<String> = emptyList(),
    val examYears: List<Int> = emptyList()
)

data class ChunkPage(
    val questions: List<Question>,
    val lastQuestionIndex: Int?,
    val lastExamYear: Int? = null,
    val hasMore: Boolean
)

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val email: String? = null,
    val photoUrl: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ChunkAttempt(
    @DocumentId val id: String = "",
    val userId: String = "",
    val subjectSlug: String = "",
    val topicSlug: String = "",
    val topicName: String = "",
    val totalQuestions: Int = 0,
    val correctCount: Int = 0,
    val wrongCount: Int = 0,
    val skippedCount: Int = 0,
    val score: Double = 0.0,
    val maxScore: Double = 0.0,
    val pyqSet: Boolean = false,
    val negativeMarking: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SavedEntry(
    @DocumentId val id: String = "",
    val userId: String = "",
    val questionId: String = "",
    val type: String = TYPE_BOOKMARK,
    val question: String = "",
    val options: List<String> = emptyList(),
    val answer: String = "",
    val answerIndex: Int = -1,
    val answerLetter: String = "",
    val explanation: String = "",
    val subjectSlug: String = "",
    val subjectName: String = "",
    val topicSlug: String = "",
    val topicName: String = "",
    val section: String = "upsc",
    val pyq: Boolean = false,
    val examYear: Int? = null,
    val paper: String? = null,
    val questionFormat: String = "single-correct",
    val hasExplanation: Boolean = false,
    val hasImage: Boolean = false,
    val imageUrl: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toQuestion(): Question = Question(
        id = questionId,
        question = question,
        options = options,
        answer = answer,
        answerIndex = answerIndex,
        answerLetter = answerLetter,
        explanation = explanation,
        subjectSlug = subjectSlug,
        subjectName = subjectName,
        topicSlug = topicSlug,
        topicName = topicName,
        section = section,
        isPyq = pyq,
        examYear = examYear,
        paper = paper,
        questionFormat = questionFormat,
        hasExplanation = hasExplanation,
        hasImage = hasImage,
        imageUrl = imageUrl
    )

    companion object {
        const val TYPE_BOOKMARK = "bookmark"
        const val TYPE_MISTAKE = "mistake"
    }
}

sealed interface PracticeLaunch {
    data class Topic(
        val subjectSlug: String,
        val topicSlug: String,
        val topicName: String
    ) : PracticeLaunch

    data class Pyq(
        val section: String,
        val examYear: Int?,
        val title: String
    ) : PracticeLaunch

    data class Mistakes(
        val questions: List<Question>
    ) : PracticeLaunch
}

fun sanitizeFirestoreId(raw: String): String {
    val cleaned = raw.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").trim('_')
    return if (cleaned.isEmpty()) "item_${raw.hashCode().toUInt()}" else cleaned.take(120)
}
