package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.ForeignKey
import androidx.room.Index

@Entity(tableName = "students")
data class Student(
    @PrimaryKey val studentId: String, // Maps permanently to QR code content
    val name: String,
    val rollNumber: String,
    val classSection: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "quizzes")
data class Quiz(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val description: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "questions",
    foreignKeys = [
        ForeignKey(
            entity = Quiz::class,
            parentColumns = ["id"],
            childColumns = ["quizId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["quizId"])]
)
data class Question(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val quizId: Int,
    val text: String,
    val type: String, // "MCQ" or "TRUE_FALSE"
    val optionA: String, // Option A text
    val optionB: String, // Option B text
    val optionC: String, // Option C text
    val optionD: String, // Option D text
    val correctAnswer: String // "A", "B", "C", "D" (or "A" / "B" for True/False)
)

@Entity(
    tableName = "quiz_histories",
    foreignKeys = [
        ForeignKey(
            entity = Quiz::class,
            parentColumns = ["id"],
            childColumns = ["quizId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["quizId"])]
)
data class QuizHistory(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val quizId: Int,
    val className: String, // Class/Section assessed
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "scan_results",
    foreignKeys = [
        ForeignKey(
            entity = QuizHistory::class,
            parentColumns = ["id"],
            childColumns = ["quizHistoryId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["quizHistoryId"])]
)
data class ScanResult(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val quizHistoryId: Int,
    val studentId: String,
    val questionId: Int,
    val selectedAnswer: String, // "A", "B", "C", or "D"
    val isCorrect: Boolean,
    val timestamp: Long = System.currentTimeMillis()
)
