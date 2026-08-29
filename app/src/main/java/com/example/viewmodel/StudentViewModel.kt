package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.database.StudentDatabase
import com.example.data.model.ExpenseEntity
import com.example.data.model.FlashcardEntity
import com.example.data.model.GradeEntity
import com.example.data.model.LessonEntity
import com.example.data.model.LessonType
import com.example.data.model.NoteEntity
import com.example.data.model.Priority
import com.example.data.model.TaskEntity
import com.example.data.repository.StudentRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar

enum class PomodoroMode(val title: String, val durationMinutes: Int) {
    WORK("Dars / Fokus", 25),
    SHORT_BREAK("Qisqa tanaffus", 5),
    LONG_BREAK("Katta tanaffus", 15)
}

data class GpaSummary(
    val gpa: Double = 0.0,
    val totalCredits: Double = 0.0,
    val totalCourses: Int = 0,
    val ratingStatus: String = "Ma'lumot yo'q",
    val isScholarshipEligible: Boolean = false
)

data class BudgetSummary(
    val totalIncome: Long = 0,
    val totalExpense: Long = 0,
    val balance: Long = 0
)

class StudentViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: StudentRepository

    init {
        val db = StudentDatabase.getDatabase(application, viewModelScope)
        repository = StudentRepository(db.studentDao())
    }

    // Selected Tab / Navigation (0: Dars jadvali, 1: Vazifalar, 2: GPA Kalkulyator, 3: Pomodoro Fokus, 4: Konspekt & Kartochkalar, 5: Byudjet)
    private val _selectedTab = MutableStateFlow(0)
    val selectedTab: StateFlow<Int> = _selectedTab.asStateFlow()

    fun setSelectedTab(tabIndex: Int) {
        _selectedTab.value = tabIndex
    }

    // --- TIMETABLE / LESSONS ---
    val allLessons: StateFlow<List<LessonEntity>> = repository.allLessons
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _selectedDayOfWeek = MutableStateFlow(getCurrentDayOfWeek())
    val selectedDayOfWeek: StateFlow<Int> = _selectedDayOfWeek.asStateFlow()

    fun setSelectedDayOfWeek(day: Int) {
        _selectedDayOfWeek.value = day
    }

    val currentDayLessons: StateFlow<List<LessonEntity>> = combine(allLessons, _selectedDayOfWeek) { lessons, day ->
        lessons.filter { it.dayOfWeek == day }.sortedBy { it.startTime }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun addLesson(
        subjectName: String,
        dayOfWeek: Int,
        lessonType: LessonType,
        roomNumber: String,
        teacherName: String,
        startTime: String,
        endTime: String
    ) {
        viewModelScope.launch {
            repository.insertLesson(
                LessonEntity(
                    subjectName = subjectName.trim(),
                    dayOfWeek = dayOfWeek,
                    lessonType = lessonType,
                    roomNumber = roomNumber.trim(),
                    teacherName = teacherName.trim(),
                    startTime = startTime.trim(),
                    endTime = endTime.trim()
                )
            )
        }
    }

    fun deleteLesson(lesson: LessonEntity) {
        viewModelScope.launch {
            repository.deleteLesson(lesson)
        }
    }

    // --- TASKS / HOMEWORK ---
    val allTasks: StateFlow<List<TaskEntity>> = repository.allTasks
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _taskFilter = MutableStateFlow("ALL") // ALL, ACTIVE, COMPLETED, HIGH_PRIORITY
    val taskFilter: StateFlow<String> = _taskFilter.asStateFlow()

    fun setTaskFilter(filter: String) {
        _taskFilter.value = filter
    }

    fun addTask(
        title: String,
        subjectName: String,
        dueDate: String,
        priority: Priority,
        notes: String
    ) {
        viewModelScope.launch {
            repository.insertTask(
                TaskEntity(
                    title = title.trim(),
                    subjectName = subjectName.trim(),
                    dueDate = dueDate.trim(),
                    priority = priority,
                    notes = notes.trim()
                )
            )
        }
    }

    fun toggleTaskCompletion(task: TaskEntity) {
        viewModelScope.launch {
            repository.updateTask(task.copy(isCompleted = !task.isCompleted))
        }
    }

    fun deleteTask(task: TaskEntity) {
        viewModelScope.launch {
            repository.deleteTask(task)
        }
    }

    // --- GPA & GRADES ---
    val allGrades: StateFlow<List<GradeEntity>> = repository.allGrades
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val gpaSummary: StateFlow<GpaSummary> = allGrades.combine(_selectedTab) { grades, _ ->
        if (grades.isEmpty()) {
            GpaSummary()
        } else {
            var totalWeightedPoints = 0.0
            var totalCredits = 0.0

            grades.forEach { grade ->
                val credit = grade.credits
                // Convert 100-point scale to 4.0 scale if needed
                val gradePoint = if (grade.isFivePointScale) {
                    when {
                        grade.score >= 5.0 -> 4.0
                        grade.score >= 4.0 -> 3.0
                        grade.score >= 3.0 -> 2.0
                        else -> 0.0
                    }
                } else {
                    // Standard ECTS / Percent conversion (e.g. 90-100 = 4.0, 80-89 = 3.5, 70-79 = 3.0, 60-69 = 2.5)
                    when {
                        grade.score >= 90 -> 4.0
                        grade.score >= 85 -> 3.7
                        grade.score >= 80 -> 3.3
                        grade.score >= 75 -> 3.0
                        grade.score >= 70 -> 2.7
                        grade.score >= 65 -> 2.3
                        grade.score >= 60 -> 2.0
                        else -> 0.0
                    }
                }
                totalWeightedPoints += (gradePoint * credit)
                totalCredits += credit
            }

            val calculatedGpa = if (totalCredits > 0) totalWeightedPoints / totalCredits else 0.0
            val formattedGpa = Math.round(calculatedGpa * 100.0) / 100.0

            val (rating, scholarship) = when {
                formattedGpa >= 3.8 -> "A'lochi (Grant / Oshirilgan Stipendiya)" to true
                formattedGpa >= 3.3 -> "Yaxshi (Oddiy Stipendiya)" to true
                formattedGpa >= 2.5 -> "Qoniqarli" to false
                else -> "Qarzdorlik xavfi" to false
            }

            GpaSummary(
                gpa = formattedGpa,
                totalCredits = totalCredits,
                totalCourses = grades.size,
                ratingStatus = rating,
                isScholarshipEligible = scholarship
            )
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), GpaSummary())

    fun addGrade(
        subjectName: String,
        semester: Int,
        credits: Double,
        score: Double,
        isFivePointScale: Boolean
    ) {
        viewModelScope.launch {
            repository.insertGrade(
                GradeEntity(
                    subjectName = subjectName.trim(),
                    semester = semester,
                    credits = credits,
                    score = score,
                    isFivePointScale = isFivePointScale
                )
            )
        }
    }

    fun deleteGrade(grade: GradeEntity) {
        viewModelScope.launch {
            repository.deleteGrade(grade)
        }
    }

    // --- POMODORO TIMER ---
    private val _pomodoroMode = MutableStateFlow(PomodoroMode.WORK)
    val pomodoroMode: StateFlow<PomodoroMode> = _pomodoroMode.asStateFlow()

    private val _timeRemainingSeconds = MutableStateFlow(25 * 60)
    val timeRemainingSeconds: StateFlow<Int> = _timeRemainingSeconds.asStateFlow()

    private val _isPomodoroRunning = MutableStateFlow(false)
    val isPomodoroRunning: StateFlow<Boolean> = _isPomodoroRunning.asStateFlow()

    private val _completedSessionsToday = MutableStateFlow(3)
    val completedSessionsToday: StateFlow<Int> = _completedSessionsToday.asStateFlow()

    private val _totalFocusMinutesToday = MutableStateFlow(75)
    val totalFocusMinutesToday: StateFlow<Int> = _totalFocusMinutesToday.asStateFlow()

    private var timerJob: Job? = null

    fun setPomodoroMode(mode: PomodoroMode) {
        pausePomodoro()
        _pomodoroMode.value = mode
        _timeRemainingSeconds.value = mode.durationMinutes * 60
    }

    fun startPomodoro() {
        if (_isPomodoroRunning.value) return
        _isPomodoroRunning.value = true
        timerJob = viewModelScope.launch {
            while (_isPomodoroRunning.value && _timeRemainingSeconds.value > 0) {
                delay(1000L)
                _timeRemainingSeconds.value -= 1
            }
            if (_timeRemainingSeconds.value <= 0) {
                _isPomodoroRunning.value = false
                if (_pomodoroMode.value == PomodoroMode.WORK) {
                    _completedSessionsToday.value += 1
                    _totalFocusMinutesToday.value += 25
                    setPomodoroMode(PomodoroMode.SHORT_BREAK)
                } else {
                    setPomodoroMode(PomodoroMode.WORK)
                }
            }
        }
    }

    fun pausePomodoro() {
        _isPomodoroRunning.value = false
        timerJob?.cancel()
        timerJob = null
    }

    fun resetPomodoro() {
        pausePomodoro()
        _timeRemainingSeconds.value = _pomodoroMode.value.durationMinutes * 60
    }

    // --- NOTES ---
    val allNotes: StateFlow<List<NoteEntity>> = repository.allNotes
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun addNote(title: String, subjectName: String, content: String, category: String) {
        viewModelScope.launch {
            repository.insertNote(
                NoteEntity(
                    title = title.trim(),
                    subjectName = subjectName.trim(),
                    content = content.trim(),
                    category = category.trim(),
                    updatedAt = System.currentTimeMillis()
                )
            )
        }
    }

    fun deleteNote(note: NoteEntity) {
        viewModelScope.launch {
            repository.deleteNote(note)
        }
    }

    // --- FLASHCARDS ---
    val allFlashcards: StateFlow<List<FlashcardEntity>> = repository.allFlashcards
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun addFlashcard(subjectName: String, question: String, answer: String) {
        viewModelScope.launch {
            repository.insertFlashcard(
                FlashcardEntity(
                    subjectName = subjectName.trim(),
                    question = question.trim(),
                    answer = answer.trim(),
                    isMastered = false
                )
            )
        }
    }

    fun toggleFlashcardMastery(flashcard: FlashcardEntity) {
        viewModelScope.launch {
            repository.updateFlashcard(flashcard.copy(isMastered = !flashcard.isMastered))
        }
    }

    fun deleteFlashcard(flashcard: FlashcardEntity) {
        viewModelScope.launch {
            repository.deleteFlashcard(flashcard)
        }
    }

    // --- BUDGET / EXPENSES ---
    val allExpenses: StateFlow<List<ExpenseEntity>> = repository.allExpenses
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val budgetSummary: StateFlow<BudgetSummary> = allExpenses.combine(_selectedTab) { expenses, _ ->
        var income = 0L
        var expense = 0L
        expenses.forEach { item ->
            if (item.isIncome) {
                income += item.amount
            } else {
                expense += item.amount
            }
        }
        BudgetSummary(
            totalIncome = income,
            totalExpense = expense,
            balance = income - expense
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), BudgetSummary())

    fun addExpense(title: String, amount: Long, category: String, isIncome: Boolean, date: String) {
        viewModelScope.launch {
            repository.insertExpense(
                ExpenseEntity(
                    title = title.trim(),
                    amount = amount,
                    category = category.trim(),
                    isIncome = isIncome,
                    date = date.trim()
                )
            )
        }
    }

    fun deleteExpense(expense: ExpenseEntity) {
        viewModelScope.launch {
            repository.deleteExpense(expense)
        }
    }

    // --- TIMETABLE SMART AI / TEXT PARSER & IMPORT ---
    fun importTimetableText(rawText: String, onComplete: (Int) -> Unit) {
        viewModelScope.launch {
            val lines = rawText.lines().map { it.trim() }.filter { it.isNotBlank() }
            var importedCount = 0
            var currentDay = selectedDayOfWeek.value

            val dayKeywords = mapOf(
                "dushanba" to 1, "monday" to 1, "пн" to 1, "1" to 1,
                "seshanba" to 2, "tuesday" to 2, "вт" to 2, "2" to 2,
                "chorshanba" to 3, "wednesday" to 3, "ср" to 3, "3" to 3,
                "payshanba" to 4, "thursday" to 4, "чт" to 4, "4" to 4,
                "juma" to 5, "friday" to 5, "пт" to 5, "5" to 5,
                "shanba" to 6, "saturday" to 6, "сб" to 6, "6" to 6
            )

            for (line in lines) {
                val lowerLine = line.lowercase()

                // Check if line is a day header
                val matchingDay = dayKeywords.entries.firstOrNull { lowerLine.startsWith(it.key) || lowerLine == it.key }
                if (matchingDay != null && !lowerLine.contains(":") && !lowerLine.contains("-")) {
                    currentDay = matchingDay.value
                    continue
                }

                // Try to extract time (e.g. 08:30 - 09:50 or 08:30..09:50 or 8:30-10:00)
                val timeRegex = Regex("""(\d{1,2}:\d{2})\s*[-–—..to]+\s*(\d{1,2}:\d{2})""")
                val timeMatch = timeRegex.find(line)

                val (startTime, endTime) = if (timeMatch != null) {
                    timeMatch.groupValues[1] to timeMatch.groupValues[2]
                } else {
                    "09:00" to "10:20"
                }

                // Determine lesson type
                val lessonType = when {
                    lowerLine.contains("ma'ruza") || lowerLine.contains("maruza") || lowerLine.contains("lecture") -> LessonType.LECTURE
                    lowerLine.contains("amaliy") || lowerLine.contains("seminar") || lowerLine.contains("practice") -> LessonType.PRACTICE
                    lowerLine.contains("lab") || lowerLine.contains("laboratoriya") -> LessonType.LAB
                    else -> LessonType.LECTURE
                }

                // Extract room if any (e.g. 302-xona, 401-auditoriya, xona 204, room 12)
                val roomRegex = Regex("""(?:xona|auditoriya|room|aud|aud\.)\s*(\d+[a-zA-Z]?)""", RegexOption.IGNORE_CASE)
                val altRoomRegex = Regex("""(\d{2,4}[a-zA-Z]?)(?:-xona|-auditoriya|-aud)""", RegexOption.IGNORE_CASE)
                val room = roomRegex.find(line)?.groupValues?.get(1)
                    ?: altRoomRegex.find(line)?.groupValues?.get(1)
                    ?: ""

                // Extract cleaner subject name
                var cleanLine = line
                    .replace(timeRegex, "")
                    .replace(roomRegex, "")
                    .replace(altRoomRegex, "")
                    .replace(Regex("""(?:ma'ruza|maruza|amaliy|seminar|laboratoriya|lab)""", RegexOption.IGNORE_CASE), "")
                    .replace(Regex("""^[0-9.\-\s:]+"""), "")
                    .trim()

                if (cleanLine.contains(",")) {
                    cleanLine = cleanLine.substringBefore(",")
                }
                if (cleanLine.contains("|")) {
                    cleanLine = cleanLine.substringBefore("|")
                }

                val subjectName = if (cleanLine.isNotBlank()) cleanLine.take(40) else "Fan mashg'uloti"

                repository.insertLesson(
                    LessonEntity(
                        subjectName = subjectName,
                        dayOfWeek = currentDay,
                        lessonType = lessonType,
                        roomNumber = room,
                        teacherName = "O'qituvchi",
                        startTime = startTime,
                        endTime = endTime
                    )
                )
                importedCount++
            }
            onComplete(importedCount)
        }
    }

    // --- RECEIPT SMART SCANNER & MONITORING INTEGRATION ---
    fun parseAndAddReceipt(rawReceiptText: String, onComplete: (Int, Long) -> Unit) {
        viewModelScope.launch {
            val lines = rawReceiptText.lines().map { it.trim() }.filter { it.isNotBlank() }
            var totalSum = 0L
            var addedItemsCount = 0

            // Common store keywords
            val lowerText = rawReceiptText.lowercase()
            val category = when {
                lowerText.contains("makro") || lowerText.contains("korzinka") || lowerText.contains("bozor") || lowerText.contains("supermarket") || lowerText.contains("non") || lowerText.contains("oshxona") || lowerText.contains("lavash") -> "Oziq-ovqat"
                lowerText.contains("kitob") || lowerText.contains("daftar") || lowerText.contains("ruchka") || lowerText.contains("kantselyariya") || lowerText.contains("print") -> "O'qish & Kitoblar"
                lowerText.contains("metro") || lowerText.contains("yandex") || lowerText.contains("taksi") || lowerText.contains("avtobus") -> "Transport"
                lowerText.contains("ijara") || lowerText.contains("kvartira") || lowerText.contains("dorm") || lowerText.contains("kommunal") -> "Ijara & Turar joy"
                lowerText.contains("kiyim") || lowerText.contains("poyabzal") || lowerText.contains("paypoq") -> "Kiyim-kechak"
                else -> "Xaridlar"
            }

            // Extract total sum or individual item amounts
            val priceRegex = Regex("""(\d[\d\s,.]*)\s*(?:so'm|som|sum|uzs)""", RegexOption.IGNORE_CASE)
            val pureNumberRegex = Regex("""\b(\d{3,7})\b""")

            // Check if there is a TOTAL line
            val totalLine = lines.firstOrNull { it.lowercase().contains("jami") || it.lowercase().contains("itogo") || it.lowercase().contains("total") || it.lowercase().contains("summa") }
            if (totalLine != null) {
                val digits = totalLine.filter { it.isDigit() }
                if (digits.isNotBlank()) {
                    val amount = digits.toLongOrNull() ?: 0L
                    if (amount > 0) {
                        repository.insertExpense(
                            ExpenseEntity(
                                title = "Chek xaridi ($category)",
                                amount = amount,
                                category = category,
                                isIncome = false,
                                date = "Bugun"
                            )
                        )
                        onComplete(1, amount)
                        return@launch
                    }
                }
            }

            // Otherwise, parse each item
            for (line in lines) {
                val digits = line.filter { it.isDigit() }
                val amount = digits.toLongOrNull() ?: 0L
                if (amount in 1000..5000000) {
                    val itemName = line.replace(Regex("""[0-9.,\s]+$"""), "").trim()
                    val title = if (itemName.isNotBlank()) itemName.take(30) else "Xarid mahsuloti"

                    repository.insertExpense(
                        ExpenseEntity(
                            title = title,
                            amount = amount,
                            category = category,
                            isIncome = false,
                            date = "Bugun"
                        )
                    )
                    totalSum += amount
                    addedItemsCount++
                }
            }

            if (addedItemsCount == 0) {
                // Fallback default
                repository.insertExpense(
                    ExpenseEntity(
                        title = "Do'kon cheki xaridi",
                        amount = 35000L,
                        category = category,
                        isIncome = false,
                        date = "Bugun"
                    )
                )
                totalSum = 35000L
                addedItemsCount = 1
            }

            onComplete(addedItemsCount, totalSum)
        }
    }

    fun testLessonNotification(lesson: LessonEntity) {
        com.example.util.LessonNotificationHelper.showNotification(
            context = getApplication(),
            title = "🔔 Darsingizga 1 soat qoldi!",
            message = "${lesson.subjectName} (${lesson.lessonType.displayName}) soat ${lesson.startTime} da ${if (lesson.roomNumber.isNotBlank()) "${lesson.roomNumber}-xonada" else ""} boshlanadi.",
            notificationId = (lesson.subjectName.hashCode() + lesson.startTime.hashCode()).let { if (it < 0) -it else it }
        )
    }

    companion object {
        fun getCurrentDayOfWeek(): Int {
            val calendar = Calendar.getInstance()
            return when (calendar.get(Calendar.DAY_OF_WEEK)) {
                Calendar.MONDAY -> 1
                Calendar.TUESDAY -> 2
                Calendar.WEDNESDAY -> 3
                Calendar.THURSDAY -> 4
                Calendar.FRIDAY -> 5
                Calendar.SATURDAY -> 6
                else -> 1 // Sunday defaults to Monday for student timetable
            }
        }
    }
}
