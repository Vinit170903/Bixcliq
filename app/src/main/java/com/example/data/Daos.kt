package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface StudentDao {
    @Query("SELECT * FROM students ORDER BY name ASC")
    fun getAllStudents(): Flow<List<Student>>

    @Query("SELECT * FROM students WHERE studentId = :id LIMIT 1")
    suspend fun getStudentById(id: String): Student?

    @Query("SELECT DISTINCT classSection FROM students ORDER BY classSection ASC")
    fun getClassSections(): Flow<List<String>>

    @Query("SELECT * FROM students WHERE classSection = :section ORDER BY name ASC")
    fun getStudentsByClass(section: String): Flow<List<Student>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStudent(student: Student)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStudents(students: List<Student>)

    @Update
    suspend fun updateStudent(student: Student)

    @Delete
    suspend fun deleteStudent(student: Student)

    @Query("DELETE FROM students")
    suspend fun deleteAllStudents()
}

@Dao
interface QuizDao {
    @Query("SELECT * FROM quizzes ORDER BY timestamp DESC")
    fun getAllQuizzes(): Flow<List<Quiz>>

    @Query("SELECT * FROM quizzes WHERE id = :id")
    suspend fun getQuizById(id: Int): Quiz?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuiz(quiz: Quiz): Long

    @Delete
    suspend fun deleteQuiz(quiz: Quiz)

    // Questions Queries
    @Query("SELECT * FROM questions WHERE quizId = :quizId")
    fun getQuestionsForQuiz(quizId: Int): Flow<List<Question>>

    @Query("SELECT * FROM questions WHERE quizId = :quizId")
    suspend fun getQuestionsForQuizSync(quizId: Int): List<Question>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuestion(question: Question)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuestions(questions: List<Question>)

    @Query("DELETE FROM questions WHERE quizId = :quizId")
    suspend fun deleteQuestionsForQuiz(quizId: Int)
}

@Dao
interface HistoryDao {
    @Query("SELECT * FROM quiz_histories ORDER BY timestamp DESC")
    fun getAllHistories(): Flow<List<QuizHistory>>

    @Query("SELECT * FROM quiz_histories WHERE id = :id")
    suspend fun getHistoryById(id: Int): QuizHistory?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHistory(history: QuizHistory): Long

    @Delete
    suspend fun deleteHistory(history: QuizHistory)

    // Results Scanning
    @Query("SELECT * FROM scan_results WHERE quizHistoryId = :historyId")
    fun getScanResultsForHistory(historyId: Int): Flow<List<ScanResult>>

    @Query("SELECT * FROM scan_results WHERE quizHistoryId = :historyId")
    suspend fun getScanResultsForHistorySync(historyId: Int): List<ScanResult>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertScanResult(result: ScanResult)

    @Query("DELETE FROM scan_results WHERE id = :id")
    suspend fun deleteScanResult(id: Int)
}
