package com.example.ui

import kotlinx.coroutines.*
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Circle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.result.PickVisualMediaRequest
import android.net.Uri
import androidx.navigation.NavController
import com.example.data.Course
import com.example.data.Task
import com.example.ui.theme.LimeGreen
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

private fun getDailyRunDownText(day: String): String {
    return when(day) {
        "Mon" -> "💡 Cognitive Priming: Spend 10 mins skimming CIET 362 (Software Reliability) slides before your 10:00 AM block. Skimming beforehand builds familiar neural hooks.\n🎯 Implementation Intention: At 1:00 PM on campus, open Prof. Malcolm's IT 392 (Research Methods) guidelines and outline your thesis problem statement.\n⚡ GPA 3.9 Habit: Formulate 5+ precise questions prior to your 5:15 PM departure to activate your brain's background problem-solving."
        "Tue" -> "💡 Micro-Step Activation: At 10:00 AM, write one simple event-handler in Advanced VB.Net. Committing to a 2-minute micro-action completely breaks study inertia.\n🎯 Spaced Practice: At 1:00 PM, sketch a responsive grid layout using Web Design principles. Multi-format testing solidifies retention.\n⚡ GPA 3.9 Habit: Isolate 5 specific styling or coding blockers for our 9:15 PM live tutor review."
        "Wed" -> "💡 Cognitive Offloading: Tackle your biggest Advanced Java assignment task from 10:00 AM - 12:00 PM. Working early prevents decision fatigue and saves mid-week reserve.\n🎯 Deep Consolidation: From 1:00 PM - 3:00 PM, write down logical structures for your coursework.\n⚡ GPA 3.9 Habit: Take 3 screen captures of your progress and share them with your tutor prior to tonight's 6:30 PM coaching meeting."
        "Thu" -> "💡 Schema Building: At 10:00 AM, practice Java multi-threading. Designing real systems builds rich technical schemas.\n🎯 Attentional Focus: At 1:00 PM, read African Studies chapters. Read in a silent space to increase processing speed.\n⚡ GPA 3.9 Habit: Draft 5+ questions. Arrive at C9 lecture hall 10 minutes early to calm your mind before your 6:00 PM class."
        "Fri" -> "💡 Spaced Retrieval: At 10:00 AM, recall CIET 362 & Advanced Java formulas from memory. Active retrieval beats re-reading slides by 150%.\n🎯 Task Batching: Group club activities and script marking from 1:00 PM - 3:00 PM. Completed checklists prevent mid-weekend mental leaks (Zeigarnik effect).\n⚡ GPA 3.9 Habit: Update next week's clean GPA outline by dusk to ensure a completely worry-free weekend rest."
        "Sat" -> "💡 Cognitive Splicing: Jot down code issues before our 10:00 AM session. Co-debugging with your tutor builds expert-level mental maps.\n🎯 Deliberate Practice: Complete Project Management assignments from 2:00 PM - 4:00 PM. Pushing boundaries builds high mastery.\n⚡ GPA 3.9 Habit: Ensure all weekly goals are pushed to GitHub so you can close open mental loops entirely."
        "Sun" -> "💡 Cognitive Rest: Dedicate today to church, family, and a total mental break. Rest allows the brain's default mode network to consolidate skills.\n🎯 Spaced Priming: Skim Monday's Software Reliability slides for just 10 minutes at dusk to lower academic friction.\n⚡ GPA 3.9 Habit: Plan next week's goals with your tutor to start Monday with immediate, laser-focused direction."
        else -> "💡 Cognitive Priming: Spend 10 mins reading active course notes on campus before lectures start.\n🎯 Implementation Intention: Initiate action with a 2-minute micro-task to break study inertia.\n⚡ GPA 3.9 Habit: Check off all 6 custom checklist steps to maintain your amazing momentum!"
    }
}

private fun getDailyLoopSteps(day: String): List<String> {
    return when(day) {
        "Mon" -> listOf(
            "Read Software Reliability fault-tolerance slides on campus (10:00 AM - 12:00 PM)",
            "Read Research Methods thesis layout guidelines on campus (1:00 PM - 3:00 PM)",
            "Identify 5 unresolved concepts regarding failure density and research methods",
            "Upload Software Reliability and Research Methods notes to Godfred before 5:00 PM",
            "Attend IT 392 (Research Methods) at 6:00 PM and CIET 362 (Software Reliability) at 7:30 PM",
            "Complete Monday's journal entry to keep your learning streak high"
        )
        "Tue" -> listOf(
            "Write Advanced VB.Net event handler samples on campus (10:00 AM - 12:00 PM)",
            "Sketch dynamic page-section wireframes for Web Design (1:00 PM - 3:00 PM)",
            "Isolate 5 specific VB.Net layout and CSS styling blockers from practice",
            "Upload VB.Net code drafts and Web Design layouts to Godfred before 5:00 PM",
            "Attend Advanced VB.Net at 6:00 PM and Web Design lecture at 7:30 PM",
            "Complete Tuesday's journal entry and outline Wednesday's goals"
        )
        "Wed" -> listOf(
            "Practice Advanced Java interface structures on campus (10:00 AM - 12:00 PM)",
            "Solve Project Management assignment problems on campus (1:00 PM - 3:00 PM)",
            "Isolate 5 specific questions on Java Collections or Project Management techniques",
            "Upload Java database drafts to Godfred's feedback loop before 5:00 PM",
            "Attend Project Management Coaching meeting with your tutor at 6:30 PM",
            "Complete Wednesday's journal entry and prepare Thursday's plans"
        )
        "Thu" -> listOf(
            "Solve Advanced Java multithreading exercises on campus (10:00 AM - 12:00 PM)",
            "Read African Studies historical chapters on campus (1:00 PM - 3:00 PM)",
            "Isolate 5 conceptual questions regarding Java threads and African history",
            "Upload Java compilation screenshots and African Studies ideas to Godfred before 5:00 PM",
            "Attend Advanced Java at 6:00 PM and African Studies lecture at 7:30 PM",
            "Complete Thursday's journal entry and outline Friday's revision goals"
        )
        "Fri" -> listOf(
            "Review CIET 362 software reliability models and Java slides (10:00 AM - 12:00 PM)",
            "Mark student scripts and perform club tasks with high detail (1:00 PM - 3:00 PM)",
            "Formulate 5 lingering questions about software quality and Thread lifecycles",
            "Deploy and run local compile/build commands on all active code modules",
            "Prepare the custom GPA-accelerator mission outline for next week by dusk",
            "Complete Friday's journal entry to officially archive the week's goals"
        )
        "Sat" -> listOf(
            "Isolate code blocks and bugs to raise at the live coding session",
            "Attend Saturday live pair programming with Godfred (10:00 AM - 1:00 PM)",
            "Isolate 5 design patterns or SQL schema questions during the programming run",
            "Complete key Project Management assignment deliverables (2:00 PM - 4:00 PM)",
            "Push all weekly code edits and system progress to your workspace index",
            "Complete Saturday's journal entry and clear Sunday's rest schedule"
        )
        "Sun" -> listOf(
            "Prioritize Sunday service, offline recovery, and family relaxation",
            "Review your GPA 3.9 progress targets to lock in long-term drive",
            "Conduct a light 20-minute conceptual preview of Software Reliability slides",
            "Create high-level mission and priority outlines for the incoming academic week",
            "Send next week's quick mission overview message to Godfred",
            "Complete Sunday's journal to seal the weekly learning loops"
        )
        else -> listOf(
            "Execute daytime independent course reading blocks on campus",
            "Collect at least 5 sticky questions on key lecture syllabus rules",
            "Submit draft notes and questions to Godfred for feedback review",
            "Attend scheduled evening lectures and take notes on core points",
            "Engage in live unblocking meeting with your tutor to clear study issues",
            "Complete today's journal entry to keep your learning streak high"
        )
    }
}

