package com.example.jeetracker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Ink = Color(0xFF100D0B)
private val CardInk = Color(0xFF201916)
private val Amber = Color(0xFFFF9B45)
private val Cyan = Color(0xFF58C8D8)
private val Purple = Color(0xFF9B8BFF)
private val Muted = Color(0xFFB8AAA2)

private enum class AppTab(val label: String, val symbol: String) {
    HOME("Home", "⌂"),
    SYLLABUS("Syllabus", "▤"),
    STUDY("Study", "◷"),
    TESTS("Tests", "✓"),
    INSIGHTS("Insights", "▥"),
    QUESTIONS("Questions", "☆")
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { JeeTrackerApp() }
    }
}

@Composable
private fun JeeTrackerApp() {
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    var studiedMinutes by rememberSaveable { mutableIntStateOf(0) }
    var targetMinutes by rememberSaveable { mutableIntStateOf(0) }
    var dialog by rememberSaveable { mutableStateOf<String?>(null) }

    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Amber,
            secondary = Cyan,
            tertiary = Purple,
            background = Ink,
            surface = CardInk
        )
    ) {
        Scaffold(
            containerColor = Ink,
            bottomBar = {
                NavigationBar(
                    containerColor = Color(0xFF19120F),
                    tonalElevation = 0.dp
                ) {
                    AppTab.values().forEachIndexed { index, tab ->
                        NavigationBarItem(
                            selected = selectedTab == index,
                            onClick = { selectedTab = index },
                            icon = { Text(tab.symbol, fontSize = 19.sp) },
                            label = {
                                Text(tab.label, fontSize = 9.sp, maxLines = 1)
                            },
                            alwaysShowLabel = true,
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = Amber,
                                selectedTextColor = Amber,
                                unselectedIconColor = Muted,
                                unselectedTextColor = Muted,
                                indicatorColor = Color(0xFF38271C)
                            )
                        )
                    }
                }
            }
        ) { padding ->
            Box(
                Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .background(
                        Brush.verticalGradient(
                            listOf(Color(0xFF17110E), Ink, Color(0xFF071817))
                        )
                    )
            ) {
                ScienceBackdrop()

                when (AppTab.values()[selectedTab]) {
                    AppTab.HOME -> HomeScreen(
                        studiedMinutes = studiedMinutes,
                        targetMinutes = targetMinutes,
                        onLogStudy = { dialog = "study" },
                        onSetTarget = { dialog = "target" }
                    )
                    AppTab.SYLLABUS -> SyllabusScreen()
                    AppTab.STUDY -> StudyScreen(
                        studiedMinutes = studiedMinutes,
                        targetMinutes = targetMinutes,
                        onLogStudy = { dialog = "study" },
                        onSetTarget = { dialog = "target" }
                    )
                    AppTab.TESTS -> TestsScreen()
                    AppTab.INSIGHTS -> InsightsScreen()
                    AppTab.QUESTIONS -> QuestionsScreen()
                }
            }
        }

        when (dialog) {
            "study" -> NumberEntryDialog(
                title = "Log study time",
                label = "Minutes studied",
                onDismiss = { dialog = null },
                onSave = {
                    studiedMinutes += it
                    dialog = null
                }
            )
            "target" -> NumberEntryDialog(
                title = "Set daily study target",
                label = "Target minutes per day",
                onDismiss = { dialog = null },
                onSave = {
                    targetMinutes = it
                    dialog = null
                }
            )
        }
    }
}

@Composable
private fun ScienceBackdrop() {
    Canvas(Modifier.fillMaxSize()) {
        val center = Offset(size.width * 0.88f, size.height * 0.12f)
        drawOval(
            color = Color(0x22FF9B45),
            topLeft = Offset(center.x - 100.dp.toPx(), center.y - 34.dp.toPx()),
            size = Size(200.dp.toPx(), 68.dp.toPx()),
            style = Stroke(width = 1.dp.toPx())
        )
        drawOval(
            color = Color(0x2258C8D8),
            topLeft = Offset(center.x - 80.dp.toPx(), center.y - 48.dp.toPx()),
            size = Size(160.dp.toPx(), 96.dp.toPx()),
            style = Stroke(width = 1.dp.toPx())
        )
        drawCircle(
            color = Amber.copy(alpha = 0.65f),
            radius = 2.dp.toPx(),
            center = center
        )
    }
}

@Composable
private fun HomeScreen(
    studiedMinutes: Int,
    targetMinutes: Int,
    onLogStudy: () -> Unit,
    onSetTarget: () -> Unit
) {
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("JEE PREP • 2026", color = Amber, fontSize = 12.sp, letterSpacing = 2.sp)
        Text(
            "Your preparation,\nin focus.",
            color = Color.White,
            fontSize = 30.sp,
            lineHeight = 35.sp,
            fontWeight = FontWeight.Bold
        )

        Card(
            colors = CardDefaults.cardColors(containerColor = CardInk),
            shape = RoundedCornerShape(24.dp)
        ) {
            Column(
                Modifier.fillMaxWidth().padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("TODAY’S STUDY", color = Muted, fontSize = 12.sp, letterSpacing = 1.5.sp)
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        formatMinutes(studiedMinutes),
                        color = Color.White,
                        fontSize = 34.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        if (targetMinutes > 0) "of ${formatMinutes(targetMinutes)} target"
                        else "target not set",
                        color = Muted,
                        modifier = Modifier.padding(bottom = 5.dp)
                    )
                }
                ProgressLine(
                    progress = if (targetMinutes > 0)
                        studiedMinutes.toFloat() / targetMinutes
                    else 0f,
                    color = Amber
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(onClick = onLogStudy) {
                        Text("＋ Log study")
                    }
                    OutlinedButton(onClick = onSetTarget) {
                        Text(if (targetMinutes > 0) "Edit target" else "Set target")
                    }
                }
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            StatTile(
                modifier = Modifier.weight(1f),
                title = "SYLLABUS",
                value = "0%",
                detail = "Progress starts with your chapters",
                accent = Cyan
            )
            StatTile(
                modifier = Modifier.weight(1f),
                title = "NEXT EXAM",
                value = "—",
                detail = "Exam date not set",
                accent = Purple
            )
        }

        Text("Subjects", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
        SubjectRow("Physics", "Not started", Cyan)
        SubjectRow("Chemistry", "Not started", Amber)
        SubjectRow("Mathematics", "Not started", Purple)

        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFF211915)),
            shape = RoundedCornerShape(20.dp)
        ) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Highlights", color = Amber, fontWeight = FontWeight.Bold)
                Text("Your highest study day, recent mock score and weekly recap will appear here.")
                Text("No study or test history yet.", color = Muted, fontSize = 13.sp)
            }
        }
    }
}

