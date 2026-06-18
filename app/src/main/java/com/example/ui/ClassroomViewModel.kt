package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.SmartClassroomApplication
import com.example.data.*
import com.example.utils.CardAnswer
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class ClassroomViewModel(application: Application) : AndroidViewModel(application) {
    val repository = (application as SmartClassroomApplication).repository

    // App state flags
    var currentTeacherName = "Teacher"

    // Students local cache / reactive stream
    val allStudents: StateFlow<List<Student>> = repository.allStudents
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allClassSections: StateFlow<List<String>> = repository.allClassSections
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Quizzes Cache
    val allQuizzes: StateFlow<List<Quiz>> = repository.allQuizzes
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // History Cache
    val allHistories: StateFlow<List<QuizHistory>> = repository.allHistories
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Active Quiz & Question tracking for scanning
    private val _selectedQuiz = MutableStateFlow<Quiz?>(null)
    val selectedQuiz: StateFlow<Quiz?> = _selectedQuiz.asStateFlow()

    private val _selectedQuestionIndex = MutableStateFlow(0)
    val selectedQuestionIndex: StateFlow<Int> = _selectedQuestionIndex.asStateFlow()

    private val _quizQuestions = MutableStateFlow<List<Question>>(emptyList())
    val quizQuestions: StateFlow<List<Question>> = _quizQuestions.asStateFlow()

    // Live Scan Session State (Student ID -> CardAnswer)
    private val _liveScanResults = MutableStateFlow<Map<String, CardAnswer>>(emptyMap())
    val liveScanResults: StateFlow<Map<String, CardAnswer>> = _liveScanResults.asStateFlow()

    // Active class selection for scan
    private val _selectedScanClass = MutableStateFlow("All Classes")
    val selectedScanClass: StateFlow<String> = _selectedScanClass.asStateFlow()

    // Transient success/error messages
    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    fun selectQuiz(quiz: Quiz) {
        _selectedQuiz.value = quiz
        _selectedQuestionIndex.value = 0
        _liveScanResults.value = emptyMap()
        viewModelScope.launch {
            repository.getQuestionsForQuiz(quiz.id).collect {
                _quizQuestions.value = it
            }
        }
    }

    fun setScanClass(className: String) {
        _selectedScanClass.value = className
        _liveScanResults.value = emptyMap() // Clear scanned answers when switching classes
    }

    fun nextQuestion() {
        val nextIdx = _selectedQuestionIndex.value + 1
        if (nextIdx < _quizQuestions.value.size) {
            _selectedQuestionIndex.value = nextIdx
            _liveScanResults.value = emptyMap() // Reset scans for the next question
        }
    }

    fun prevQuestion() {
        val prevIdx = _selectedQuestionIndex.value - 1
        if (prevIdx >= 0) {
            _selectedQuestionIndex.value = prevIdx
            _liveScanResults.value = emptyMap() // Reset scans for the previous question
        }
    }

    fun clearLiveScan() {
        _liveScanResults.value = emptyMap()
    }

    fun clearStatusMessage() {
        _statusMessage.value = null
    }

    /**
     * Record a scan result from the camera analyzer
     */
    fun recordScan(studentId: String, answer: CardAnswer) {
        val currentResults = _liveScanResults.value
        if (currentResults[studentId] != answer) {
            val updated = currentResults.toMutableMap()
            updated[studentId] = answer
            _liveScanResults.value = updated
        }
    }

    /**
     * Save the active scanner results into the local Room database history logs
     */
    fun saveScanResults(className: String) {
        val quiz = _selectedQuiz.value ?: return
        val questions = _quizQuestions.value
        if (questions.isEmpty()) return
        val currentQuestion = questions.getOrNull(_selectedQuestionIndex.value) ?: return
        val results = _liveScanResults.value

        viewModelScope.launch {
            val historyId = repository.insertHistory(
                QuizHistory(
                    quizId = quiz.id,
                    className = className
                )
            )

            // Save individual responses
            results.forEach { (studentId, answer) ->
                val isCorrect = answer.name == currentQuestion.correctAnswer
                repository.insertScanResult(
                    ScanResult(
                        quizHistoryId = historyId,
                        studentId = studentId,
                        questionId = currentQuestion.id,
                        selectedAnswer = answer.name,
                        isCorrect = isCorrect
                    )
                )
            }
            _statusMessage.value = "Session results saved successfully for ${quiz.title}!"
        }
    }

    // --- Students CRUD Functions ---
    fun addStudent(studentId: String, name: String, rollNumber: String, className: String) {
        viewModelScope.launch {
            repository.insertStudent(
                Student(
                    studentId = studentId.trim(),
                    name = name.trim(),
                    rollNumber = rollNumber.trim(),
                    classSection = className.trim()
                )
            )
            _statusMessage.value = "Student '${name}' added successfully."
        }
    }

    fun deleteStudent(student: Student) {
        viewModelScope.launch {
            repository.deleteStudent(student)
            _statusMessage.value = "Student '${student.name}' removed."
        }
    }

    /**
     * Batch import students from key-value paired values corresponding to a CSV text layout.
     * Schema: StudentId, Name, Roll No, Class
     */
    fun importStudentsFromCSV(csvContent: String) {
        viewModelScope.launch {
            try {
                val lines = csvContent.lines()
                val studentsToImport = mutableListOf<Student>()
                var count = 0
                for (line in lines) {
                    if (line.trim().isEmpty() || line.startsWith("#")) continue
                    val parts = line.split(",").map { it.trim() }
                    if (parts.size >= 4) {
                        studentsToImport.add(
                            Student(
                                studentId = parts[0],
                                name = parts[1],
                                rollNumber = parts[2],
                                classSection = parts[3]
                            )
                        )
                        count++
                    }
                }
                if (studentsToImport.isNotEmpty()) {
                    repository.insertStudents(studentsToImport)
                    _statusMessage.value = "Successfully imported $count students from CSV!"
                } else {
                    _statusMessage.value = "Could not find any valid student rows in CSV."
                }
            } catch (e: Exception) {
                _statusMessage.value = "CSV Parse Error: ${e.localizedMessage}"
            }
        }
    }

    // --- Quizzes CRUD Functions ---
    fun deleteQuiz(quiz: Quiz) {
        viewModelScope.launch {
            if (_selectedQuiz.value?.id == quiz.id) {
                _selectedQuiz.value = null
                _quizQuestions.value = emptyList()
                _selectedQuestionIndex.value = 0
                _liveScanResults.value = emptyMap()
            }
            repository.deleteQuiz(quiz)
            _statusMessage.value = "Quiz '${quiz.title}' deleted."
        }
    }

    fun addQuizWithQuestions(title: String, description: String, questionsList: List<Question>) {
        viewModelScope.launch {
            val qId = repository.createQuiz(
                Quiz(title = title.trim(), description = description.trim()),
                questionsList
            )
            _statusMessage.value = "Quiz successfully created with ${questionsList.size} questions."
        }
    }

    fun updateQuizWithQuestions(quiz: Quiz, questionsList: List<Question>) {
        viewModelScope.launch {
            repository.updateQuiz(quiz, questionsList)
            _statusMessage.value = "Quiz '${quiz.title}' updated successfully with ${questionsList.size} questions."
            // If the edited quiz was currently selected, re-select it to update active scans
            if (_selectedQuiz.value?.id == quiz.id) {
                selectQuiz(quiz)
            }
        }
    }

    /**
     * Batch import quizzes from CSV format:
     * Question text, Option A, Option B, Option C, Option D, Correct Answer (A/B/C/D)
     */
    fun importQuizFromCSV(quizTitle: String, quizDesc: String, csvContent: String) {
        viewModelScope.launch {
            try {
                val lines = csvContent.lines()
                val questionsList = mutableListOf<Question>()
                var count = 0
                for (line in lines) {
                    if (line.trim().isEmpty() || line.startsWith("#")) continue
                    val parts = line.split(",").map { it.trim() }
                    if (parts.size >= 6) {
                        questionsList.add(
                            Question(
                                quizId = 0, // Assigned correctly during repository compilation
                                text = parts[0],
                                type = "MCQ",
                                optionA = parts[1],
                                optionB = parts[2],
                                optionC = parts[3],
                                optionD = parts[4],
                                correctAnswer = parts[5].uppercase()
                            )
                        )
                        count++
                    }
                }
                if (questionsList.isNotEmpty()) {
                    repository.createQuiz(
                        Quiz(title = quizTitle, description = quizDesc),
                        questionsList
                    )
                    _statusMessage.value = "Successfully imported quiz '$quizTitle' with $count questions!"
                } else {
                    _statusMessage.value = "No valid question rows found in the CSV dataset."
                }
            } catch (e: Exception) {
                _statusMessage.value = "CSV Parse error: ${e.localizedMessage}"
            }
        }
    }

    /**
     * Seeds initial mock database state with some students and standard pre-configured quizzes
     * to enable immediate testing/interactive demonstration before physical layout setup.
     */
    fun seedMockDatabase() {
        viewModelScope.launch {
            repository.deleteAllStudents()

            val mockStudents = listOf(
                Student("block 1", "Emma Watson", "01", "Group A"),
                Student("block 2", "Alex Morgan", "02", "Group A"),
                Student("block 3", "James Smith", "03", "Group A"),
                Student("STU004", "Sophia Johnson", "04", "Group A"),
                Student("STU005", "Michael Brown", "05", "Group A"),
                Student("STU006", "Olivia Garcia", "06", "Group B"),
                Student("STU007", "Liam Martinez", "07", "Group B"),
                Student("STU008", "Isabella Rodriguez", "08", "Group B"),
                Student("STU009", "Danny DeVito", "09", "Group B"),
                Student("STU010", "Charlotte Lee", "10", "Group B")
            )
            repository.insertStudents(mockStudents)

            val mockQuizQuestions = listOf(
                Question(text = "What is the capital of France?", type = "MCQ", optionA = "London", optionB = "Paris", optionC = "Rome", optionD = "Berlin", correctAnswer = "B", quizId = 0),
                Question(text = "Which planet is known as the Red Planet?", type = "MCQ", optionA = "Venus", optionB = "Saturn", optionC = "Mars", optionD = "Jupiter", correctAnswer = "C", quizId = 0),
                Question(text = "Kotlin is developed by JetBrains.", type = "TRUE_FALSE", optionA = "True", optionB = "False", optionC = "", optionD = "", correctAnswer = "A", quizId = 0)
            )
            repository.createQuiz(
                Quiz(title = "Geography & Tech Quickie", description = "Basic general knowledge quiz"),
                mockQuizQuestions
            )

            _statusMessage.value = "Mock database seeded with 10 students and 1 quick quiz!"
        }
    }
}
