package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class Subject(val label: String, val group: String, val shortCode: String) {
    BOTANY("वनस्पति", "जीव विज्ञान", "BOT"),
    ZOOLOGY("जन्तु", "जीव विज्ञान", "ZOO"),
    CHEMISTRY("रसायन", "रसायन विज्ञान", "CHM"),
    PHYSICS("भौतिकी", "भौतिक विज्ञान", "PHY");

    companion object {
        fun fromName(name: String): Subject =
            entries.firstOrNull { it.name.equals(name, ignoreCase = true) } ?: BOTANY
    }
}

enum class SubjectFilter(val label: String) {
    ALL("सभी"),
    BIOLOGY("जीव विज्ञान"),
    BOTANY("वनस्पति"),
    ZOOLOGY("जन्तु"),
    CHEMISTRY("रसायन"),
    PHYSICS("भौतिकी"),
}

@Entity(tableName = "questions")
data class QuestionEntity(
    @PrimaryKey val id: Int,
    val subject: String, // Subject.name
    val year: Int, // 2016..2025
    val chapter: String,
    val difficulty: String, // Easy, Medium, Hard
    val questionText: String,
    val optionA: String,
    val optionB: String,
    val optionC: String,
    val optionD: String,
    val correctIndex: Int, // 0..3
    val explanation: String,
    val ncertRef: String,
    val isBookmarked: Boolean = false,
) {
    val subjectEnum: Subject
        get() = Subject.fromName(subject)

    fun optionAt(index: Int): String =
        when (index) {
            0 -> optionA
            1 -> optionB
            2 -> optionC
            3 -> optionD
            else -> ""
        }

    fun options(): List<String> = listOf(optionA, optionB, optionC, optionD)
}

@Entity(tableName = "highlights")
data class HighlightEntity(
    @PrimaryKey val id: Int,
    val subject: String, // BOTANY or ZOOLOGY
    val chapter: String,
    val unit: String,
    val weightage: String, // e.g. "3-4 Qs/yr"
    val priority: String, // High Yield, Must Revise, Classic Trap
    val summary: String,
    val keyPointsJoined: String, // separated by "||"
    val mnemonic: String,
    val examTrap: String,
    val isBookmarked: Boolean = false,
    val isRevised: Boolean = false,
) {
    val subjectEnum: Subject
        get() = Subject.fromName(subject)

    val keyPoints: List<String>
        get() = keyPointsJoined.split("||").map { it.trim() }.filter { it.isNotEmpty() }
}

@Entity(tableName = "test_attempts")
data class TestAttemptEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val title: String,
    val mode: String, // FULL_MOCK, SUBJECT, YEAR_PAPER, CUSTOM, RETRY
    val totalQuestions: Int,
    val correctCount: Int,
    val wrongCount: Int,
    val skippedCount: Int,
    val score: Int,
    val maxScore: Int,
    val accuracyPercent: Int,
    val timeTakenSeconds: Int,
    val durationSeconds: Int,
    val questionIdsCsv: String,
    val answersEncoded: String, // "qId:selectedIndex;qId:selectedIndex" (-1 for skipped)
    val completedAt: Long = System.currentTimeMillis(),
)

data class SubjectBreakdown(
    val subject: Subject,
    val total: Int,
    val correct: Int,
    val wrong: Int,
    val skipped: Int,
) {
    val score: Int
        get() = (correct * 4) - wrong

    val maxScore: Int
        get() = total * 4

    val accuracyPercent: Int
        get() {
            val attempted = correct + wrong
            return if (attempted == 0) 0 else ((correct * 100f) / attempted).toInt()
        }
}

data class MockTestTemplate(
    val id: String,
    val title: String,
    val subtitle: String,
    val badge: String,
    val mode: String,
    val subjectFilter: SubjectFilter,
    val yearFilter: Int?,
    val questionCount: Int,
    val durationMinutes: Int,
)

data class ActiveTestSession(
    val title: String,
    val mode: String,
    val questions: List<QuestionEntity>,
    val durationSeconds: Int,
    val remainingSeconds: Int,
    val currentIndex: Int = 0,
    val selectedAnswers: Map<Int, Int> = emptyMap(),
    val markedForReview: Set<Int> = emptySet(),
    val visitedIndices: Set<Int> = setOf(0),
    val isPaused: Boolean = false,
)

data class DailyPearl(
    val subject: Subject,
    val title: String,
    val fact: String,
    val tag: String,
)
