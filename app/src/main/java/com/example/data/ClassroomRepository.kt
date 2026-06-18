package com.example.data

import kotlinx.coroutines.flow.Flow

class ClassroomRepository(private val db: ClassroomDatabase) {
    private val studentDao = db.studentDao()
    private val quizDao = db.quizDao()
    private val historyDao = db.historyDao()

    // Students
    val allStudents: Flow<List<Student>> = studentDao.getAllStudents()
    val allClassSections: Flow<List<String>> = studentDao.getClassSections()

    fun getStudentsByClass(classSection: String): Flow<List<Student>> {
        return studentDao.getStudentsByClass(classSection)
    }

    suspend fun getStudentById(studentId: String): Student? {
        return studentDao.getStudentById(studentId)
    }

    suspend fun insertStudent(student: Student) {
        studentDao.insertStudent(student)
    }

    suspend fun insertStudents(students: List<Student>) {
        studentDao.insertStudents(students)
    }

    suspend fun updateStudent(student: Student) {
        studentDao.updateStudent(student)
    }

    suspend fun deleteStudent(student: Student) {
        studentDao.deleteStudent(student)
    }

    suspend fun deleteAllStudents() {
        studentDao.deleteAllStudents()
    }

    // Quizzes
    val allQuizzes: Flow<List<Quiz>> = quizDao.getAllQuizzes()

    suspend fun getQuizById(id: Int): Quiz? {
        return quizDao.getQuizById(id)
    }

    suspend fun createQuiz(quiz: Quiz, questions: List<Question>): Int {
        val quizId = quizDao.insertQuiz(quiz).toInt()
        val questionsWithQuizId = questions.map { it.copy(quizId = quizId) }
        quizDao.insertQuestions(questionsWithQuizId)
        return quizId
    }

    suspend fun updateQuiz(quiz: Quiz, questions: List<Question>) {
        quizDao.insertQuiz(quiz)
        quizDao.deleteQuestionsForQuiz(quiz.id)
        val questionsWithQuizId = questions.map { it.copy(quizId = quiz.id) }
        quizDao.insertQuestions(questionsWithQuizId)
    }

    suspend fun deleteQuiz(quiz: Quiz) {
        quizDao.deleteQuiz(quiz)
    }

    // Questions
    fun getQuestionsForQuiz(quizId: Int): Flow<List<Question>> {
        return quizDao.getQuestionsForQuiz(quizId)
    }

    suspend fun getQuestionsForQuizSync(quizId: Int): List<Question> {
        return quizDao.getQuestionsForQuizSync(quizId)
    }

    // Histories
    val allHistories: Flow<List<QuizHistory>> = historyDao.getAllHistories()

    suspend fun getHistoryById(id: Int): QuizHistory? {
        return historyDao.getHistoryById(id)
    }

    suspend fun insertHistory(history: QuizHistory): Int {
        return historyDao.insertHistory(history).toInt()
    }

    suspend fun deleteHistory(history: QuizHistory) {
        historyDao.deleteHistory(history)
    }

    // Scans
    fun getScanResultsForHistory(historyId: Int): Flow<List<ScanResult>> {
        return historyDao.getScanResultsForHistory(historyId)
    }

    suspend fun getScanResultsForHistorySync(historyId: Int): List<ScanResult> {
        return historyDao.getScanResultsForHistorySync(historyId)
    }

    suspend fun insertScanResult(result: ScanResult) {
        historyDao.insertScanResult(result)
    }
}