@Composable
fun HomeScreen(viewModel: AppViewModel, navController: NavController, isMentorMode: Boolean) {
    val tasks by viewModel.tasks.collectAsState()
    val courses by viewModel.courses.collectAsState()
    val allRoutine by viewModel.allRoutine.collectAsState()
    val dailyLoopChecked by viewModel.dailyLoopChecked.collectAsState()
    val currentStreak by viewModel.currentStreak.collectAsState()
    val haptic = LocalHapticFeedback.current
    
    val currentHour = remember { Calendar.getInstance().get(Calendar.HOUR_OF_DAY) }
    val timeOfDay = when (currentHour) {
        in 0..11 -> "Good morning"
        in 12..16 -> "Good afternoon"
        else -> "Good evening"
    }

    val dayNames = listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat")
    val calendar = Calendar.getInstance()
    val todayName = dayNames[calendar.get(Calendar.DAY_OF_WEEK) - 1]

    var selectedDay by remember { mutableStateOf(if (todayName in listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")) todayName else "Mon") }
    val dayRoutine = allRoutine.filter { it.dayOfWeek == selectedDay }

    var showStreakDialog by remember { mutableStateOf(false) }
    var streakMessage by remember { mutableStateOf("") }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        floatingActionButton = {
            if (!isMentorMode) {
                FloatingActionButton(
                    onClick = { 
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        navController.navigate("add_task")
                    },
                    containerColor = LimeGreen,
                    contentColor = Color.Black
                ) {
                    Icon(Icons.Filled.Add, contentDescription = "Add Task")
                }
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 24.dp),
            contentPadding = PaddingValues(top = 24.dp, bottom = 80.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            val tasksRemaining = tasks.count { !it.isCompleted }

            item {
                Column(modifier = Modifier.fillMaxWidth()) {
                    if (isMentorMode) {
                        Text("$timeOfDay, Godfred 👋", style = MaterialTheme.typography.titleLarge, color = Color.White)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            "Here is Excel's progress for today.",
                            style = MaterialTheme.typography.bodyLarge, 
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        Text("$timeOfDay, Excel 👋", style = MaterialTheme.typography.titleLarge, color = Color.White)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            "Ready to maintain your study flow and target that GPA 3.9?",
                            style = MaterialTheme.typography.bodyLarge, 
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Streak & Daily Learning Loop checklist (Student View)
            if (!isMentorMode) {
                item {
                    Card(
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(20.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Daily Learning Loop", style = MaterialTheme.typography.titleMedium, color = Color.White, fontWeight = FontWeight.Bold)
                                    Text("6-step daily criteria from your routine", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .background(LimeGreen.copy(alpha = 0.15f), RoundedCornerShape(12.dp))
                                        .padding(horizontal = 12.dp, vertical = 6.dp)
                                ) {
                                    Text("🔥 $currentStreak Day Streak", color = LimeGreen, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                                }
                            }
                            Spacer(modifier = Modifier.height(16.dp))

                            val steps = getDailyLoopSteps(todayName)

                            steps.forEachIndexed { index, step ->
                                val isChecked = dailyLoopChecked.getOrElse(index) { false }
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { 
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            viewModel.toggleLoopStep(index) 
                                        }
                                        .padding(vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = if (isChecked) Icons.Filled.CheckCircle else Icons.Outlined.Circle,
                                        contentDescription = null,
                                        tint = if (isChecked) LimeGreen else Color.Gray,
                                        modifier = Modifier.size(24.dp)
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text(
                                        text = step,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = if (isChecked) Color.Gray else Color.White
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            val completedCount = dailyLoopChecked.count { it }
                            Button(
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    val success = viewModel.completeDailyLoop()
                                    if (success) {
                                        streakMessage = "Perfect! Your streak has increased. Keep this amazing momentum up, Excel!"
                                        showStreakDialog = true
                                    } else {
                                        streakMessage = if (completedCount < 6) {
                                            "Make sure to check off all 6 steps before locking in your daily streak!"
                                        } else {
                                            "You've already locked in your streak for today! Return tomorrow to keep it going."
                                        }
                                        showStreakDialog = true
                                    }
                                },
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (completedCount == 6) LimeGreen else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f),
                                    contentColor = if (completedCount == 6) Color.Black else Color.Gray
                                ),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text(
                                    if (completedCount == 6) "Lock In Today's Streak! 🔥" else "$completedCount/6 Steps Completed",
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            if (isMentorMode) {
                item {
                    Card(
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(20.dp)) {
                            Text("Excel's Current Standings", style = MaterialTheme.typography.titleMedium, color = Color.White, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(16.dp))
                            
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = LimeGreen)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Active Streak", color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Text("$currentStreak Days 🔥", color = LimeGreen, fontWeight = FontWeight.Bold)
                            }
                            
                            Spacer(modifier = Modifier.height(16.dp))
                            
                            val completedCount = dailyLoopChecked.count { it }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = Color(0xFF2196F3))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Today's Loop Progress", color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Text("$completedCount / 6 Completed", color = Color(0xFF2196F3), fontWeight = FontWeight.Bold)
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            LinearProgressIndicator(
                                progress = { completedCount / 6f },
                                modifier = Modifier.fillMaxWidth().height(6.dp).clip(CircleShape),
                                color = Color(0xFF2196F3),
                                trackColor = Color.DarkGray
                            )
                        }
                    }
                }
            }

            item {
                val rundownedDay = if (isMentorMode) selectedDay else todayName
                val cardTitle = if (isMentorMode) "Godfred's Guided Memo ($selectedDay)" else "Godfred's Memo for Today"
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = LimeGreen.copy(alpha = 0.1f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(modifier = Modifier.padding(20.dp), verticalAlignment = Alignment.Top) {
                        Icon(Icons.Filled.AutoAwesome, contentDescription = "Memo", tint = LimeGreen, modifier = Modifier.size(28.dp))
                        Spacer(modifier = Modifier.width(16.dp))
                        Column {
                            Text(cardTitle, style = MaterialTheme.typography.labelLarge, color = LimeGreen, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(getDailyRunDownText(rundownedDay), color = Color.White, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }

            item {
                Text(if (isMentorMode) "Excel's Routine" else "Your Routine", style = MaterialTheme.typography.titleMedium, color = Color.White)
                Spacer(modifier = Modifier.height(12.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    val days = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
                    items(days) { day ->
                        val isSelected = day == selectedDay
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(24.dp))
                                .background(if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface)
                                .clickable { 
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    selectedDay = day
                                }
                                .padding(horizontal = 20.dp, vertical = 10.dp)
                        ) {
                            Text(
                                text = day,
                                color = if (isSelected) Color.Black else Color.White,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }

            if (dayRoutine.isEmpty()) {
                item {
                    Text("No scheduled classes or study blocks.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            } else {
                items(dayRoutine) { classInfo ->
                    ClassScheduleCard(classInfo)
                }
            }

            if (courses.isNotEmpty()) {
                item {
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Ongoing Courses", style = MaterialTheme.typography.titleMedium, color = Color.White, modifier = Modifier.padding(bottom = 8.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        items(courses) { course ->
                            CourseCard(course)
                        }
                    }
                }
            }

            if (tasks.isNotEmpty()) {
                item {
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(if (isMentorMode) "Excel's Goals" else "Your Goals", style = MaterialTheme.typography.titleMedium, color = Color.White)
                }
                items(tasks) { task ->
                    TaskCard(task) {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        viewModel.toggleTask(task)
                    }
                }
            }
        }
    }

    if (showStreakDialog) {
        AlertDialog(
            onDismissRequest = { showStreakDialog = false },
            containerColor = MaterialTheme.colorScheme.surface,
            title = { Text("Streak Status", color = Color.White, fontWeight = FontWeight.Bold) },
            text = { Text(streakMessage, color = MaterialTheme.colorScheme.onSurfaceVariant) },
            confirmButton = {
                Button(
                    onClick = { showStreakDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = LimeGreen, contentColor = Color.Black)
                ) {
                    Text("Got it!", fontWeight = FontWeight.Bold)
                }
            }
        )
    }
}

@Composable
fun CourseCard(course: Course) {
    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.width(220.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(course.category, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.labelMedium)
            Spacer(modifier = Modifier.height(8.dp))
            Text(course.name, color = Color.White, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(16.dp))
            LinearProgressIndicator(
                progress = { course.progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(CircleShape),
                color = LimeGreen,
                trackColor = Color.DarkGray
            )
        }
    }
}

@Composable
fun TaskCard(task: Task, onToggle: () -> Unit) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .clickable { onToggle() }
                .padding(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                if (task.isCompleted) Icons.Filled.CheckCircle else Icons.Outlined.Circle,
                contentDescription = "Toggle Complete",
                tint = if (task.isCompleted) LimeGreen else Color.Gray,
                modifier = Modifier.size(32.dp)
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(task.title, style = MaterialTheme.typography.titleMedium, color = if (task.isCompleted) Color.Gray else Color.White)
                Text("${task.category} • ${task.timeToComplete}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
fun ClassScheduleCard(classInfo: com.example.data.AcademicClass) {
    val indicatorColor = when (classInfo.type) {
        "Lecture" -> Color(0xFFF44336) // Red
        "Self Study" -> Color(0xFF2196F3) // Blue
        "Tutorship" -> LimeGreen // Lime
        else -> Color(0xFFFF9800) // Orange
    }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(40.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(indicatorColor)
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(classInfo.timeBlock, style = MaterialTheme.typography.labelMedium, color = indicatorColor, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(4.dp))
                Text(classInfo.name, style = MaterialTheme.typography.titleMedium, color = Color.White)
                if (classInfo.details.isNotBlank()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(classInfo.details, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            Surface(
                color = indicatorColor.copy(alpha = 0.2f),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    classInfo.type,
                    color = indicatorColor,
                    style = MaterialTheme.typography.labelSmall,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun AddTaskScreen(viewModel: AppViewModel, navController: NavController, isMentorMode: Boolean) {
    var title by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var time by remember { mutableStateOf("") }
    val haptic = LocalHapticFeedback.current

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(if (isMentorMode) "Assign Task to Excel" else "What are we tackling next?", style = MaterialTheme.typography.titleLarge, color = Color.White)
            
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("What's the task?") },
                modifier = Modifier.fillMaxWidth(),
                colors = defaultTextFieldColors(),
                shape = RoundedCornerShape(16.dp)
            )
            
            OutlinedTextField(
                value = category,
                onValueChange = { category = it },
                label = { Text("Which course or category?") },
                modifier = Modifier.fillMaxWidth(),
                colors = defaultTextFieldColors(),
                shape = RoundedCornerShape(16.dp)
            )
            
            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Add details or notes for yourself") },
                modifier = Modifier.fillMaxWidth(),
                colors = defaultTextFieldColors(),
                shape = RoundedCornerShape(16.dp)
            )
            
            OutlinedTextField(
                value = time,
                onValueChange = { time = it },
                label = { Text("How long will this take?") },
                modifier = Modifier.fillMaxWidth(),
                colors = defaultTextFieldColors(),
                shape = RoundedCornerShape(16.dp)
            )
            
            Spacer(modifier = Modifier.weight(1f))
            
            Button(
                onClick = { 
                    if (title.isNotEmpty()) {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        viewModel.addTask(title, category, description, time)
                        navController.popBackStack()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                colors = ButtonDefaults.buttonColors(containerColor = LimeGreen, contentColor = Color.Black),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text("Let's do this!", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun defaultTextFieldColors() = TextFieldDefaults.colors(
    unfocusedContainerColor = MaterialTheme.colorScheme.surface,
    focusedContainerColor = MaterialTheme.colorScheme.surface,
    unfocusedTextColor = Color.White,
    focusedTextColor = Color.White,
    unfocusedIndicatorColor = Color.Transparent,
    focusedIndicatorColor = LimeGreen,
    cursorColor = LimeGreen,
    focusedLabelColor = LimeGreen
)

@Composable
fun CoursesScreen(viewModel: AppViewModel, isMentorMode: Boolean) {
    val courses by viewModel.courses.collectAsState()
    var showAddCourse by remember { mutableStateOf(false) }
    var courseName by remember { mutableStateOf("") }
    var coursePriority by remember { mutableStateOf("") }
    val haptic = LocalHapticFeedback.current
    
    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
            contentPadding = PaddingValues(bottom = 80.dp)
        ) {
            item {
                Text("Course Mastery", style = MaterialTheme.typography.titleLarge, color = Color.White)
                Text(if (isMentorMode) "Excel's current track record." else "How are you tracking in your subjects, Excel?", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(modifier = Modifier.height(16.dp))
            }
            
            if (courses.isEmpty()) {
                item {
                    Text("No courses added yet. Tap the '+' button to add courses.", color = Color.White)
                }
            } else {
                items(courses) { course ->
                    CourseMasteryCard(course)
                }
            }
        }

        FloatingActionButton(
            onClick = { 
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                showAddCourse = true 
            },
            containerColor = LimeGreen,
            contentColor = Color.Black,
            modifier = Modifier.align(Alignment.BottomEnd).padding(24.dp)
        ) {
            Icon(Icons.Filled.Add, contentDescription = "Add Course")
        }

        if (showAddCourse) {
            AlertDialog(
                onDismissRequest = { showAddCourse = false },
                containerColor = MaterialTheme.colorScheme.surface,
                title = { Text("Add Course", color = Color.White) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        OutlinedTextField(
                            value = courseName,
                            onValueChange = { courseName = it },
                            label = { Text("Course Name") },
                            colors = defaultTextFieldColors()
                        )
                        OutlinedTextField(
                            value = coursePriority,
                            onValueChange = { coursePriority = it },
                            label = { Text("Priority (e.g. High)") },
                            colors = defaultTextFieldColors()
                        )
                    }
                },
                confirmButton = {
                    Button(onClick = {
                        if (courseName.isNotBlank()) {
                            viewModel.addCourse(courseName, coursePriority)
                            showAddCourse = false
                            courseName = ""
                            coursePriority = ""
                        }
                    }, colors = ButtonDefaults.buttonColors(containerColor = LimeGreen, contentColor = Color.Black)) {
                        Text("Add")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showAddCourse = false }) {
                        Text("Cancel", color = LimeGreen)
                    }
                }
            )
        }
    }
}

private fun get3LayerPlanForCourse(courseName: String): Triple<List<String>, List<String>, List<String>> {
    return when {
        courseName.contains("Reliability", ignoreCase = true) -> Triple(
            listOf(
                "Read Mr. Asiedu's CIET 362 lecture slides on fault-tolerance on campus during your Monday 10:00 AM - 12:00 PM study block",
                "Review software reliability models under the syllabus before your 7:30 PM lecture",
                "Highlight key concepts on failure density & MTTF to prepare for and lower class anxiety"
            ),
            listOf(
                "Attend the physical CIET 362 lecture at 7:30 PM - 9:00 PM with full focus",
                "Solve numerical sheets on serial and parallel system reliability with Godfred during the Monday 9:15 PM review block"
            ),
            listOf(
                "Ping Godfred screenshots of confusing formula terms during your Friday revision hour (10:00 AM - 12:00 PM)",
                "Submit 5 draft questions about software quality indicators to your tutor's queue before Monday evening"
            )
        )
        courseName.contains("Research", ignoreCase = true) -> Triple(
            listOf(
                "Read Prof. Malcolm's chapter on qualitative vs quantitative methodologies on campus during your Monday 1:00 PM - 3:00 PM study block",
                "Draft a crisp problem statement preview for your proposed final thesis on campus",
                "Collect 3 peer-reviewed references to lay down early literature foundations"
            ),
            listOf(
                "Attend your physical IT 392 lecture block at 6:00 PM - 7:30 PM with active note-taking",
                "Revise your thesis abstract flow with your tutor in your Monday 9:15 PM evening review"
            ),
            listOf(
                "Record thesis layout thoughts in your journal on campus",
                "Review outstanding research layout questions during prep blocks"
            )
        )
        courseName.contains("Internet", ignoreCase = true) || courseName.contains("Design", ignoreCase = true) -> Triple(
            listOf(
                "Practice CSS flexbox and responsive layouts on campus during your Tuesday 1:00 PM - 3:00 PM study block",
                "Outline dynamic page-sections and navigation blocks for your Web Design website assignment"
            ),
            listOf(
                "Attend Mr. Christian Bierkro's physical Web Design lecture at 7:30 PM - 9:00 PM",
                "Refactor styling layout parameters live during the Tuesday 9:15 PM review meeting with your tutor"
            ),
            listOf(
                "Upload screenshot logs of broken CSS alignments in the chat before 5:00 PM on Tuesday",
                "Review complex JavaScript syntax questions with your tutor during the week"
            )
        )
        courseName.contains("Visual Basic", ignoreCase = true) || courseName.contains("Basic", ignoreCase = true) -> Triple(
            listOf(
                "Verify Event Handlers and VB.Net property-bindings in Visual Studio during your Tuesday 10:00 AM - 12:00 PM study block",
                "Build basic test layouts and practice class binding designs on campus"
            ),
            listOf(
                "Attend Ms. Ananya Santhosh's physical Advanced VB.Net lecture at 6:00 PM - 7:30 PM",
                "Debug complex VB.Net compiler runtime issues with your tutor in your Tuesday 9:15 PM review meeting"
            ),
            listOf(
                "Submit screenshot logs of VB project layouts before lecture at 5:00 PM on Tuesday",
                "Isolate and queue 5 specific .NET controls questions during your morning practice"
            )
        )
        courseName.contains("Java", ignoreCase = true) -> Triple(
            listOf(
                "Build Advanced Java collection architecture diagrams on campus during your Thursday 10:00 AM - 12:00 PM study block",
                "Draft outline questions on thread lifecycles, Interfaces, and abstract inheritance"
            ),
            listOf(
                "Attend Mr. Bill Frimpong's physical Advanced Java lecture on Thursday at 6:00 PM - 7:30 PM",
                "Refactor redundant methods and solve compilation errors during the Wednesday 6:30 PM or Thursday 9:15 PM check-in"
            ),
            listOf(
                "Post Java runtime stacktraces to the feedback channel during afternoon self-study blocks",
                "Review Java collections practice answers on Friday morning (10:00 AM - 12:00 PM)"
            )
        )
        else -> Triple(
            listOf(
                "Thoroughly review course syllabus notes on campus during your daytime study blocks (10 AM - 12 PM or 1 PM - 3 PM)",
                "Highlight 5 exact focal areas from your college syllabus before classes begin"
            ),
            listOf(
                "Attend scheduled physical lecture sessions block-by-block and take high-quality bullet points",
                "Map theoretical lecture definitions to real-world code designs with your tutor during evening reviews"
            ),
            listOf(
                "Send snapshots of self-notes to your tutor's feedback loop",
                "Engage in quick troubleshooting prior to reviews"
            )
        )
    }
}

@Composable
fun LayerInfoBlock(layerTitle: String, layerObjective: String, tasks: List<String>, accentColor: Color) {
    Column {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(accentColor)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(layerTitle, color = accentColor, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(layerObjective, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.labelSmall)
        Spacer(modifier = Modifier.height(8.dp))
        Card(
            colors = CardDefaults.cardColors(containerColor = Color.DarkGray.copy(alpha = 0.4f)),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                tasks.forEach { task ->
                    Row(verticalAlignment = Alignment.Top) {
                        Text("• ", color = accentColor, style = MaterialTheme.typography.bodySmall)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(task, color = Color.White, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
}

@Composable
fun CourseMasteryCard(course: Course) {
    var isExpanded by remember { mutableStateOf(false) }

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(course.name, color = Color.White, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    if (course.instructor.isNotBlank()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("Instructor: ${course.instructor}", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.labelMedium)
                    }
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column(horizontalAlignment = Alignment.End) {
                    Text("${course.mastery}%", color = LimeGreen, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text("Mastery", color = LimeGreen, style = MaterialTheme.typography.labelSmall)
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            Text("Priority: ${course.category}", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
            
            Spacer(modifier = Modifier.height(20.dp))
            MetricRow(label = "Syllabus Progress", value = (course.progress * 100).toInt(), color = Color(0xFF2196F3)) // Blue
            Spacer(modifier = Modifier.height(12.dp))
            MetricRow(label = "Behavioral (Consistency)", value = course.consistencyScore, color = Color(0xFFFF9800)) // Orange
            Spacer(modifier = Modifier.height(12.dp))
            MetricRow(label = "Analytical (Execution)", value = course.analyticalScore, color = Color(0xFFE91E63)) // Pink
            Spacer(modifier = Modifier.height(12.dp))
            MetricRow(label = "Logical (Problem Solving)", value = course.logicalScore, color = Color(0xFF9C27B0)) // Purple
            
            Spacer(modifier = Modifier.height(16.dp))
            HorizontalDivider(color = Color.DarkGray.copy(alpha = 0.5f))
            Spacer(modifier = Modifier.height(12.dp))
            
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { isExpanded = !isExpanded }
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = LimeGreen, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Personalized Study Architecture", color = LimeGreen, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                }
                Icon(
                    imageVector = if (isExpanded) Icons.Filled.ArrowDropUp else Icons.Filled.ArrowDropDown,
                    contentDescription = if (isExpanded) "Collapse" else "Expand",
                    tint = LimeGreen
                )
            }

            AnimatedVisibility(visible = isExpanded) {
                Column(modifier = Modifier.padding(top = 16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    val layers = get3LayerPlanForCourse(course.name)
                    
                    LayerInfoBlock(
                        layerTitle = "Phase 1: Active Independent Prep",
                        layerObjective = "Goal: Reading, hands-on practice, and proactive question gathering.",
                        tasks = layers.first,
                        accentColor = Color(0xFF2196F3)
                    )
                    
                    LayerInfoBlock(
                        layerTitle = "Phase 2: Live Tutoring & Practice",
                        layerObjective = "Goal: Reviews, problem-solving, and practical debugging.",
                        tasks = layers.second,
                        accentColor = LimeGreen
                    )
                    
                    LayerInfoBlock(
                        layerTitle = "Phase 3: Continuous Feedback Loop",
                        layerObjective = "Goal: Stream screenshot progress and unresolved bugs instantly.",
                        tasks = layers.third,
                        accentColor = Color(0xFFFF9800)
                    )
                }
            }
        }
    }
}

@Composable
fun MetricRow(label: String, value: Int, color: Color) {
    Column {
        Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
            Text(label, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.labelMedium)
            Text("$value%", color = color, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
        }
        Spacer(modifier = Modifier.height(6.dp))
        LinearProgressIndicator(
            progress = { value / 100f },
            modifier = Modifier.fillMaxWidth().height(6.dp).clip(CircleShape),
            color = color,
            trackColor = Color.DarkGray
        )
    }
}

@Composable
fun QuestionsScreen(viewModel: AppViewModel, isMentorMode: Boolean) {
    val questions by viewModel.questions.collectAsState()
    var newQuestion by remember { mutableStateOf("") }
    var selectedCourse by remember { mutableStateOf("") }
    var answerTexts = remember { mutableStateMapOf<Int, String>() }
    val haptic = LocalHapticFeedback.current

    Column(modifier = Modifier.fillMaxSize().padding(24.dp)) {
        if (!isMentorMode) {
            Text("Ask Godfred", style = MaterialTheme.typography.titleLarge, color = Color.White)
            Spacer(modifier = Modifier.height(8.dp))
            Text("Stuck? Drop a question here. I'll review it and get back to you.", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(modifier = Modifier.height(24.dp))

            OutlinedTextField(
                value = newQuestion,
                onValueChange = { newQuestion = it },
                label = { Text("What's on your mind, Excel?") },
                modifier = Modifier.fillMaxWidth(),
                colors = defaultTextFieldColors(),
                shape = RoundedCornerShape(16.dp),
                maxLines = 3
            )
            Spacer(modifier = Modifier.height(12.dp))
            
            Button(
                onClick = {
                    if (newQuestion.isNotBlank()) {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        viewModel.addQuestion(
                            newQuestion, 
                            if (selectedCourse.isEmpty()) "General" else selectedCourse
                        )
                        newQuestion = ""
                    }
                },
                modifier = Modifier.align(Alignment.End),
                colors = ButtonDefaults.buttonColors(containerColor = LimeGreen, contentColor = Color.Black)
            ) {
                Text("Submit to Queue", fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(24.dp))
        } else {
            Text("Excel's Questions", style = MaterialTheme.typography.titleLarge, color = Color.White)
            Spacer(modifier = Modifier.height(16.dp))
        }

        Text(if (isMentorMode) "Pending Queue" else "Your Queue", style = MaterialTheme.typography.titleMedium, color = Color.White)
        Spacer(modifier = Modifier.height(12.dp))

        if (questions.isEmpty()) {
            Text("No questions in the queue.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }

        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(questions) { q ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (q.status == "Pending") Icons.Filled.HourglassEmpty else Icons.Filled.CheckCircle,
                                contentDescription = null,
                                tint = if (q.status == "Pending") Color.Yellow else LimeGreen,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(q.course, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.labelMedium)
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        if (q.text.isNotBlank()) {
                            Text(q.text, color = Color.White, style = MaterialTheme.typography.bodyMedium)
                        }
                        
                        if (q.answer != null) {
                            Spacer(modifier = Modifier.height(12.dp))
                            Box(modifier = Modifier.background(Color.DarkGray, RoundedCornerShape(12.dp)).padding(12.dp)) {
                                Column {
                                    Text("Godfred:", color = LimeGreen, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    if (q.answer.isNotBlank()) {
                                        Text(q.answer, color = Color.White, style = MaterialTheme.typography.bodyMedium)
                                    }
                                }
                            }
                        } else if (isMentorMode) {
                            Spacer(modifier = Modifier.height(12.dp))
                            OutlinedTextField(
                                value = answerTexts[q.id] ?: "",
                                onValueChange = { answerTexts[q.id] = it },
                                label = { Text("Type your answer") },
                                modifier = Modifier.fillMaxWidth(),
                                colors = defaultTextFieldColors()
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            
                            Button(
                                onClick = {
                                    val ans = answerTexts[q.id]
                                    if (!ans.isNullOrBlank()) {
                                        viewModel.answerQuestion(q, ans)
                                    }
                                },
                                modifier = Modifier.align(Alignment.End),
                                colors = ButtonDefaults.buttonColors(containerColor = LimeGreen, contentColor = Color.Black)
                            ) {
                                Text("Reply", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

class DateVisualTransformation : androidx.compose.ui.text.input.VisualTransformation {
    override fun filter(text: androidx.compose.ui.text.AnnotatedString): androidx.compose.ui.text.input.TransformedText {
        val trimmed = if (text.text.length > 8) text.text.substring(0, 8) else text.text
        var out = ""
        for (i in trimmed.indices) {
            out += trimmed[i]
            if (i == 1 || i == 3) out += "/"
        }
        val offsetMapping = object : androidx.compose.ui.text.input.OffsetMapping {
            override fun originalToTransformed(offset: Int): Int {
                if (offset <= 1) return offset
                if (offset <= 3) return offset + 1
                if (offset <= 8) return offset + 2
                return 10
            }

            override fun transformedToOriginal(offset: Int): Int {
                if (offset <= 2) return offset
                if (offset <= 5) return offset - 1
                if (offset <= 10) return offset - 2
                return 8
            }
        }
        return androidx.compose.ui.text.input.TransformedText(androidx.compose.ui.text.AnnotatedString(out), offsetMapping)
    }
}

fun formatRelativeDate(dateStr: String): String {
    try {
        val sdf = java.text.SimpleDateFormat("dd/MM/yyyy", java.util.Locale.getDefault())
        val date = java.util.Calendar.getInstance().apply { time = sdf.parse(dateStr) ?: return dateStr }
        val today = java.util.Calendar.getInstance()
        today.set(java.util.Calendar.HOUR_OF_DAY, 0)
        today.set(java.util.Calendar.MINUTE, 0)
        today.set(java.util.Calendar.SECOND, 0)
        today.set(java.util.Calendar.MILLISECOND, 0)
        
        val target = java.util.Calendar.getInstance()
        target.time = date.time
        target.set(java.util.Calendar.HOUR_OF_DAY, 0)
        target.set(java.util.Calendar.MINUTE, 0)
        target.set(java.util.Calendar.SECOND, 0)
        target.set(java.util.Calendar.MILLISECOND, 0)

        val diffDays = java.util.concurrent.TimeUnit.MILLISECONDS.toDays(target.timeInMillis - today.timeInMillis).toInt()

        return when {
            diffDays == 0 -> "Today"
            diffDays == 1 -> "Tomorrow"
            diffDays == -1 -> "Yesterday"
            diffDays in 2..6 -> "This ${java.text.SimpleDateFormat("EEEE", java.util.Locale.getDefault()).format(date.time)}"
            diffDays in 7..13 -> "Next week ${java.text.SimpleDateFormat("EEEE", java.util.Locale.getDefault()).format(date.time)}"
            else -> {
                val monthName = java.text.SimpleDateFormat("MMMM", java.util.Locale.getDefault()).format(date.time)
                val dayName = java.text.SimpleDateFormat("EEEE", java.util.Locale.getDefault()).format(date.time)
                val weekInMonth = target.get(java.util.Calendar.DAY_OF_WEEK_IN_MONTH)
                val ordinal = when (weekInMonth) {
                    1 -> "first"
                    2 -> "second"
                    3 -> "third"
                    4 -> "fourth"
                    else -> "last"
                }
                "$ordinal $dayName in $monthName"
            }
        }
    } catch (e: Exception) {
        return dateStr
    }
}

@Composable
fun MentorScreen(viewModel: AppViewModel, isMentorMode: Boolean) {
    val latestSession by viewModel.latestSession.collectAsState()

    var upcomingDate by remember { mutableStateOf("") }
    var agenda by remember { mutableStateOf("") }
    var feedback by remember { mutableStateOf("") }
    val haptic = LocalHapticFeedback.current

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        item {
            Text(if (isMentorMode) "Manage Sessions" else "Tutor Setup", style = MaterialTheme.typography.titleLarge, color = Color.White)
            Spacer(modifier = Modifier.height(8.dp))
            Text(if (isMentorMode) "Plan your next review with Excel." else "Here is the plan for our next session.", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        
        if (isMentorMode) {
            item {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), shape = RoundedCornerShape(16.dp)) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        OutlinedTextField(
                            value = upcomingDate,
                            onValueChange = { input -> 
                                val digitsOnly = input.filter { it.isDigit() }
                                if (digitsOnly.length <= 8) upcomingDate = digitsOnly
                            },
                            label = { Text("Date (DD/MM/YYYY)") },
                            modifier = Modifier.fillMaxWidth(),
                            colors = defaultTextFieldColors(),
                            keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number),
                            visualTransformation = DateVisualTransformation()
                        )
                        OutlinedTextField(
                            value = agenda,
                            onValueChange = { agenda = it },
                            label = { Text("Agenda") },
                            modifier = Modifier.fillMaxWidth(),
                            colors = defaultTextFieldColors(),
                            maxLines = 3
                        )
                        OutlinedTextField(
                            value = feedback,
                            onValueChange = { feedback = it },
                            label = { Text("General Feedback for Excel") },
                            modifier = Modifier.fillMaxWidth(),
                            colors = defaultTextFieldColors(),
                            maxLines = 3
                        )
                        Button(
                            onClick = {
                                if (upcomingDate.length == 8 && agenda.isNotBlank() && feedback.isNotBlank()) {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    val formattedDate = buildString {
                                        for (i in upcomingDate.indices) {
                                            append(upcomingDate[i])
                                            if (i == 1 || i == 3) append("/")
                                        }
                                    }
                                    viewModel.saveMentorSession(formattedDate, agenda, feedback)
                                    upcomingDate = ""; agenda = ""; feedback = ""
                                }
                            },
                            modifier = Modifier.align(Alignment.End),
                            colors = ButtonDefaults.buttonColors(containerColor = LimeGreen, contentColor = Color.Black)
                        ) {
                            Text("Schedule Session", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
        
        if (latestSession != null) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = LimeGreen.copy(alpha=0.1f)),
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.NotificationsActive, contentDescription = null, tint = LimeGreen)
                            Spacer(modifier = Modifier.width(12.dp))
                            Text("Next Session: ${formatRelativeDate(latestSession!!.nextSessionDate)}", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("Agenda:", color = LimeGreen, fontWeight = FontWeight.Bold)
                        Text(latestSession!!.agenda, color = Color.White, style = MaterialTheme.typography.bodyMedium)
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("Feedback:", color = LimeGreen, fontWeight = FontWeight.Bold)
                        Text(latestSession!!.feedback, color = Color.White, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        } else if (!isMentorMode) {
            item {
                Text("Godfred hasn't scheduled your next session yet.", color = Color.White)
            }
        }
    }
}

@Composable
fun ProfileScreen(viewModel: AppViewModel, isMentorMode: Boolean) {
    val reflections by viewModel.reflections.collectAsState()
    val email by viewModel.currentUserEmail.collectAsState()
    val authEmail by viewModel.authEmail.collectAsState()
    var reflectionText by remember { mutableStateOf("") }
    val dateFormat = remember { SimpleDateFormat("MMM dd, yyyy", Locale.getDefault()) }
    val haptic = LocalHapticFeedback.current

    Column(modifier = Modifier.fillMaxSize().padding(24.dp)) {
        // App Controller
        Row(
            modifier = Modifier.fillMaxWidth().background(LimeGreen.copy(alpha = 0.15f), RoundedCornerShape(16.dp)).padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Signed in as", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.labelSmall)
                Text(email ?: "", color = Color.White, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(4.dp))
                Text(if (isMentorMode) "Godfred (Tutor)" else "Excel (Student)", color = LimeGreen, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelSmall)
            }
            if (authEmail == "godfredfokuo199@gmail.com") {
                Spacer(modifier = Modifier.width(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = { 
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            viewModel.toggleRole() 
                        }
                    ) {
                        Icon(Icons.Filled.Sync, contentDescription = "Switch Role", tint = LimeGreen)
                    }
                    IconButton(
                        onClick = { 
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            viewModel.logout() 
                        }
                    ) {
                        Icon(Icons.Filled.ExitToApp, contentDescription = "Log out", tint = Color.Red)
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(32.dp))

        if (!isMentorMode) {
            Text("End of Day Journal", style = MaterialTheme.typography.titleLarge, color = Color.White)
            Spacer(modifier = Modifier.height(8.dp))
            Text("Let's process today, Excel. What challenged you? What went well?", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(modifier = Modifier.height(24.dp))

            OutlinedTextField(
                value = reflectionText,
                onValueChange = { reflectionText = it },
                label = { Text("Write your journal here...") },
                modifier = Modifier.fillMaxWidth().height(150.dp),
                colors = defaultTextFieldColors(),
                shape = RoundedCornerShape(16.dp),
                maxLines = 6
            )
            Spacer(modifier = Modifier.height(12.dp))
            Button(
                onClick = {
                    if (reflectionText.isNotBlank()) {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        viewModel.addReflection(dateFormat.format(Date()), reflectionText, "Focused")
                        reflectionText = ""
                    }
                },
                modifier = Modifier.align(Alignment.End),
                colors = ButtonDefaults.buttonColors(containerColor = LimeGreen, contentColor = Color.Black)
            ) {
                Text("Save Journal", fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(24.dp))
        }

        Text(if (isMentorMode) "Excel's Journal" else "Past Journal Entries", style = MaterialTheme.typography.titleMedium, color = Color.White)
        Spacer(modifier = Modifier.height(12.dp))

        if (reflections.isEmpty()) {
            Text("No entries yet.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }

        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(reflections) { r ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha=0.5f)),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp).fillMaxWidth()) {
                        Text(r.date, color = LimeGreen, style = MaterialTheme.typography.labelSmall)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(r.content, color = Color.White, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }
    }
}

@Composable
fun GoogleSignInScreen(viewModel: AppViewModel) {
    var showAccountSelector by remember { mutableStateOf(false) }
    var inputEmail by remember { mutableStateOf("") }
    var showCustomInput by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf("") }
    var isAuthenticating by remember { mutableStateOf(false) }
    val haptic = LocalHapticFeedback.current
    val coroutineScope = rememberCoroutineScope()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0F172A))
            .padding(24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Spacer(modifier = Modifier.height(32.dp))
            
            Box(
                modifier = Modifier
                    .size(100.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF1E293B)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = androidx.compose.ui.res.painterResource(id = com.example.R.drawable.ic_launcher_foreground),
                    contentDescription = "AIMOS App Logo",
                    tint = Color.Unspecified,
                    modifier = Modifier.size(80.dp)
                )
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            Text(
                "AIMOS",
                style = MaterialTheme.typography.headlineMedium,
                color = Color.White,
                fontWeight = FontWeight.ExtraBold
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(
                "Godfred & Excel",
                style = MaterialTheme.typography.bodyMedium,
                color = LimeGreen,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(40.dp))

            if (errorMsg.isNotEmpty()) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.Red.copy(alpha = 0.15f)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Filled.Error, contentDescription = "Error", tint = Color.Red, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(errorMsg, color = Color.White, style = MaterialTheme.typography.bodySmall)
                    }
                }
                Spacer(modifier = Modifier.height(24.dp))
            }

            if (isAuthenticating) {
                CircularProgressIndicator(color = LimeGreen)
                Spacer(modifier = Modifier.height(12.dp))
                Text("Consulting security catalog...", color = LimeGreen, style = MaterialTheme.typography.labelSmall)
            } else {
                Button(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        showAccountSelector = true
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .padding(horizontal = 8.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Color.Black),
                    shape = RoundedCornerShape(28.dp),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "G ",
                            color = Color(0xFF4285F4),
                            fontWeight = FontWeight.Black,
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = "o ",
                            color = Color(0xFFEA4335),
                            fontWeight = FontWeight.Black,
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = "o ",
                            color = Color(0xFFFBBC05),
                            fontWeight = FontWeight.Black,
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = "g ",
                            color = Color(0xFF4285F4),
                            fontWeight = FontWeight.Black,
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = "l ",
                            color = Color(0xFF34A853),
                            fontWeight = FontWeight.Black,
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = "e  ",
                            color = Color(0xFFEA4335),
                            fontWeight = FontWeight.Black,
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = "Sign in with Google",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color.DarkGray
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(100.dp))
        }

        Spacer(modifier = Modifier.height(1.dp))

        if (showAccountSelector) {
            AlertDialog(
                onDismissRequest = { showAccountSelector = false },
                containerColor = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(28.dp),
                title = {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "G",
                            color = Color(0xFF4285F4),
                            fontWeight = FontWeight.Black,
                            style = MaterialTheme.typography.headlineMedium
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Choose an account", color = Color.White, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text("to continue to AIMOS", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.labelSmall)
                    }
                },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        HorizontalDivider(color = Color.DarkGray)
                        
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    showAccountSelector = false
                                    isAuthenticating = true
                                    coroutineScope.launch {
                                        kotlinx.coroutines.delay(800)
                                        isAuthenticating = false
                                        val ok = viewModel.loginWithGoogle("exceltrineabenantewusu@gmail.com")
                                        if (!ok) {
                                            errorMsg = "Unauthorized access attempt"
                                        }
                                    }
                                }
                                .padding(vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFFE91E63)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("E", color = Color.White, fontWeight = FontWeight.Bold)
                            }
                            Spacer(modifier = Modifier.width(16.dp))
                            Column {
                                Text("Excel Abena Antewusu", color = Color.White, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                                Text("exceltrineabenantewusu@gmail.com", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.labelSmall)
                            }
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    showAccountSelector = false
                                    isAuthenticating = true
                                    coroutineScope.launch {
                                        kotlinx.coroutines.delay(800)
                                        isAuthenticating = false
                                        val ok = viewModel.loginWithGoogle("godfredfokuo199@gmail.com")
                                        if (!ok) {
                                            errorMsg = "Unauthorized access attempt"
                                        }
                                    }
                                }
                                .padding(vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF3F51B5)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("G", color = Color.White, fontWeight = FontWeight.Bold)
                            }
                            Spacer(modifier = Modifier.width(16.dp))
                            Column {
                                Text("Godfred Fokuo", color = Color.White, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                                Text("godfredfokuo199@gmail.com", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.labelSmall)
                            }
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    showCustomInput = true
                                    showAccountSelector = false
                                }
                                .padding(vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(Color.DarkGray),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Filled.AccountCircle, contentDescription = null, tint = Color.White)
                            }
                            Spacer(modifier = Modifier.width(16.dp))
                            Column {
                                Text("Use another account", color = Color.White, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                                Text("Verify unauthorized scenario", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                },
                confirmButton = {}
            )
        }

        if (showCustomInput) {
            AlertDialog(
                onDismissRequest = { showCustomInput = false },
                containerColor = MaterialTheme.colorScheme.surface,
                title = { Text("Sign in with Google", color = Color.White, fontWeight = FontWeight.Bold) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("Enter Google Account email to authorize access:", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                        OutlinedTextField(
                            value = inputEmail,
                            onValueChange = { inputEmail = it },
                            label = { Text("Email address") },
                            colors = defaultTextFieldColors(),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            val target = inputEmail.trim()
                            if (target.isNotEmpty()) {
                                showCustomInput = false
                                isAuthenticating = true
                                coroutineScope.launch {
                                    kotlinx.coroutines.delay(1000)
                                    isAuthenticating = false
                                    val ok = viewModel.loginWithGoogle(target)
                                    if (ok) {
                                        errorMsg = ""
                                    } else {
                                        errorMsg = "Unauthorized access error: '$target' is not linked with the Godfred-Excel private workspace."
                                    }
                                    inputEmail = ""
                                }
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = LimeGreen, contentColor = Color.Black)
                    ) {
                        Text("Continue", fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showCustomInput = false }) {
                        Text("Cancel", color = LimeGreen)
                    }
                }
            )
        }
    }
}
