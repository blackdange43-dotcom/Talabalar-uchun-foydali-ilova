package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class LessonType(val displayName: String) {
    LECTURE("Ma'ruza"),
    PRACTICE("Amaliyot"),
    SEMINAR("Seminar"),
    LAB("Laboratoriya")
}

@Entity(tableName = "lessons")
data class LessonEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val dayOfWeek: Int, // 1: Dushanba, 2: Seshanba, 3: Chorshanba, 4: Payshanba, 5: Juma, 6: Shanba
    val subjectName: String,
    val lessonType: LessonType = LessonType.LECTURE,
    val roomNumber: String = "",
    val teacherName: String = "",
    val startTime: String, // "08:30"
    val endTime: String,   // "09:50"
    val buildingOrLink: String = ""
)

enum class Priority(val displayName: String) {
    HIGH("Yuqori"),
    MEDIUM("O'rta"),
    LOW("Past")
}

@Entity(tableName = "tasks")
data class TaskEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val subjectName: String,
    val dueDate: String, // "2026-08-30" or descriptive
    val isCompleted: Boolean = false,
    val priority: Priority = Priority.MEDIUM,
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "grades")
data class GradeEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val subjectName: String,
    val semester: Int = 1,
    val credits: Double = 4.0,
    val score: Double = 86.0, // 0 - 100 or 1 - 5
    val isFivePointScale: Boolean = false
)

@Entity(tableName = "notes")
data class NoteEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val subjectName: String,
    val content: String,
    val category: String = "Umumiy",
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "flashcards")
data class FlashcardEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val subjectName: String,
    val question: String,
    val answer: String,
    val isMastered: Boolean = false
)

@Entity(tableName = "expenses")
data class ExpenseEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val amount: Long, // so'mda
    val category: String, // "Tushlik", "Yo'l kira", "Ijara", "Kitoblar", "Boshqa"
    val isIncome: Boolean = false, // true = Stipendiya/Daromad, false = Xarajat
    val date: String
)
