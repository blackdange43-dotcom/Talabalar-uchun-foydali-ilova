package com.example.data.repository

import com.example.data.dao.StudentDao
import com.example.data.model.ExpenseEntity
import com.example.data.model.FlashcardEntity
import com.example.data.model.GradeEntity
import com.example.data.model.LessonEntity
import com.example.data.model.NoteEntity
import com.example.data.model.TaskEntity
import kotlinx.coroutines.flow.Flow

class StudentRepository(private val dao: StudentDao) {

    // Lessons
    val allLessons: Flow<List<LessonEntity>> = dao.getAllLessons()
    fun getLessonsForDay(day: Int): Flow<List<LessonEntity>> = dao.getLessonsForDay(day)
    suspend fun insertLesson(lesson: LessonEntity) = dao.insertLesson(lesson)
    suspend fun updateLesson(lesson: LessonEntity) = dao.updateLesson(lesson)
    suspend fun deleteLesson(lesson: LessonEntity) = dao.deleteLesson(lesson)

    // Tasks
    val allTasks: Flow<List<TaskEntity>> = dao.getAllTasks()
    suspend fun insertTask(task: TaskEntity) = dao.insertTask(task)
    suspend fun updateTask(task: TaskEntity) = dao.updateTask(task)
    suspend fun deleteTask(task: TaskEntity) = dao.deleteTask(task)

    // Grades
    val allGrades: Flow<List<GradeEntity>> = dao.getAllGrades()
    fun getGradesForSemester(semester: Int): Flow<List<GradeEntity>> = dao.getGradesForSemester(semester)
    suspend fun insertGrade(grade: GradeEntity) = dao.insertGrade(grade)
    suspend fun updateGrade(grade: GradeEntity) = dao.updateGrade(grade)
    suspend fun deleteGrade(grade: GradeEntity) = dao.deleteGrade(grade)

    // Notes
    val allNotes: Flow<List<NoteEntity>> = dao.getAllNotes()
    suspend fun insertNote(note: NoteEntity) = dao.insertNote(note)
    suspend fun updateNote(note: NoteEntity) = dao.updateNote(note)
    suspend fun deleteNote(note: NoteEntity) = dao.deleteNote(note)

    // Flashcards
    val allFlashcards: Flow<List<FlashcardEntity>> = dao.getAllFlashcards()
    suspend fun insertFlashcard(flashcard: FlashcardEntity) = dao.insertFlashcard(flashcard)
    suspend fun updateFlashcard(flashcard: FlashcardEntity) = dao.updateFlashcard(flashcard)
    suspend fun deleteFlashcard(flashcard: FlashcardEntity) = dao.deleteFlashcard(flashcard)

    // Expenses
    val allExpenses: Flow<List<ExpenseEntity>> = dao.getAllExpenses()
    suspend fun insertExpense(expense: ExpenseEntity) = dao.insertExpense(expense)
    suspend fun deleteExpense(expense: ExpenseEntity) = dao.deleteExpense(expense)
}
