package com.example.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.dao.StudentDao
import com.example.data.model.ExpenseEntity
import com.example.data.model.FlashcardEntity
import com.example.data.model.GradeEntity
import com.example.data.model.LessonEntity
import com.example.data.model.LessonType
import com.example.data.model.NoteEntity
import com.example.data.model.Priority
import com.example.data.model.TaskEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        LessonEntity::class,
        TaskEntity::class,
        GradeEntity::class,
        NoteEntity::class,
        FlashcardEntity::class,
        ExpenseEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class StudentDatabase : RoomDatabase() {

    abstract fun studentDao(): StudentDao

    companion object {
        @Volatile
        private var INSTANCE: StudentDatabase? = null

        fun getDatabase(context: Context, scope: CoroutineScope): StudentDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    StudentDatabase::class.java,
                    "talaba_hamrohi_database"
                )
                    .addCallback(DatabaseCallback(scope))
                    .build()
                INSTANCE = instance
                instance
            }
        }

        private class DatabaseCallback(
            private val scope: CoroutineScope
        ) : RoomDatabase.Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                INSTANCE?.let { database ->
                    scope.launch(Dispatchers.IO) {
                        populateInitialData(database.studentDao())
                    }
                }
            }
        }

        private suspend fun populateInitialData(dao: StudentDao) {
            // Seed sample timetable
            dao.insertLesson(
                LessonEntity(
                    dayOfWeek = 1,
                    subjectName = "Oliy Matematika",
                    lessonType = LessonType.LECTURE,
                    roomNumber = "302-auditoriya",
                    teacherName = "Prof. Qodirov A.B.",
                    startTime = "08:30",
                    endTime = "09:50"
                )
            )
            dao.insertLesson(
                LessonEntity(
                    dayOfWeek = 1,
                    subjectName = "Dasturlash Asoslari (Kotlin)",
                    lessonType = LessonType.LAB,
                    roomNumber = "Kompyuter Lab 4",
                    teacherName = "Dots. Rahimov S.",
                    startTime = "10:00",
                    endTime = "11:20"
                )
            )
            dao.insertLesson(
                LessonEntity(
                    dayOfWeek = 2,
                    subjectName = "Ma'lumotlar Tuzilmasi va Algoritmlar",
                    lessonType = LessonType.LECTURE,
                    roomNumber = "Bosh bino, 214",
                    teacherName = "Prof. Yusupov T.",
                    startTime = "08:30",
                    endTime = "09:50"
                )
            )
            dao.insertLesson(
                LessonEntity(
                    dayOfWeek = 2,
                    subjectName = "Xorijiy Til (Ingliz tili - B2)",
                    lessonType = LessonType.PRACTICE,
                    roomNumber = "108-xona",
                    teacherName = "Karimova D.",
                    startTime = "10:00",
                    endTime = "11:20"
                )
            )
            dao.insertLesson(
                LessonEntity(
                    dayOfWeek = 3,
                    subjectName = "Kiberxavfsizlik Asoslari",
                    lessonType = LessonType.SEMINAR,
                    roomNumber = "415-auditoriya",
                    teacherName = "Tursunov M.",
                    startTime = "11:30",
                    endTime = "12:50"
                )
            )

            // Seed sample tasks
            dao.insertTask(
                TaskEntity(
                    title = "Algoritmlar bo'yicha mustaqil ish tayyorlash",
                    subjectName = "Ma'lumotlar Tuzilmasi",
                    dueDate = "Ertaga, 23:59",
                    priority = Priority.HIGH,
                    notes = "Dijkstra va Kruskal algoritmlarini taqqoslash grafigi bilan"
                )
            )
            dao.insertTask(
                TaskEntity(
                    title = "Oliy matematika 3-laboratoriya hisoboti",
                    subjectName = "Oliy Matematika",
                    dueDate = "Juma kuni",
                    priority = Priority.MEDIUM,
                    notes = "Differensial tenglamalar yechimi tekshirilsin"
                )
            )
            dao.insertTask(
                TaskEntity(
                    title = "Ingliz tili essay yozish (300 so'z)",
                    subjectName = "Ingliz tili",
                    dueDate = "Dushanba",
                    priority = Priority.LOW,
                    notes = "Mavzu: AI in Higher Education"
                )
            )

            // Seed sample grades for GPA
            dao.insertGrade(
                GradeEntity(
                    subjectName = "Dasturlash Asoslari",
                    semester = 1,
                    credits = 6.0,
                    score = 92.0
                )
            )
            dao.insertGrade(
                GradeEntity(
                    subjectName = "Oliy Matematika I",
                    semester = 1,
                    credits = 5.0,
                    score = 88.0
                )
            )
            dao.insertGrade(
                GradeEntity(
                    subjectName = "Fizika",
                    semester = 1,
                    credits = 4.0,
                    score = 85.0
                )
            )
            dao.insertGrade(
                GradeEntity(
                    subjectName = "Ingliz tili",
                    semester = 1,
                    credits = 3.0,
                    score = 95.0
                )
            )

            // Seed sample flashcards
            dao.insertFlashcard(
                FlashcardEntity(
                    subjectName = "Fizika",
                    question = "Arximed kuchi formulasi qanday?",
                    answer = "F_A = ρ · g · V\nBunda: ρ — suyuqlik zichligi (kg/m³), g — erkin tushish tezlanishi (9.8 m/s²), V — botgan qism hajmi (m³).",
                    isMastered = false
                )
            )
            dao.insertFlashcard(
                FlashcardEntity(
                    subjectName = "Fizika",
                    question = "Nyutonning ikkinchi qonuni formulasi?",
                    answer = "F = m · a (Kuch = massa · tezlanish)",
                    isMastered = true
                )
            )
            dao.insertFlashcard(
                FlashcardEntity(
                    subjectName = "Matematika",
                    question = "Kvadrat tenglama ildizlari (Diskriminant)",
                    answer = "D = b² - 4ac\nx₁,₂ = (-b ± √D) / (2a)",
                    isMastered = false
                )
            )
            dao.insertFlashcard(
                FlashcardEntity(
                    subjectName = "Dasturlash",
                    question = "Kotlin tilida 'val' va 'var' farqi nima?",
                    answer = "'val' — o'zgarmas (immutable, read-only), 'var' — o'zgaruvchan (mutable) qiymat saqlaydi.",
                    isMastered = false
                )
            )
            dao.insertFlashcard(
                FlashcardEntity(
                    subjectName = "Algoritmlar",
                    question = "Binary Search (Ikkilik qidiruv) ning vaqt murakkabligi qanday?",
                    answer = "O(log n) — bunda massiv oldindan tartiblangan (sorted) bo'lishi shart.",
                    isMastered = true
                )
            )

            // Seed sample notes
            dao.insertNote(
                NoteEntity(
                    title = "Fizika: Gidrostatika va Dinamika formulalari",
                    subjectName = "Fizika",
                    content = "1. Arximed kuchi: F_A = ρ · g · V\n2. Nyuton II qonuni: F = m · a\n3. Butun olam tortishish: F = G · (m₁ · m₂) / r²\n4. Kinetik energiya: E_k = (m · v²) / 2\n5. Potensial energiya: E_p = m · g · h\n6. Om qonuni: I = U / R",
                    category = "Formula"
                )
            )
            dao.insertNote(
                NoteEntity(
                    title = "Feynman o'rganish texnikasi",
                    subjectName = "Foydali maslahat",
                    content = "1. Mavzuni tanlang.\n2. Uni 10 yoshli bolaga tushuntirgandek sodda so'zlar bilan tushuntiring.\n3. Tushunmagan yoki unutgan joylaringizni aniqlab, kitobga qayting.\n4. Qisqa va lo'nda analogiyalar bilan mustahkamlang.",
                    category = "Metodika"
                )
            )

            // Seed sample budget
            dao.insertExpense(
                ExpenseEntity(
                    title = "Oylik Stipendiya (A'lo)",
                    amount = 1100000,
                    category = "Stipendiya",
                    isIncome = true,
                    date = "2026-08-25"
                )
            )
            dao.insertExpense(
                ExpenseEntity(
                    title = "Yotoqxona / Ijara to'lovi",
                    amount = 450000,
                    category = "Ijara",
                    isIncome = false,
                    date = "2026-08-26"
                )
            )
            dao.insertExpense(
                ExpenseEntity(
                    title = "O'quv qo'llanmalari va daftar",
                    amount = 75000,
                    category = "Kitoblar",
                    isIncome = false,
                    date = "2026-08-27"
                )
            )
        }
    }
}