@Composable
private fun StatTile(
    modifier: Modifier,
    title: String,
    value: String,
    detail: String,
    accent: Color
) {
    Card(
        modifier = modifier.heightIn(min = 122.dp),
        colors = CardDefaults.cardColors(containerColor = CardInk),
        shape = RoundedCornerShape(20.dp)
    ) {
        Column(
            Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(title, color = accent, fontSize = 10.sp, letterSpacing = 1.sp)
            Text(value, color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Text(detail, color = Muted, fontSize = 11.sp, lineHeight = 15.sp)
        }
    }
}

@Composable
private fun SubjectRow(name: String, status: String, color: Color) {
    Card(
        colors = CardDefaults.cardColors(containerColor = CardInk),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(name, color = Color.White, fontWeight = FontWeight.Medium)
                Spacer(Modifier.weight(1f))
                Text(status, color = Muted, fontSize = 12.sp)
            }
            ProgressLine(0f, color)
        }
    }
}

@Composable
private fun ProgressLine(progress: Float, color: Color) {
    Box(
        Modifier
            .fillMaxWidth()
            .height(7.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(Color(0xFF413630))
    ) {
        Box(
            Modifier
                .fillMaxWidth(progress.coerceIn(0f, 1f))
                .fillMaxHeight()
                .background(color)
        )
    }
}

@Composable
private fun SyllabusScreen() {
    SimpleScreen(
        title = "Syllabus",
        subtitle = "JEE Main and Advanced • 2026"
    ) {
        Text("Physics, Chemistry and Mathematics will be tracked separately for each exam.")
        Text("Chapter and topic checklists will be seeded from the official syllabus PDFs you uploaded.")
    }
}

@Composable
private fun StudyScreen(
    studiedMinutes: Int,
    targetMinutes: Int,
    onLogStudy: () -> Unit,
    onSetTarget: () -> Unit
) {
    SimpleScreen(title = "Study", subtitle = "Manual study tracking") {
        Text("Today: ${formatMinutes(studiedMinutes)} studied")
        Text(
            if (targetMinutes > 0) "Daily target: ${formatMinutes(targetMinutes)}"
            else "Set a daily target to track your progress."
        )
        Button(onClick = onLogStudy) { Text("＋ Log study time") }
        OutlinedButton(onClick = onSetTarget) { Text("Set daily target") }
        Text("Study entries will be linked to a subject and chapter in the full logging flow.")
    }
}

@Composable
private fun TestsScreen() {
    SimpleScreen(title = "Tests", subtitle = "Practice and review") {
        Text("Chapter-wise  •  Subject-wise  •  Full-length  •  PYQ")
        Text("Uploaded papers, answer keys and response sheets will feed test attempts and analysis.")
        Text("After a test is added, this area will show marks, accuracy, time and question-level review.")
    }
}

@Composable
private fun InsightsScreen() {
    SimpleScreen(title = "Insights", subtitle = "Last 7 days • Month history • Recap") {
        Text("Study-hour graphs, mock trends and chapter strengths will appear as data is recorded.")
        Text("No history to chart yet.")
    }
}

@Composable
private fun QuestionsScreen() {
    var showWrong by rememberSaveable { mutableStateOf(false) }

    SimpleScreen(title = "Questions", subtitle = "Your question library") {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
                selected = !showWrong,
                onClick = { showWrong = false },
                label = { Text("Bookmarks") }
            )
            FilterChip(
                selected = showWrong,
                onClick = { showWrong = true },
                label = { Text("Wrong / Error Book") }
            )
        }
        Text(
            if (showWrong) "Questions you mark wrong will be collected here."
            else "Bookmarked questions will be collected here."
        )
    }
}

@Composable
private fun SimpleScreen(
    title: String,
    subtitle: String,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(title, color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Bold)
        Text(subtitle, color = Amber)
        Card(
            colors = CardDefaults.cardColors(containerColor = CardInk),
            shape = RoundedCornerShape(22.dp)
        ) {
            Column(
                Modifier.fillMaxWidth().padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                content = content
            )
        }
    }
}

@Composable
private fun NumberEntryDialog(
    title: String,
    label: String,
    onDismiss: () -> Unit,
    onSave: (Int) -> Unit
) {
    var value by rememberSaveable { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            OutlinedTextField(
                value = value,
                onValueChange = { value = it.filter(Char::isDigit) },
                label = { Text(label) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            )
        },
        confirmButton = {
            TextButton(onClick = { value.toIntOrNull()?.let(onSave) }) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

private fun formatMinutes(minutes: Int): String =
    if (minutes < 60) "${minutes}m"
    else "${minutes / 60}h ${minutes % 60}m"
