package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.components.IosGlassCard
import com.example.ui.components.IosSegmentedControl
import com.example.ui.components.MetricCard
import com.example.ui.theme.ChartBlue
import com.example.ui.theme.ChartGreen
import com.example.ui.theme.ChartOrange
import com.example.ui.theme.ChartPink
import com.example.ui.theme.ChartPurple
import com.example.viewmodel.PomodoroMode
import com.example.viewmodel.StudentViewModel

@Composable
fun PomodoroScreen(
    viewModel: StudentViewModel,
    modifier: Modifier = Modifier
) {
    val currentMode by viewModel.pomodoroMode.collectAsStateWithLifecycle()
    val remainingSeconds by viewModel.timeRemainingSeconds.collectAsStateWithLifecycle()
    val isRunning by viewModel.isPomodoroRunning.collectAsStateWithLifecycle()
    val sessionsToday by viewModel.completedSessionsToday.collectAsStateWithLifecycle()
    val totalFocusMinutes by viewModel.totalFocusMinutesToday.collectAsStateWithLifecycle()

    val totalDurationSeconds = currentMode.durationMinutes * 60
    val progress = if (totalDurationSeconds > 0) {
        remainingSeconds.toFloat() / totalDurationSeconds.toFloat()
    } else 0f

    val animatedProgress by animateFloatAsState(targetValue = progress, label = "pomodoro_progress")

    val minutes = remainingSeconds / 60
    val seconds = remainingSeconds % 60
    val formattedTime = String.format("%02d:%02d", minutes, seconds)

    val modeOptions = listOf("Dars (25d)", "Tanaffus (5d)", "Katta (15d)")
    val selectedModeIndex = when (currentMode) {
        PomodoroMode.WORK -> 0
        PomodoroMode.SHORT_BREAK -> 1
        PomodoroMode.LONG_BREAK -> 2
    }

    val primaryColor = when (currentMode) {
        PomodoroMode.WORK -> ChartBlue
        PomodoroMode.SHORT_BREAK -> ChartGreen
        PomodoroMode.LONG_BREAK -> ChartPurple
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 8.dp, bottom = 88.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // iOS Segmented Mode Selector
        item {
            IosSegmentedControl(
                items = modeOptions,
                selectedIndex = selectedModeIndex,
                onIndexSelected = { index ->
                    val newMode = when (index) {
                        0 -> PomodoroMode.WORK
                        1 -> PomodoroMode.SHORT_BREAK
                        2 -> PomodoroMode.LONG_BREAK
                        else -> PomodoroMode.WORK
                    }
                    viewModel.setPomodoroMode(newMode)
                }
            )
        }

        // Circular Timer Glass Card
        item {
            IosGlassCard(
                shape = RoundedCornerShape(28.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("pomodoro_card")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    val trackColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)

                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.size(240.dp)
                    ) {
                        Canvas(modifier = Modifier.size(220.dp)) {
                            // Background track
                            drawCircle(
                                color = trackColor,
                                style = Stroke(width = 16.dp.toPx(), cap = StrokeCap.Round)
                            )
                            // Animated progress
                            drawArc(
                                brush = Brush.sweepGradient(
                                    listOf(
                                        primaryColor.copy(alpha = 0.7f),
                                        primaryColor,
                                        primaryColor.copy(alpha = 0.9f)
                                    )
                                ),
                                startAngle = -90f,
                                sweepAngle = 360f * animatedProgress,
                                useCenter = false,
                                style = Stroke(width = 16.dp.toPx(), cap = StrokeCap.Round)
                            )
                        }

                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = formattedTime,
                                style = MaterialTheme.typography.displayLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.onSurface,
                                letterSpacing = 2.sp
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Surface(
                                color = primaryColor.copy(alpha = 0.15f),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text(
                                    text = currentMode.title,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = primaryColor,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    // Timer Controls
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(18.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(
                            onClick = { viewModel.resetPomodoro() },
                            shape = CircleShape,
                            modifier = Modifier
                                .size(56.dp)
                                .testTag("reset_pomodoro_button"),
                            contentPadding = PaddingValues(0.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = "Qayta o'rnatish",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Button(
                            onClick = {
                                if (isRunning) viewModel.pausePomodoro() else viewModel.startPomodoro()
                            },
                            shape = RoundedCornerShape(20.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = primaryColor),
                            modifier = Modifier
                                .height(56.dp)
                                .width(150.dp)
                                .testTag("toggle_pomodoro_button")
                        ) {
                            Icon(
                                imageVector = if (isRunning) Icons.Default.Pause else Icons.Default.PlayArrow,
                                contentDescription = null,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (isRunning) "Pauza" else "Boshlash",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                }
            }
        }

        // Stats Row with Glass Cards
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                MetricCard(
                    title = "Bugungi fokus",
                    value = "$totalFocusMinutes daqiqa",
                    subtitle = "Samarali dars vaqti",
                    icon = Icons.Default.LocalFireDepartment,
                    containerColor = ChartOrange.copy(alpha = 0.15f),
                    contentColor = ChartOrange,
                    modifier = Modifier.weight(1f)
                )
                MetricCard(
                    title = "Tugallangan seanslar",
                    value = "$sessionsToday ta",
                    subtitle = "Pomodoro doiralari",
                    icon = Icons.Default.Timer,
                    containerColor = ChartPurple.copy(alpha = 0.15f),
                    contentColor = ChartPurple,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Student Study Hacks Section
        item {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Lightbulb,
                        contentDescription = null,
                        tint = ChartOrange,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Talabalar uchun o'rganish texnikalari",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }

                StudyTipGlassCard(
                    title = "Pomodoro qoidasi (25/5)",
                    description = "25 daqiqa faqat bitta darsga to'liq diqqat qarating (telefonni ovozsiz qiling), so'ngra 5 daqiqa miyangizga dam bering.",
                    accentColor = ChartBlue
                )

                StudyTipGlassCard(
                    title = "Faol eslash (Active Recall)",
                    description = "Kitobni qayta-qayta o'qishdan ko'ra, mavzuni o'qib bo'lgach kitobni yopib, eslaganlaringizni oq qog'ozga yozish yoki gapirib berish 300% samaraliroq.",
                    accentColor = ChartPurple
                )

                StudyTipGlassCard(
                    title = "Spaced Repetition (Oraliq takrorlash)",
                    description = "Yangi mavzuni 1 kundan keyin, 3 kundan keyin va 1 haftadan keyin qisqa qaytarsangiz, ma'lumot uzoq muddatli xotiraga o'tadi.",
                    accentColor = ChartGreen
                )
            }
        }
    }
}

@Composable
fun StudyTipGlassCard(
    title: String,
    description: String,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    IosGlassCard(
        shape = RoundedCornerShape(18.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = accentColor
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                lineHeight = 18.sp
            )
        }
    }
}
