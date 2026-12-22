package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface NeetDao {
    // Questions
    @Query("SELECT * FROM questions ORDER BY year DESC, id ASC")
    fun observeAllQuestions(): Flow<List<QuestionEntity>>

    @Query("SELECT COUNT(*) FROM questions")
    suspend fun getQuestionCount(): Int

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertQuestions(questions: List<QuestionEntity>)

    @Query("UPDATE questions SET isBookmarked = :bookmarked WHERE id = :questionId")
    suspend fun updateQuestionBookmark(questionId: Int, bookmarked: Boolean)

    // Highlights
    @Query("SELECT * FROM highlights ORDER BY subject ASC, id ASC")
    fun observeAllHighlights(): Flow<List<HighlightEntity>>

    @Query("SELECT COUNT(*) FROM highlights")
    suspend fun getHighlightCount(): Int

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertHighlights(highlights: List<HighlightEntity>)

    @Query("UPDATE highlights SET isBookmarked = :bookmarked WHERE id = :highlightId")
    suspend fun updateHighlightBookmark(highlightId: Int, bookmarked: Boolean)

    @Query("UPDATE highlights SET isRevised = :revised WHERE id = :highlightId")
    suspend fun updateHighlightRevised(highlightId: Int, revised: Boolean)

    // Test Attempts
    @Query("SELECT * FROM test_attempts ORDER BY completedAt DESC")
    fun observeAllAttempts(): Flow<List<TestAttemptEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAttempt(attempt: TestAttemptEntity): Long

    @Query("DELETE FROM test_attempts WHERE id = :attemptId")
    suspend fun deleteAttemptById(attemptId: Long)
}
