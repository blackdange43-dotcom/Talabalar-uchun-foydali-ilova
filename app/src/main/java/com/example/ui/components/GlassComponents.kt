package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Functions
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Science
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.BaselineShift
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.ChartBlue
import com.example.ui.theme.ChartGreen
import com.example.ui.theme.ChartOrange
import com.example.ui.theme.ChartPurple

/**
 * iPhone 17 Style Frosted Glassmorphism Card
 */
@Composable
fun IosGlassCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(22.dp),
    containerColor: Color? = null,
    borderColor: Color? = null,
    elevation: Dp = 4.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit
) {
    val isDark = isSystemInDarkTheme()

    val defaultBg = containerColor ?: if (isDark) {
        Color(0xCC1A2338)
    } else {
        Color(0xEAFFFFFF)
    }

    val defaultBorder = borderColor ?: if (isDark) {
        Color(0x2EFFFFFF)
    } else {
        Color(0x99FFFFFF)
    }

    val glassBorderBrush = Brush.verticalGradient(
        colors = listOf(
            defaultBorder,
            defaultBorder.copy(alpha = 0.2f)
        )
    )

    Card(
        shape = shape,
        colors = CardDefaults.cardColors(containerColor = defaultBg),
        border = BorderStroke(1.2.dp, glassBorderBrush),
        elevation = CardDefaults.cardElevation(defaultElevation = elevation),
        modifier = modifier
            .then(
                if (onClick != null) Modifier.clickable { onClick() } else Modifier
            )
    ) {
        content()
    }
}

/**
 * iPhone 17 Style Segmented Pill Control
 */
