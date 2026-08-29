package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Grade
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.GradeEntity
import com.example.ui.components.EmptyStateCard
import com.example.viewmodel.StudentViewModel

@Composable
fun GpaCalculatorScreen(
    viewModel: StudentViewModel,
    modifier: Modifier = Modifier
) {
    val grades by viewModel.allGrades.collectAsStateWithLifecycle()
    val gpaSummary by viewModel.gpaSummary.collectAsStateWithLifecycle()
    var showAddDialog by remember { mutableStateOf(false) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.testTag("add_grade_fab")
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Baho qo'shish"
                )
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 88.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // GPA Hero Highlight Card
            item {
                GpaHeroCard(
                    gpa = gpaSummary.gpa,
                    totalCredits = gpaSummary.totalCredits,
                    coursesCount = gpaSummary.totalCourses,
                    ratingStatus = gpaSummary.ratingStatus,
                    isScholarship = gpaSummary.isScholarshipEligible
                )
            }

            // Target GPA Simulator
            item {
                TargetGpaSimulatorCard(currentGpa = gpaSummary.gpa, currentCredits = gpaSummary.totalCredits)
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Fanlar va baholar ro'yxati",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "${grades.size} ta fan",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (grades.isEmpty()) {
                item {
                    EmptyStateCard(
                        title = "Hozircha baholar kiritilmagan",
                        description = "Fanlar va kreditlarni qo'shing, tizim avtomatik sizning GPA ko'rsatkichingizni hisoblab beradi.",
                        icon = Icons.Default.Calculate
                    )
                }
            } else {
                items(grades, key = { it.id }) { grade ->
                    GradeItemCard(
                        grade = grade,
                        onDelete = { viewModel.deleteGrade(grade) }
                    )
                }
            }
        }
    }

    if (showAddDialog) {
        AddGradeDialog(
            onDismiss = { showAddDialog = false },
            onConfirm = { subject, semester, credits, score, isFivePoint ->
                viewModel.addGrade(subject, semester, credits, score, isFivePoint)
                showAddDialog = false
            }
        )
    }
}

@Composable
fun GpaHeroCard(
    gpa: Double,
    totalCredits: Double,
    coursesCount: Int,
    ratingStatus: String,
    isScholarship: Boolean,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = modifier
            .fillMaxWidth()
            .testTag("gpa_hero_card")
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Umumiy GPA Ko'rsatkichi",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            text = String.format("%.2f", gpa),
                            style = MaterialTheme.typography.displayMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            text = " / 4.00",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f),
                            modifier = Modifier.padding(bottom = 6.dp, start = 4.dp)
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .size(60.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.EmojiEvents,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(32.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Surface(
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.School,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Kreditlar: ${totalCredits.toInt()}",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Text(
                        text = ratingStatus,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold,
                        color = if (isScholarship) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}

@Composable
fun TargetGpaSimulatorCard(
    currentGpa: Double,
    currentCredits: Double,
    modifier: Modifier = Modifier
) {
    var targetGpaInput by remember { mutableStateOf("3.80") }
    var upcomingCreditsInput by remember { mutableStateOf("30") }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.TrendingUp,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Maqsadli GPA Simulyatori",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = targetGpaInput,
                    onValueChange = { targetGpaInput = it },
                    label = { Text("Kutilayotgan GPA") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = upcomingCreditsInput,
                    onValueChange = { upcomingCreditsInput = it },
                    label = { Text("Keyingi kreditlar") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }

            val targetGpa = targetGpaInput.toDoubleOrNull() ?: 3.8
            val upcomingCredits = upcomingCreditsInput.toDoubleOrNull() ?: 30.0

            val requiredNextGpa = if (upcomingCredits > 0) {
                val totalRequiredPoints = targetGpa * (currentCredits + upcomingCredits)
                val currentPoints = currentGpa * currentCredits
                (totalRequiredPoints - currentPoints) / upcomingCredits
            } else 0.0

            Spacer(modifier = Modifier.height(10.dp))

            val formattedRequired = Math.round(requiredNextGpa * 100.0) / 100.0
            val message = when {
                formattedRequired > 4.0 -> "Bu maqsadga yetishish uchun qo'shimcha kreditlar kerak bo'ladi."
                formattedRequired <= 0 -> "Siz allaqachon ushbu maqsaddan yuqori natijadasiz! 🎉"
                else -> "Keyingi semestrda o'rtacha GPA $formattedRequired ball olishingiz zarur."
            }

            Surface(
                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.padding(10.dp)
                )
            }
        }
    }
}

@Composable
fun GradeItemCard(
    grade: GradeEntity,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val gradePoint = if (grade.isFivePointScale) {
        when {
            grade.score >= 5.0 -> 4.0
            grade.score >= 4.0 -> 3.0
            grade.score >= 3.0 -> 2.0
            else -> 0.0
        }
    } else {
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

    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        shape = RoundedCornerShape(14.dp),
        modifier = modifier
            .fillMaxWidth()
            .testTag("grade_item_${grade.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = grade.subjectName,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = "${grade.credits.toInt()} kredit",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "${grade.semester}-semestr",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = if (grade.isFivePointScale) "${grade.score.toInt()} baho" else "${grade.score.toInt()} ball",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "GPA: $gradePoint",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.secondary,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "O'chirish",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun AddGradeDialog(
    onDismiss: () -> Unit,
    onConfirm: (subject: String, semester: Int, credits: Double, score: Double, isFivePoint: Boolean) -> Unit
) {
    var subjectName by remember { mutableStateOf("") }
    var semesterText by remember { mutableStateOf("1") }
    var creditsText by remember { mutableStateOf("4") }
    var scoreText by remember { mutableStateOf("88") }
    var isFivePointScale by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Yangi fan bahosini kiritish",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = subjectName,
                    onValueChange = { subjectName = it },
                    label = { Text("Fan nomi *") },
                    placeholder = { Text("Masalan: Ma'lumotlar bazasi") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("grade_subject_input")
                )

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = creditsText,
                        onValueChange = { creditsText = it },
                        label = { Text("Kredit (ECTS)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = semesterText,
                        onValueChange = { semesterText = it },
                        label = { Text("Semestr") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                OutlinedTextField(
                    value = scoreText,
                    onValueChange = { scoreText = it },
                    label = { Text(if (isFivePointScale) "Baho (2-5)" else "Ball (0-100)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "5-ballik baholash tizimi",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Switch(
                        checked = isFivePointScale,
                        onCheckedChange = {
                            isFivePointScale = it
                            if (it && (scoreText.toDoubleOrNull() ?: 0.0) > 5.0) {
                                scoreText = "5"
                            } else if (!it && (scoreText.toDoubleOrNull() ?: 0.0) <= 5.0) {
                                scoreText = "85"
                            }
                        }
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val credits = creditsText.toDoubleOrNull() ?: 4.0
                    val semester = semesterText.toIntOrNull() ?: 1
                    val score = scoreText.toDoubleOrNull() ?: 85.0
                    if (subjectName.isNotBlank()) {
                        onConfirm(subjectName, semester, credits, score, isFivePointScale)
                    }
                },
                enabled = subjectName.isNotBlank(),
                modifier = Modifier.testTag("confirm_add_grade")
            ) {
                Text("Hisoblashga qo'shish")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Bekor qilish")
            }
        }
    )
}