@Composable
fun IosSegmentedControl(
    items: List<String>,
    selectedIndex: Int,
    onIndexSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
    icons: List<ImageVector?> = emptyList()
) {
    val isDark = isSystemInDarkTheme()
    val pillBg = if (isDark) Color(0xFF1E293B).copy(alpha = 0.8f) else Color(0xFFE2E8F0).copy(alpha = 0.8f)
    val activePillBg = if (isDark) Color(0xFF334155) else Color.White

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = pillBg,
        border = BorderStroke(1.dp, if (isDark) Color(0x1FFFFFFF) else Color(0x66FFFFFF)),
        modifier = modifier
            .fillMaxWidth()
            .height(44.dp)
            .padding(2.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            items.forEachIndexed { index, title ->
                val isSelected = selectedIndex == index
                val textColor by animateColorAsState(
                    targetValue = if (isSelected) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                    },
                    animationSpec = tween(200),
                    label = "textColor"
                )

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (isSelected) activePillBg else Color.Transparent)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) { onIndexSelected(index) }
                        .padding(horizontal = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        val icon = icons.getOrNull(index)
                        if (icon != null) {
                            Icon(
                                imageVector = icon,
                                contentDescription = null,
                                tint = textColor,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                        }
                        Text(
                            text = title,
                            fontSize = 12.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = textColor,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

/**
 * Mathematical Formula Data Model
 */
data class MathFormula(
    val id: String,
    val title: String,
    val subject: String,
    val latexFormula: String,
    val renderedFormula: String,
    val description: String,
    val variables: List<FormulaVariable>,
    val defaultCalculation: ((Map<String, Double>) -> Double)? = null,
    val resultUnit: String = ""
)

data class FormulaVariable(
    val symbol: String,
    val name: String,
    val unit: String,
    val defaultValue: Double
)

/**
 * Pre-configured Formula Vault for Students
 */
val PredefinedFormulas = listOf(
    MathFormula(
        id = "archimedes",
        title = "Arximed kuchi (Gidrostatika)",
        subject = "Fizika",
        latexFormula = "F_A = \\rho \\cdot g \\cdot V",
        renderedFormula = "F_A = ρ · g · V",
        description = "Suyuqlik yoki gazga botirilgan jismga ta'sir qiluvchi itarib chiqaruvchi kuch.",
        variables = listOf(
            FormulaVariable("ρ", "Suyuqlik zichligi", "kg/m³", 1000.0),
            FormulaVariable("g", "Erkin tushish tezlanishi", "m/s²", 9.8),
            FormulaVariable("V", "Botgan jism hajmi", "m³", 0.005)
        ),
        defaultCalculation = { v ->
            val rho = v["ρ"] ?: 1000.0
            val g = v["g"] ?: 9.8
            val vol = v["V"] ?: 0.005
            rho * g * vol
        },
        resultUnit = "N (Nyuton)"
    ),
    MathFormula(
        id = "newton2",
        title = "Nyutonning 2-qonuni (Dinamika)",
        subject = "Fizika",
        latexFormula = "F = m \\cdot a",
        renderedFormula = "F = m · a",
        description = "Jismga berilgan kuch uning massasi va olgan tezlanishi ko'paytmasiga teng.",
        variables = listOf(
            FormulaVariable("m", "Jism massasi", "kg", 15.0),
            FormulaVariable("a", "Tezlanish", "m/s²", 4.0)
        ),
        defaultCalculation = { v ->
            val m = v["m"] ?: 15.0
            val a = v["a"] ?: 4.0
            m * a
        },
        resultUnit = "N (Nyuton)"
    ),
    MathFormula(
        id = "gravity",
        title = "Butun olam tortishish qonuni",
        subject = "Fizika",
        latexFormula = "F = G \\cdot \\frac{m_1 \\cdot m_2}{r^2}",
        renderedFormula = "F = G · (m₁ · m₂) / r²",
        description = "Ikkita jism orasidagi gravitatsion o'zaro ta'sir kuchi.",
        variables = listOf(
            FormulaVariable("m₁", "1-jism massasi", "kg", 100.0),
            FormulaVariable("m₂", "2-jism massasi", "kg", 200.0),
            FormulaVariable("r", "Oraliq masofa", "m", 5.0)
        ),
        defaultCalculation = { v ->
            val gConst = 6.6743e-11
            val m1 = v["m₁"] ?: 100.0
            val m2 = v["m₂"] ?: 200.0
            val r = v["r"] ?: 5.0
            if (r != 0.0) (gConst * m1 * m2) / (r * r) else 0.0
        },
        resultUnit = "N"
    ),
    MathFormula(
        id = "kinetic_energy",
        title = "Kinetik energiya",
        subject = "Fizika",
        latexFormula = "E_k = \\frac{m \\cdot v^2}{2}",
        renderedFormula = "E_k = (m · v²) / 2",
        description = "Harakatdagi jismning kinetik energiyasi.",
        variables = listOf(
            FormulaVariable("m", "Massa", "kg", 1200.0),
            FormulaVariable("v", "Tezlik", "m/s", 20.0)
        ),
        defaultCalculation = { v ->
            val m = v["m"] ?: 1200.0
            val vel = v["v"] ?: 20.0
            0.5 * m * vel * vel
        },
        resultUnit = "J (Joul)"
    ),
    MathFormula(
        id = "quadratic_roots",
        title = "Kvadrat tenglama ildizlari",
        subject = "Matematika",
        latexFormula = "x_{1,2} = \\frac{-b \\pm \\sqrt{b^2 - 4ac}}{2a}",
        renderedFormula = "x₁,₂ = (-b ± √(b² - 4ac)) / (2a)",
        description = "ax² + bx + c = 0 kvadrat tenglama diskriminant va ildizlari.",
        variables = listOf(
            FormulaVariable("a", "Koeffitsiyent a", "", 1.0),
            FormulaVariable("b", "Koeffitsiyent b", "", -5.0),
            FormulaVariable("c", "Ozod had c", "", 6.0)
        ),
        defaultCalculation = { v ->
            val a = v["a"] ?: 1.0
            val b = v["b"] ?: -5.0
            val c = v["c"] ?: 6.0
            val d = b * b - 4 * a * c
            if (d >= 0 && a != 0.0) (-b + Math.sqrt(d)) / (2 * a) else Double.NaN
        },
        resultUnit = "x₁ qiymati (D = b² - 4ac)"
    ),
    MathFormula(
        id = "pythagoras",
        title = "Pifagor teoremasi (Gipotenuza)",
        subject = "Matematika",
        latexFormula = "c = \\sqrt{a^2 + b^2}",
        renderedFormula = "c = √(a² + b²)",
        description = "To'g'ri burchakli uchburchak gipotenuzasi formulasi.",
        variables = listOf(
            FormulaVariable("a", "1-katet", "sm", 3.0),
            FormulaVariable("b", "2-katet", "sm", 4.0)
        ),
        defaultCalculation = { v ->
            val a = v["a"] ?: 3.0
            val b = v["b"] ?: 4.0
            Math.sqrt(a * a + b * b)
        },
        resultUnit = "sm (Gipotenuza c)"
    ),
    MathFormula(
        id = "ohm_law",
        title = "Zanjir qismi uchun Om qonuni",
        subject = "Fizika / Elektrotexnika",
        latexFormula = "I = \\frac{U}{R}",
        renderedFormula = "I = U / R",
        description = "Tok kuchi kuchlanishga to'g'ri, qarshilikka teskari proporsionaldir.",
        variables = listOf(
            FormulaVariable("U", "Kuchlanish", "V (Volt)", 220.0),
            FormulaVariable("R", "Qarshilik", "Ω (Om)", 44.0)
        ),
        defaultCalculation = { v ->
            val u = v["U"] ?: 220.0
            val r = v["R"] ?: 44.0
            if (r != 0.0) u / r else 0.0
        },
        resultUnit = "A (Amper)"
    )
)

/**
 * Dedicated Math Formula Card with High-Definition Typography and Live Calculation Solver
 */
@Composable
fun MathFormulaCard(
    formula: MathFormula,
    modifier: Modifier = Modifier
) {
    var isCalculatorExpanded by remember { mutableStateOf(false) }
    val clipboardManager = LocalClipboardManager.current
    var copiedNotice by remember { mutableStateOf(false) }

    // Input values for variables
    val inputValues = remember {
        mutableStateOf(formula.variables.associate { it.symbol to it.defaultValue.toString() }.toMutableMap())
    }

    IosGlassCard(
        modifier = modifier
            .fillMaxWidth()
            .testTag("formula_card_${formula.id}"),
        elevation = 3.dp
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            // Category & Action Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = when (formula.subject) {
                        "Fizika" -> ChartPurple.copy(alpha = 0.15f)
                        "Matematika" -> ChartBlue.copy(alpha = 0.15f)
                        else -> ChartGreen.copy(alpha = 0.15f)
                    },
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = formula.subject,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = when (formula.subject) {
                            "Fizika" -> ChartPurple
                            "Matematika" -> ChartBlue
                            else -> ChartGreen
                        },
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = {
                            clipboardManager.setText(AnnotatedString(formula.renderedFormula))
                            copiedNotice = true
                        },
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.ContentCopy,
                            contentDescription = "Nusxa olish",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                            modifier = Modifier.size(16.dp)
                        )
                    }

                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.8f),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.clickable { isCalculatorExpanded = !isCalculatorExpanded }
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Calculate,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (isCalculatorExpanded) "Yopish" else "Hisoblash",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Title
            Text(
                text = formula.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(10.dp))

            // High-Fidelity Math Glass Banner
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = formula.renderedFormula,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.ExtraBold,
                        fontFamily = FontFamily.Serif,
                        fontStyle = FontStyle.Italic,
                        color = MaterialTheme.colorScheme.primary,
                        textAlign = TextAlign.Center,
                        letterSpacing = 1.sp
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = formula.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Variables Legend
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                formula.variables.forEach { v ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = v.symbol,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Serif,
                                fontStyle = FontStyle.Italic,
                                color = MaterialTheme.colorScheme.primary,
                                fontSize = 13.sp,
                                modifier = Modifier.width(24.dp)
                            )
                            Text(
                                text = "– ${v.name}",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (v.unit.isNotBlank()) {
                            Text(
                                text = "[${v.unit}]",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                            )
                        }
                    }
                }
            }

            // Interactive Live Calculator Panel
            if (isCalculatorExpanded && formula.defaultCalculation != null) {
                Spacer(modifier = Modifier.height(12.dp))

                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Science,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Interaktiv Formula Hisoblagichi",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Variable inputs
                        formula.variables.forEach { v ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 3.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${v.symbol}:",
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Serif,
                                    fontSize = 14.sp,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.width(28.dp)
                                )

                                val currentVal = inputValues.value[v.symbol] ?: v.defaultValue.toString()
                                OutlinedTextField(
                                    value = currentVal,
                                    onValueChange = { newVal ->
                                        val map = inputValues.value.toMutableMap()
                                        map[v.symbol] = newVal
                                        inputValues.value = map
                                    },
                                    label = { Text("${v.name} (${v.unit})") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // Live Result
                        val parsedVars = inputValues.value.mapValues { it.value.toDoubleOrNull() ?: 0.0 }
                        val result = formula.defaultCalculation.invoke(parsedVars)
                        val formattedResult = if (result.isNaN()) "Haqiqiy ildiz yo'q (D < 0)" else String.format("%.3f", result)

                        Surface(
                            color = MaterialTheme.colorScheme.primary,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Natija:",
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                                Text(
                                    text = "$formattedResult ${formula.resultUnit}",
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 16.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
