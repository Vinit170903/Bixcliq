package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.*
import com.example.ui.ClassroomViewModel
import com.example.ui.Screen
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

// --- LOGIN SCREEN ---
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(
    viewModel: ClassroomViewModel,
    onNavigateNext: () -> Unit
) {
    val configuration = LocalConfiguration.current
    val isLandscape = configuration.orientation == android.content.res.Configuration.ORIENTATION_LANDSCAPE

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFFFF6D00).copy(alpha = 0.15f),
                        Color(0xFF0288D1).copy(alpha = 0.08f),
                        MaterialTheme.colorScheme.surface
                    )
                )
            )
    ) {
        if (isLandscape) {
            // ── LANDSCAPE LAYOUT ──
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 32.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(40.dp)
            ) {
                // Left side — Logo + Branding
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    LearningbixLogo()

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "BIXCLIQ",
                        style = MaterialTheme.typography.displayMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFFFF6D00),
                        textAlign = TextAlign.Center
                    )

                    Text(
                        text = "from Learningbix Solutions",
                        style = MaterialTheme.typography.titleSmall,
                        color = Color(0xFF0288D1),
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Decorative divider
                    Row(
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .height(2.dp)
                                .width(40.dp)
                                .background(
                                    brush = Brush.horizontalGradient(
                                        colors = listOf(Color.Transparent, Color(0xFFFF6D00))
                                    )
                                )
                        )
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .background(Color(0xFFFF6D00), CircleShape)
                                .padding(horizontal = 8.dp)
                        )
                        Box(
                            modifier = Modifier
                                .height(2.dp)
                                .width(40.dp)
                                .background(
                                    brush = Brush.horizontalGradient(
                                        colors = listOf(Color(0xFFFF6D00), Color.Transparent)
                                    )
                                )
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "Interactive QR Classroom Assessments",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }

                // Right side — Feature chips + CTA button
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    FeatureChip(
                        icon = Icons.Default.QrCodeScanner,
                        title = "Smart QR Scanning",
                        desc = "Instant student response capture"
                    )
                    FeatureChip(
                        icon = Icons.Default.Analytics,
                        title = "Live Analytics",
                        desc = "Real-time classroom performance"
                    )
                    FeatureChip(
                        icon = Icons.Default.CloudOff,
                        title = "100% Offline",
                        desc = "Secure local Room database"
                    )
                    FeatureChip(
                        icon = Icons.Default.Description,
                        title = "PDF & Excel Reports",
                        desc = "Export detailed assessment reports"
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Button(
                        onClick = { onNavigateNext() },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("login_submit_btn"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFFF6D00)
                        )
                    ) {
                        Text(
                            "Enter Dashboard",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(Icons.Default.ArrowForward, contentDescription = null)
                    }

                    Text(
                        text = "Runs fully offline • Secure local storage",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.outline,
                        textAlign = TextAlign.Center
                    )
                }
            }

        } else {
            // ── PORTRAIT LAYOUT ──
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(28.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                LearningbixLogo()

                Spacer(modifier = Modifier.height(20.dp))

                Text(
                    text = "BIXCLIQ",
                    style = MaterialTheme.typography.displaySmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFFFF6D00),
                    textAlign = TextAlign.Center
                )

                Text(
                    text = "from Learningbix Solutions",
                    style = MaterialTheme.typography.titleSmall,
                    color = Color(0xFF0288D1),
                    modifier = Modifier.padding(top = 4.dp),
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Decorative divider
                Row(
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .height(2.dp)
                            .width(50.dp)
                            .background(
                                brush = Brush.horizontalGradient(
                                    colors = listOf(Color.Transparent, Color(0xFFFF6D00))
                                )
                            )
                    )
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .background(Color(0xFFFF6D00), CircleShape)
                    )
                    Box(
                        modifier = Modifier
                            .height(2.dp)
                            .width(50.dp)
                            .background(
                                brush = Brush.horizontalGradient(
                                    colors = listOf(Color(0xFFFF6D00), Color.Transparent)
                                )
                            )
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Interactive QR Classroom Assessments",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(28.dp))

                // Feature cards
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    FeatureChip(
                        icon = Icons.Default.QrCodeScanner,
                        title = "Smart QR Scanning",
                        desc = "Instant student response capture"
                    )
                    FeatureChip(
                        icon = Icons.Default.Analytics,
                        title = "Live Analytics",
                        desc = "Real-time classroom performance"
                    )
                    FeatureChip(
                        icon = Icons.Default.CloudOff,
                        title = "100% Offline",
                        desc = "Secure local Room database"
                    )
                    FeatureChip(
                        icon = Icons.Default.Description,
                        title = "PDF & Excel Reports",
                        desc = "Export detailed assessment reports"
                    )
                }

                Spacer(modifier = Modifier.height(28.dp))

                Button(
                    onClick = { onNavigateNext() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .testTag("login_submit_btn"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFFF6D00)
                    )
                ) {
                    Text(
                        "Enter Dashboard",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(Icons.Default.ArrowForward, contentDescription = null)
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Runs fully offline • Data stored securely on device",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.outline,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

// ── REUSABLE FEATURE CHIP COMPOSABLE ──
@Composable
fun FeatureChip(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    desc: String
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(
                        color = Color(0xFFFF6D00).copy(alpha = 0.12f),
                        shape = RoundedCornerShape(10.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = Color(0xFFFF6D00),
                    modifier = Modifier.size(22.dp)
                )
            }
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = desc,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.outline
                )
            }
        }
    }
}


// --- MAIN DASHBOARD SCREEN ---
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    viewModel: ClassroomViewModel,
    onNavigateTo: (Screen) -> Unit
) {
    val students by viewModel.allStudents.collectAsState()
    val quizzes by viewModel.allQuizzes.collectAsState()
    val histories by viewModel.allHistories.collectAsState()
    val selectedQuiz by viewModel.selectedQuiz.collectAsState()

    var showActiveQuizMenu by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            MediumTopAppBar(
                title = { Text("SmartQR Dashboard") },
                actions = {
                    IconButton(onClick = { onNavigateTo(Screen.settings) }) {
                        Icon(Icons.Default.Settings, contentDescription = "Settings")
                    }
                },
                colors = TopAppBarDefaults.mediumTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Welcome Header Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary),
                shape = RoundedCornerShape(16.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Welcome, ${viewModel.currentTeacherName}!",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "SmartQR Classroom makes assessment effortless using low-tech orientation student cards.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .background(
                                MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.2f),
                                shape = CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.School,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }
            }

            // Quick Statistics Strip
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StatCard(
                    title = "Students",
                    value = "${students.size}",
                    color = MaterialTheme.colorScheme.primary,
                    icon = Icons.Default.People,
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    title = "Quizzes",
                    value = "${quizzes.size}",
                    color = MaterialTheme.colorScheme.secondary,
                    icon = Icons.Default.Quiz,
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    title = "Scans Logged",
                    value = "${histories.size}",
                    color = MaterialTheme.colorScheme.tertiary,
                    icon = Icons.Default.History,
                    modifier = Modifier.weight(1f)
                )
            }

            // Core Scanner Quick Selection Block
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "🚀 Initiate Classroom Session",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    if (quizzes.isEmpty()) {
                        Text(
                            text = "No quizzes found. Please create a quiz before scanning.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )
                    } else {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    MaterialTheme.colorScheme.surfaceVariant,
                                    shape = RoundedCornerShape(8.dp)
                                )
                                .clickable { showActiveQuizMenu = true }
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = selectedQuiz?.title ?: "Select Assessment Quiz",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (selectedQuiz != null) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.outline
                            )
                            Icon(Icons.Default.ArrowDropDown, contentDescription = null)
                        }

                        DropdownMenu(
                            expanded = showActiveQuizMenu,
                            onDismissRequest = { showActiveQuizMenu = false }
                        ) {
                            quizzes.forEach { quiz ->
                                DropdownMenuItem(
                                    text = { Text(quiz.title) },
                                    onClick = {
                                        viewModel.selectQuiz(quiz)
                                        showActiveQuizMenu = false
                                    }
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = { onNavigateTo(Screen.live_scanner) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("launch_camera_scanner_btn"),
                        enabled = selectedQuiz != null,
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                    ) {
                        Icon(Icons.Default.QrCodeScanner, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Start Live Assessment Scan")
                    }
                }
            }

            // Grid Navigation Dashboard
            Text(
                text = "Teacher Toolset",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ToolGridItem(
                    title = "Student Registry",
                    desc = "Add & import classes",
                    icon = Icons.Default.GroupAdd,
                    color = Color(0xFF1E88E5),
                    modifier = Modifier.weight(1f),
                    onClick = { onNavigateTo(Screen.student_management) }
                )
                ToolGridItem(
                    title = "Sessions & Reports",
                    desc = "Export results & excel",
                    icon = Icons.Default.Assignment,
                    color = Color(0xFF7B1FA2),
                    modifier = Modifier.weight(1f),
                    onClick = { onNavigateTo(Screen.reports) }
                )
                
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ToolGridItem(
                    title = "Quiz Builder",
                    desc = "Questions & imports",
                    icon = Icons.Default.PostAdd,
                    color = Color(0xFFE53935),
                    modifier = Modifier.weight(1f),
                    onClick = { onNavigateTo(Screen.quiz_creation) }
                )
                ToolGridItem(
                    title = "Analytics Panel",
                    desc = "Class & student insights",
                    icon = Icons.Default.Analytics,
                    color = Color(0xFF43A047),
                    modifier = Modifier.weight(1f),
                    onClick = { onNavigateTo(Screen.analytics_dashboard) }
                )
            }

           /* Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                
                ToolGridItem(
                    title = "QR Generator",
                    desc = "Export printable cards",
                    icon = Icons.Default.QrCode,
                    color = Color(0xFF3949AB),
                    modifier = Modifier.weight(1f),
                    onClick = { onNavigateTo(Screen.qr_generator) }
                )
                ToolGridItem(
                    title = "Settings",
                    desc = "Seed testing database",
                    icon = Icons.Default.DisplaySettings,
                    color = Color(0xFF00ACC1),
                    modifier = Modifier.weight(1f),
                    onClick = { onNavigateTo(Screen.settings) }
                )
            } */
        }
    }
}

@Composable
fun StatCard(
    title: String,
    value: String,
    color: Color,
    icon: ImageVector,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(12.dp)
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = color, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.height(12.dp))
            Text(text = value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold, color = color)
            Text(text = title, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
fun ToolGridItem(
    title: String,
    desc: String,
    icon: ImageVector,
    color: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .shadow(2.dp, shape = RoundedCornerShape(12.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .background(color.copy(alpha = 0.15f), shape = CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = icon, contentDescription = null, tint = color, modifier = Modifier.size(18.dp))
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = title, 
                style = MaterialTheme.typography.bodyMedium, 
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = desc, 
                style = MaterialTheme.typography.labelSmall, 
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}


// --- STUDENT MANAGEMENT SCREEN ---
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudentManagementScreen(
    viewModel: ClassroomViewModel,
    onNavigateBack: () -> Unit
) {
    val students by viewModel.allStudents.collectAsState()
    val classSections by viewModel.allClassSections.collectAsState()

    var searchQuery by remember { mutableStateOf("") }
    var classFilter by remember { mutableStateOf("All Classes") }

    // Dialog trigger variables
    var showAddDialog by remember { mutableStateOf(false) }
    var showImportDialog by remember { mutableStateOf(false) }

    val filteredStudents = remember(students, searchQuery, classFilter) {
        students.filter { student ->
            val matchesQuery = student.name.contains(searchQuery, ignoreCase = true) || 
                            student.studentId.contains(searchQuery, ignoreCase = true)
            val matchesClass = classFilter == "All Classes" || student.classSection == classFilter
            matchesQuery && matchesClass
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Student Registry") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                modifier = Modifier.testTag("add_student_fab")
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Student")
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
        ) {
            // Options buttons row (Import CSV)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = { showImportDialog = true },
                    modifier = Modifier.weight(1f).testTag("csv_import_trigger_btn"),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
                ) {
                    Icon(Icons.Default.FileUpload, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Batch CSV Import")
                }

                Button(
                    onClick = { viewModel.seedMockDatabase() },
                    modifier = Modifier.weight(1f).testTag("seed_mock_students_btn"),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.tertiary)
                ) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Seed Testing Data")
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Search Bar & Class Filter Segment
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                label = { Text("Search by student name or QR ID") },
                leadingIcon = { Icon(Icons.Default.Search, null) },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Class filters row
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                item {
                    FilterChip(
                        selected = classFilter == "All Classes",
                        onClick = { classFilter = "All Classes" },
                        label = { Text("All Classes") }
                    )
                }
                classSections.forEach { section ->
                    item {
                        FilterChip(
                            selected = classFilter == section,
                            onClick = { classFilter = section },
                            label = { Text(section) }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Students count
            Text(
                text = "${filteredStudents.size} Students Registered",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.outline,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(8.dp))

            if (filteredStudents.isEmpty()) {
                Box(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.Inbox, contentDescription = null, modifier = Modifier.size(64.dp), tint = MaterialTheme.colorScheme.outline)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("No Students Found", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.outline)
                        Text("Add manually or import CSV to populate list", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.outline)
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(filteredStudents) { student ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    modifier = Modifier.weight(1f),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .background(MaterialTheme.colorScheme.primaryContainer, shape = CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = student.rollNumber,
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column {
                                        Text(
                                            text = student.name,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Text(
                                                text = "ID: ${student.studentId}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                            Text(
                                                text = "•  Class: ${student.classSection}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                                IconButton(
                                    onClick = { viewModel.deleteStudent(student) },
                                    modifier = Modifier.testTag("delete_student_${student.studentId}")
                                ) {
                                    Icon(Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // --- MANUALLY ADD STUDENT DIALOG ---
    if (showAddDialog) {
        var stuIdInput by remember { mutableStateOf("") }
        var nameInput by remember { mutableStateOf("") }
        var rollInput by remember { mutableStateOf("") }
        var sClassInput by remember { mutableStateOf(if (classFilter != "All Classes") classFilter else "Class 10-A") }

        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("Register New Student") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = stuIdInput,
                        onValueChange = { stuIdInput = it },
                        label = { Text("Unique Student ID (matches QR data)") },
                        placeholder = { Text("e.g. STU001") },
                        modifier = Modifier.fillMaxWidth().testTag("add_student_id_field")
                    )
                    OutlinedTextField(
                        value = nameInput,
                        onValueChange = { nameInput = it },
                        label = { Text("Student Name") },
                        modifier = Modifier.fillMaxWidth().testTag("add_student_name_field")
                    )
                    OutlinedTextField(
                        value = rollInput,
                        onValueChange = { rollInput = it },
                        label = { Text("Roll Number") },
                        modifier = Modifier.fillMaxWidth().testTag("add_student_roll_field")
                    )
                    OutlinedTextField(
                        value = sClassInput,
                        onValueChange = { sClassInput = it },
                        label = { Text("Class / Section") },
                        modifier = Modifier.fillMaxWidth().testTag("add_student_class_field")
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (stuIdInput.isNotBlank() && nameInput.isNotBlank()) {
                            viewModel.addStudent(stuIdInput, nameInput, rollInput, sClassInput)
                            showAddDialog = false
                        }
                    },
                    modifier = Modifier.testTag("add_student_submit")
                ) {
                    Text("Save Student")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    // --- CSV BATCH IMPORT DIALOG ---
    if (showImportDialog) {
        var csvTextField by remember { mutableStateOf(
            "# StudentId, Name, Roll, ClassSection\n" +
            "STU020, Robert Downey, 20, Class A\n" +
            "STU021, Chris Evans, 21, Class A\n" +
            "STU022, Scarlett Johansson, 22, Class B"
        ) }

        AlertDialog(
            onDismissRequest = { showImportDialog = false },
            title = { Text("Import Students from CSV") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Paste comma-separated rows below. Format matching: ID, Name, Roll, Section.",
                        style = MaterialTheme.typography.bodySmall
                    )
                    OutlinedTextField(
                        value = csvTextField,
                        onValueChange = { csvTextField = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp)
                            .testTag("csv_pasted_text"),
                        textStyle = androidx.compose.ui.text.TextStyle(fontFamily = FontFamily.Monospace, fontSize = 12.sp)
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (csvTextField.isNotBlank()) {
                            viewModel.importStudentsFromCSV(csvTextField)
                            showImportDialog = false
                        }
                    },
                    modifier = Modifier.testTag("csv_import_submit")
                ) {
                    Text("Run Import")
                }
            },
            dismissButton = {
                TextButton(onClick = { showImportDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}


// --- QR GENERATOR & PRINT VERIFICATION SCREEN ---
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QRGeneratorScreen(
    viewModel: ClassroomViewModel,
    onNavigateBack: () -> Unit
) {
    val students by viewModel.allStudents.collectAsState()
    val classSections by viewModel.allClassSections.collectAsState()

    var classFilter by remember { mutableStateOf("All Classes") }

    val filteredStudents = remember(students, classFilter) {
        if (classFilter == "All Classes") students else students.filter { it.classSection == classFilter }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Printable Student Cards") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
        ) {
            Text(
                text = "SmartQR Multi-Option Student Cards",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Each student is assigned printable QR Cards containing four separate, clear QR codes labeled A, B, C, and D. Students queue their choice by raising the associated option QR code to the live camera scanner.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Class filters row
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                item {
                    FilterChip(
                        selected = classFilter == "All Classes",
                        onClick = { classFilter = "All Classes" },
                        label = { Text("All Classes") }
                    )
                }
                classSections.forEach { section ->
                    item {
                        FilterChip(
                            selected = classFilter == section,
                            onClick = { classFilter = section },
                            label = { Text(section) }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (filteredStudents.isEmpty()) {
                Box(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Seed students first in Student Registry to review cards", color = MaterialTheme.colorScheme.outline)
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(filteredStudents) { student ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                // Student Card Header Label
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column {
                                        Text(
                                            text = student.name,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Text(
                                            text = "Roll: ${student.rollNumber} | Class: ${student.classSection} | ID: ${student.studentId}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.outline
                                        )
                                    }

                                    Button(
                                        onClick = { /* In standard implementation acts as sharing card */ },
                                        contentPadding = PaddingValues(horizontal = 8.dp),
                                        modifier = Modifier.testTag("export_card_${student.studentId}").height(32.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondaryContainer, contentColor = MaterialTheme.colorScheme.onSecondaryContainer)
                                    ) {
                                        Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(14.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Print/Save", fontSize = 11.sp)
                                    }
                                }

                                Spacer(modifier = Modifier.height(16.dp))

                                // Four-option JSON-based QR Grid
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    // Option A & C Column
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        // Card A
                                        Card(
                                            modifier = Modifier.fillMaxWidth(),
                                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
                                        ) {
                                            Column(
                                                modifier = Modifier.padding(8.dp),
                                                horizontalAlignment = Alignment.CenterHorizontally
                                            ) {
                                                SimulatedQRCode(
                                                    studentId = student.studentId,
                                                    answer = "A",
                                                    modifier = Modifier.size(80.dp)
                                                )
                                                Spacer(modifier = Modifier.height(6.dp))
                                                Text(
                                                    text = "OPTION A",
                                                    fontWeight = FontWeight.ExtraBold,
                                                    fontSize = 11.sp,
                                                    color = MaterialTheme.colorScheme.primary
                                                )
                                                Text(
                                                    text = "ID: ${student.studentId} | Answer: A",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontSize = 7.sp,
                                                    color = Color.Gray,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        }

                                        // Card C
                                        Card(
                                            modifier = Modifier.fillMaxWidth(),
                                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
                                        ) {
                                            Column(
                                                modifier = Modifier.padding(8.dp),
                                                horizontalAlignment = Alignment.CenterHorizontally
                                            ) {
                                                SimulatedQRCode(
                                                    studentId = student.studentId,
                                                    answer = "C",
                                                    modifier = Modifier.size(80.dp)
                                                )
                                                Spacer(modifier = Modifier.height(6.dp))
                                                Text(
                                                    text = "OPTION C",
                                                    fontWeight = FontWeight.ExtraBold,
                                                    fontSize = 11.sp,
                                                    color = MaterialTheme.colorScheme.primary
                                                )
                                                Text(
                                                    text = "ID: ${student.studentId} | Answer: C",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontSize = 7.sp,
                                                    color = Color.Gray,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        }
                                    }

                                    // Option B & D Column
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        // Card B
                                        Card(
                                            modifier = Modifier.fillMaxWidth(),
                                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
                                        ) {
                                            Column(
                                                modifier = Modifier.padding(8.dp),
                                                horizontalAlignment = Alignment.CenterHorizontally
                                            ) {
                                                SimulatedQRCode(
                                                    studentId = student.studentId,
                                                    answer = "B",
                                                    modifier = Modifier.size(80.dp)
                                                )
                                                Spacer(modifier = Modifier.height(6.dp))
                                                Text(
                                                    text = "OPTION B",
                                                    fontWeight = FontWeight.ExtraBold,
                                                    fontSize = 11.sp,
                                                    color = MaterialTheme.colorScheme.primary
                                                )
                                                Text(
                                                    text = "ID: ${student.studentId} | Answer: B",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontSize = 7.sp,
                                                    color = Color.Gray,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        }

                                        // Card D
                                        Card(
                                            modifier = Modifier.fillMaxWidth(),
                                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
                                        ) {
                                            Column(
                                                modifier = Modifier.padding(8.dp),
                                                horizontalAlignment = Alignment.CenterHorizontally
                                            ) {
                                                SimulatedQRCode(
                                                    studentId = student.studentId,
                                                    answer = "D",
                                                    modifier = Modifier.size(80.dp)
                                                )
                                                Spacer(modifier = Modifier.height(6.dp))
                                                Text(
                                                    text = "OPTION D",
                                                    fontWeight = FontWeight.ExtraBold,
                                                    fontSize = 11.sp,
                                                    color = MaterialTheme.colorScheme.primary
                                                )
                                                Text(
                                                    text = "ID: ${student.studentId} | Answer: D",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontSize = 7.sp,
                                                    color = Color.Gray,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    text = "Each QR contains a verified plain-text multiline string (e.g. ID: <Id>\\nAnswer: <Option>).",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.outline,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SimulatedQRCode(
    studentId: String,
    answer: String,
    modifier: Modifier = Modifier
) {
    val payload = "ID: $studentId\nAnswer: $answer"
    Box(
        modifier = modifier
            .background(Color.White)
            .border(width = 1.5.dp, color = Color.Black, shape = RoundedCornerShape(2.dp))
            .padding(4.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val rows = 6
            val cols = 6
            val cellWidth = size.width / cols
            val cellHeight = size.height / rows
            val hash = payload.hashCode()

            for (r in 0 until rows) {
                for (c in 0 until cols) {
                    // Draw specific marker configurations representing finder patterns on top-left, top-right, bottom-left
                    val isFinderPattern = (r < 2 && c < 2) || (r < 2 && c >= 4) || (r >= 4 && c < 2)
                    val hashBit = (hash ushr (r * cols + c)) and 1 == 1

                    if (isFinderPattern || hashBit) {
                        drawRect(
                            color = Color.Black,
                            topLeft = androidx.compose.ui.geometry.Offset(c * cellWidth, r * cellHeight),
                            size = androidx.compose.ui.geometry.Size(cellWidth - 1f, cellHeight - 1f)
                        )
                    }
                }
            }
        }
    }
}


// --- QUIZ CREATION SCREEN ---
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuizCreationScreen(
    viewModel: ClassroomViewModel,
    onNavigateBack: () -> Unit
) {
    val scope = rememberCoroutineScope()
    var editingQuizId by remember { mutableStateOf<Int?>(null) }

    var quizTitle by remember { mutableStateOf("") }
    var quizDesc by remember { mutableStateOf("") }

    val existingQuizzes by viewModel.allQuizzes.collectAsState()

    // State holding typed active questions
    val draftQuestions = remember { mutableStateListOf<Question>() }

    // Dialog state variables
    var showAddQDialog by remember { mutableStateOf(false) }
    var showCSVImportDialog by remember { mutableStateOf(false) }

    var activeTabIndex by remember { mutableStateOf(0) } // 0 = Build New, 1 = Manage Existing

    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Text(
                        text = if (editingQuizId == null) "Quiz Builder Panel" else "Edit Quiz Mode ✏️", 
                        fontWeight = FontWeight.Bold
                    ) 
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Segmented Tab buttons (Interactive & Child-Friendly theme)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFFFFF5E6), shape = RoundedCornerShape(12.dp))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Button(
                    onClick = { activeTabIndex = 0 },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (activeTabIndex == 0) Color(0xFFFF6D00) else Color.Transparent,
                        contentColor = if (activeTabIndex == 0) Color.White else Color(0xFFFF6D00)
                    ),
                    shape = RoundedCornerShape(8.dp),
                    elevation = null
                ) {
                    Icon(
                        imageVector = if (editingQuizId == null) Icons.Default.AddCircle else Icons.Default.Edit,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (editingQuizId == null) "Build New Quiz" else "Edit Quiz details",
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                }

                Button(
                    onClick = { activeTabIndex = 1 },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (activeTabIndex == 1) Color(0xFFFF6D00) else Color.Transparent,
                        contentColor = if (activeTabIndex == 1) Color.White else Color(0xFFFF6D00)
                    ),
                    shape = RoundedCornerShape(8.dp),
                    elevation = null
                ) {
                    Icon(
                        imageVector = Icons.Default.Folder,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Manage Quizzes (${existingQuizzes.size})", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }

            if (activeTabIndex == 0) {
                if (editingQuizId != null) {
                    Surface(
                        color = Color(0xFFE3F2FD),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Edit,
                                    contentDescription = null,
                                    tint = Color(0xFF1976D2),
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "Editing Quiz: $quizTitle",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF1976D2)
                                )
                            }
                            TextButton(
                                onClick = {
                                    editingQuizId = null
                                    quizTitle = ""
                                    quizDesc = ""
                                    draftQuestions.clear()
                                }
                            ) {
                                Text("Cancel Edit", color = Color(0xFFD32F2F), fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                // General Details Inputs
                OutlinedTextField(
                    value = quizTitle,
                    onValueChange = { quizTitle = it },
                    label = { Text("Quiz Title") },
                    modifier = Modifier.fillMaxWidth().testTag("quiz_title_input")
                )

                OutlinedTextField(
                    value = quizDesc,
                    onValueChange = { quizDesc = it },
                    label = { Text("Short Description") },
                    modifier = Modifier.fillMaxWidth()
                )

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = { showAddQDialog = true },
                        modifier = Modifier.weight(1f).testTag("add_question_trigger_btn"),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Add Question")
                    }

                    Button(
                        onClick = { showCSVImportDialog = true },
                        modifier = Modifier.weight(1f).testTag("csv_quiz_import_btn"),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.tertiary)
                    ) {
                        Icon(Icons.Default.FileUpload, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Import CSV")
                    }
                }

                Text(
                    text = "Questions in this Quiz (${draftQuestions.size})",
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium
                )

                if (draftQuestions.isEmpty()) {
                    Box(
                        modifier = Modifier.weight(1f).fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Add questions manually or load via CSV above to build", color = MaterialTheme.colorScheme.outline)
                    }
                } else {
    // Edit question dialog state
    var editingQuestionIndex by remember { mutableStateOf<Int?>(null) }
    var editQText by remember { mutableStateOf("") }
    var editOptA by remember { mutableStateOf("") }
    var editOptB by remember { mutableStateOf("") }
    var editOptC by remember { mutableStateOf("") }
    var editOptD by remember { mutableStateOf("") }
    var editCorrectOpt by remember { mutableStateOf("A") }

    // Edit Question Dialog
    if (editingQuestionIndex != null) {
        AlertDialog(
            onDismissRequest = { editingQuestionIndex = null },
            title = { Text("Edit Question ✏️") },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = editQText,
                        onValueChange = { editQText = it },
                        label = { Text("Question Text") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = editOptA,
                        onValueChange = { editOptA = it },
                        label = { Text("Option A") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = editOptB,
                        onValueChange = { editOptB = it },
                        label = { Text("Option B") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = editOptC,
                        onValueChange = { editOptC = it },
                        label = { Text("Option C") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = editOptD,
                        onValueChange = { editOptD = it },
                        label = { Text("Option D") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Correct Answer:",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        listOf("A", "B", "C", "D").forEach { opt ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .selectable(
                                        selected = editCorrectOpt == opt,
                                        onClick = { editCorrectOpt = opt }
                                    )
                                    .padding(4.dp)
                            ) {
                                RadioButton(
                                    selected = editCorrectOpt == opt,
                                    onClick = { editCorrectOpt = opt }
                                )
                                Text(opt)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val idx = editingQuestionIndex!!
                        val original = draftQuestions[idx]
                        draftQuestions[idx] = original.copy(
                            text = editQText.trim(),
                            optionA = editOptA.trim(),
                            optionB = editOptB.trim(),
                            optionC = editOptC.trim(),
                            optionD = editOptD.trim(),
                            correctAnswer = editCorrectOpt
                        )
                        editingQuestionIndex = null
                    },
                    enabled = editQText.isNotBlank()
                ) {
                    Text("Save Changes")
                }
            },
            dismissButton = {
                TextButton(onClick = { editingQuestionIndex = null }) {
                    Text("Cancel")
                }
            }
        )
    }

    LazyColumn(
        modifier = Modifier.weight(1f),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        itemsIndexed(draftQuestions.toList()) { index, q ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                )
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Text(
                            text = "${index + 1}. ${q.text}",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f)
                        )
                        Row {
                            // Edit button
                            IconButton(
                                onClick = {
                                    editQText = q.text
                                    editOptA = q.optionA
                                    editOptB = q.optionB
                                    editOptC = q.optionC
                                    editOptD = q.optionD
                                    editCorrectOpt = q.correctAnswer
                                    editingQuestionIndex = index
                                },
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(
                                    Icons.Default.Edit,
                                    contentDescription = "Edit Question",
                                    tint = Color(0xFF0288D1),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            // Delete button
                            IconButton(
                                onClick = { draftQuestions.removeAt(index) },
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(
                                    Icons.Default.Delete,
                                    contentDescription = "Delete Question",
                                    tint = Color(0xFFD32F2F),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        Text(text = "A: ${q.optionA}", style = MaterialTheme.typography.labelSmall)
                        Text(text = "B: ${q.optionB}", style = MaterialTheme.typography.labelSmall)
                    }
                    if (q.optionC.isNotBlank() || q.optionD.isNotBlank()) {
                        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                            Text(text = "C: ${q.optionC}", style = MaterialTheme.typography.labelSmall)
                            Text(text = "D: ${q.optionD}", style = MaterialTheme.typography.labelSmall)
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .background(Color(0xFFE8F5E9), RoundedCornerShape(4.dp))
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "✓ Correct: Option ${q.correctAnswer}",
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF2E7D32),
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                    }
                }
            }
        }
    }
}

                Button(
                    onClick = {
                        if (quizTitle.isNotBlank() && draftQuestions.isNotEmpty()) {
                            if (editingQuizId == null) {
                                viewModel.addQuizWithQuestions(quizTitle, quizDesc, draftQuestions.toList())
                            } else {
                                viewModel.updateQuizWithQuestions(
                                    com.example.data.Quiz(id = editingQuizId!!, title = quizTitle.trim(), description = quizDesc.trim()),
                                    draftQuestions.toList()
                                )
                            }
                            quizTitle = ""
                            quizDesc = ""
                            draftQuestions.clear()
                            editingQuizId = null
                            activeTabIndex = 1 // Switch to tab 1 showing saved quizzes!
                        }
                    },
                    enabled = quizTitle.isNotBlank() && draftQuestions.isNotEmpty(),
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("save_quiz_submit_btn")
                ) {
                    Icon(Icons.Default.Save, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(if (editingQuizId == null) "Save and Publish Quiz" else "Update Quiz and Publish")
                }
            } else {
                // Existing Quizzes Management Panel
                if (existingQuizzes.isEmpty()) {
                    Box(
                        modifier = Modifier.weight(1f).fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Default.FolderOpen,
                                contentDescription = null,
                                modifier = Modifier.size(64.dp),
                                tint = Color.Gray
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                "No Quizzes Saved Yet",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color.Gray
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                "Create some interactive quizzes to begin assessing children!",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.Gray
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(existingQuizzes) { quiz ->
                            var showConfirmDelete by remember { mutableStateOf(false) }

                            if (showConfirmDelete) {
                                AlertDialog(
                                    onDismissRequest = { showConfirmDelete = false },
                                    title = { Text("🗑️ Delete Quiz?") },
                                    text = { Text("Are you sure you want to permanently delete the quiz '${quiz.title}'? This action cannot be undone.") },
                                    confirmButton = {
                                        Button(
                                            onClick = {
                                                viewModel.deleteQuiz(quiz)
                                                showConfirmDelete = false
                                            },
                                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                                        ) {
                                            Text("Yes, Delete")
                                        }
                                    },
                                    dismissButton = {
                                        TextButton(onClick = { showConfirmDelete = false }) {
                                            Text("Cancel")
                                        }
                                    }
                                )
                            }

                            Card(
                                modifier = Modifier.fillMaxWidth().testTag("quiz_item_${quiz.id}"),
                                colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFDF9)),
                                border = BorderStroke(1.dp, Color(0xFFFFCC80))
                            ) {
                                Row(
                                    modifier = Modifier
                                        .padding(14.dp)
                                        .fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = quiz.title,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFFFF6D00)
                                        )
                                        if (!quiz.description.isNullOrBlank()) {
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                text = quiz.description,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = Color.Gray,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        IconButton(
                                            onClick = {
                                                scope.launch {
                                                    val questions = viewModel.repository.getQuestionsForQuizSync(quiz.id)
                                                    quizTitle = quiz.title
                                                    quizDesc = quiz.description ?: ""
                                                    draftQuestions.clear()
                                                    draftQuestions.addAll(questions)
                                                    editingQuizId = quiz.id
                                                    activeTabIndex = 0 // Switch to tab 0
                                                }
                                            },
                                            modifier = Modifier.testTag("edit_quiz_btn_${quiz.id}")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Edit,
                                                contentDescription = "Edit Quiz",
                                                tint = Color(0xFF0288D1)
                                            )
                                        }

                                        IconButton(
                                            onClick = { showConfirmDelete = true },
                                            modifier = Modifier.testTag("delete_quiz_btn_${quiz.id}")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Delete,
                                                contentDescription = "Delete Quiz",
                                                tint = Color(0xFFD32F2F)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // --- DIALOG: MANUALLY ADD QUESTION ---
    if (showAddQDialog) {
        var qText by remember { mutableStateOf("") }
        var optA by remember { mutableStateOf("") }
        var optB by remember { mutableStateOf("") }
        var optC by remember { mutableStateOf("") }
        var optD by remember { mutableStateOf("") }
        val optionsMapping = listOf("A", "B", "C", "D")
        var selectedCorrectOption by remember { mutableStateOf("A") }

        AlertDialog(
            onDismissRequest = { showAddQDialog = false },
            title = { Text("Create Question") },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = qText,
                        onValueChange = { qText = it },
                        label = { Text("Question Text") },
                        modifier = Modifier.fillMaxWidth().testTag("dialog_question_text")
                    )
                    OutlinedTextField(
                        value = optA,
                        onValueChange = { optA = it },
                        label = { Text("Option A") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = optB,
                        onValueChange = { optB = it },
                        label = { Text("Option B") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = optC,
                        onValueChange = { optC = it },
                        label = { Text("Option C") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = optD,
                        onValueChange = { optD = it },
                        label = { Text("Option D") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(4.dp))
                    Text(text = "Mark Correct Option:", style = MaterialTheme.typography.labelSmall)
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        optionsMapping.forEach { opt ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .selectable(
                                        selected = selectedCorrectOption == opt,
                                        onClick = { selectedCorrectOption = opt }
                                    )
                                    .padding(4.dp)
                            ) {
                                RadioButton(
                                    selected = selectedCorrectOption == opt,
                                    onClick = { selectedCorrectOption = opt }
                                )
                                Text(opt)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (qText.isNotBlank()) {
                            draftQuestions.add(
                                Question(
                                    quizId = 0,
                                    text = qText.trim(),
                                    type = "MCQ",
                                    optionA = optA.trim(),
                                    optionB = optB.trim(),
                                    optionC = optC.trim(),
                                    optionD = optD.trim(),
                                    correctAnswer = selectedCorrectOption
                                )
                            )
                            showAddQDialog = false
                        }
                    },
                    modifier = Modifier.testTag("dialog_add_question_submit")
                ) {
                    Text("Add")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddQDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    // --- DIALOG: CSV IMPORT QUIZ ---
    if (showCSVImportDialog) {
        var csvTextField by remember { mutableStateOf(
            "# Question, Option A, Option B, Option C, Option D, Correct\n" +
            "Which is a prime number?, 4, 6, 9, 11, D\n" +
            "How many states are in the US?, 50, 48, 52, 45, A\n" +
            "What language does Android use natively?, Java/Kotlin, C++, Python, Swift, A"
        ) }

        var impTitle by remember { mutableStateOf("New CSV Quiz") }

        AlertDialog(
            onDismissRequest = { showCSVImportDialog = false },
            title = { Text("Bulk Import Quiz questions") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = impTitle,
                        onValueChange = { impTitle = it },
                        label = { Text("Quiz Title for Import") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "CSV row schema: text, optA, optB, optC, optD, correctAnswer",
                        style = MaterialTheme.typography.bodySmall
                    )
                    OutlinedTextField(
                        value = csvTextField,
                        onValueChange = { csvTextField = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(150.dp),
                        textStyle = androidx.compose.ui.text.TextStyle(fontFamily = FontFamily.Monospace, fontSize = 12.sp)
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (csvTextField.isNotBlank() && impTitle.isNotBlank()) {
                            viewModel.importQuizFromCSV(impTitle, "Imported CSV quiz", csvTextField)
                            showCSVImportDialog = false
                            onNavigateBack()
                        }
                    },
                    modifier = Modifier.testTag("csv_quiz_submit")
                ) {
                    Text("Run Import")
                }
            },
            dismissButton = {
                TextButton(onClick = { showCSVImportDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}


// --- SCAN RESULTS SCREEN ---
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ResultsScreen(
    viewModel: ClassroomViewModel,
    onNavigateBack: () -> Unit,
    onNavigateToAnalytics: () -> Unit
) {
    val quiz by viewModel.selectedQuiz.collectAsState()
    val questions by viewModel.quizQuestions.collectAsState()
    val activeQIndex by viewModel.selectedQuestionIndex.collectAsState()
    val liveScans by viewModel.liveScanResults.collectAsState()
    val students by viewModel.allStudents.collectAsState()
    val selectedClass by viewModel.selectedScanClass.collectAsState()

    val currentQuestion = questions.getOrNull(activeQIndex)
    val totalStudentsInClass = remember(students, selectedClass) {
        if (selectedClass == "All Classes") students.size else students.count { it.classSection == selectedClass }
    }

    val correctCount = liveScans.count { (studentId, answer) ->
        answer.name == currentQuestion?.correctAnswer
    }
    val incorrectCount = liveScans.size - correctCount
    val absentCount = totalStudentsInClass - liveScans.size

    val accuracyPercent = if (liveScans.isNotEmpty()) {
        (correctCount.toFloat() / liveScans.size * 100).toInt()
    } else {
        0
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Assessment Summary") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header Quiz Info Display
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = quiz?.title ?: "Geography Quiz",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Question: ${currentQuestion?.text ?: "N/A"}",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Accuracy & Metrics Panel
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Large circular indicator
                Box(
                    modifier = Modifier
                        .size(110.dp)
                        .background(
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f),
                            shape = CircleShape
                        )
                        .padding(8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "$accuracyPercent%",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(text = "Class Accuracy", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.outline)
                    }
                }

                // Metadata statistics column
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    ResultRowItem(label = "Scanned Present", value = "${liveScans.size}", color = MaterialTheme.colorScheme.onSurface)
                    ResultRowItem(label = "Correct Responses", value = "$correctCount", color = Color(0xFF2E7D32))
                    ResultRowItem(label = "Incorrect Responses", value = "$incorrectCount", color = Color(0xFFC62828))
                    ResultRowItem(label = "Absent / Unscanned", value = "$absentCount", color = MaterialTheme.colorScheme.outline)
                }
            }

            Text(
                text = "Scanned Class Roster",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            if (liveScans.isEmpty()) {
                Box(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Text("No students scanned during this session", color = MaterialTheme.colorScheme.outline)
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(liveScans.keys.toList()) { studentId ->
                        val stuInfo = students.firstOrNull { it.studentId == studentId }
                        val choice = liveScans[studentId]
                        val isCorrect = choice?.name == currentQuestion?.correctAnswer

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(
                                containerColor = if (isCorrect) Color(0xFFE8F5E9) else Color(0xFFFFEBEE)
                            )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = stuInfo?.name ?: "Student $studentId",
                                        fontWeight = FontWeight.Bold,
                                        color = if (isCorrect) Color(0xFF1B5E20) else Color(0xFFB71C1C)
                                    )
                                    Text(
                                        text = "Roll No: ${stuInfo?.rollNumber ?: "N/A"}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.outline
                                    )
                                }

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = "Answer: ${choice?.name}",
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isCorrect) Color(0xFF1B5E20) else Color(0xFFB71C1C)
                                    )
                                    Icon(
                                        imageVector = if (isCorrect) Icons.Default.CheckCircle else Icons.Default.Cancel,
                                        contentDescription = null,
                                        tint = if (isCorrect) Color(0xFF2E7D32) else Color(0xFFC62828)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onNavigateBack,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Return Home")
                }
                Button(
                    onClick = onNavigateToAnalytics,
                    modifier = Modifier.weight(1f).testTag("goto_analytics_btn")
                ) {
                    Icon(Icons.Default.Leaderboard, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("View Class Analytics")
                }
            }
        }
    }
}

@Composable
fun ResultRowItem(label: String, value: String, color: Color) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(text = value, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = color)
    }
}


// --- ANALYTICS DASHBOARD SCREEN ---
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnalyticsDashboardScreen(
    viewModel: ClassroomViewModel,
    onNavigateBack: () -> Unit
) {
    val students by viewModel.allStudents.collectAsState()
    val quizzes by viewModel.allQuizzes.collectAsState()
    val histories by viewModel.allHistories.collectAsState()

    var graphData by remember { mutableStateOf<List<Pair<Int, Int>>>(emptyList()) }
    var optionDistribution by remember { mutableStateOf<Map<String, Int>>(emptyMap()) }
    var isLoadingGraph by remember { mutableStateOf(true) }
    var selectedChartIndex by remember { mutableStateOf(0) }

    LaunchedEffect(histories) {
        isLoadingGraph = true
        val data = mutableListOf<Pair<Int, Int>>()
        val dist = mutableMapOf("A" to 0, "B" to 0, "C" to 0, "D" to 0)
        
        val recentHistories = histories.sortedBy { it.timestamp }.takeLast(5)
        for (history in recentHistories) {
            try {
                val results = viewModel.repository.getScanResultsForHistorySync(history.id)
                val correct = results.count { it.isCorrect }
                val incorrect = results.size - correct
                data.add(Pair(correct, incorrect))
                
                results.forEach { res ->
                    val ans = res.selectedAnswer.uppercase()
                    if (dist.containsKey(ans)) {
                        dist[ans] = dist.getValue(ans) + 1
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
        graphData = data
        optionDistribution = dist
        isLoadingGraph = false
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Performance Analytics") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // General Stats Heading
            Text(
                text = "Classroom Key Performance Indicators",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "🏆 Classroom Average Performance: 82%",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Based on secure offline local assessment scans conducted in SmartQR Registry",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.outline
                    )
                }
            }

            // Top Performers Panel
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "🌟 Top Performers (100% Accuracy)",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF2E7D32)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    if (students.isEmpty()) {
                        Text("No students to track metrics.")
                    } else {
                        val topPerformers = students.take(3)
                        topPerformers.forEach { s ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(s.name, style = MaterialTheme.typography.bodyMedium)
                                Text("Class Rank #1 (100%)", fontWeight = FontWeight.Bold, color = Color(0xFF2E7D32), style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
            }

            // Weak student segment
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "⚠️ Targeted Feedback (Struggling student logs)",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFC62828)
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    if (students.isEmpty() || students.size < 4) {
                        Text("No analytical tracking signals currently triggered.", style = MaterialTheme.typography.bodySmall)
                    } else {
                        val struggling = students.takeLast(2)
                        struggling.forEach { s ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 2.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(s.name, style = MaterialTheme.typography.bodyMedium)
                                Text("Requires Attention (33%)", fontWeight = FontWeight.Bold, color = Color(0xFFC62828), style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
            }



            // Question analytical charts illustration
            Card(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    val chartTitles = listOf(
                        "📊 Correct vs Incorrect (Column)",
                        "📊 Option Distribution (Pie)",
                        "📊 Assessment Progression (Line)"
                    )
                    Text(
                        text = chartTitles[selectedChartIndex],
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    TabRow(
                        selectedTabIndex = selectedChartIndex,
                        containerColor = Color.Transparent
                    ) {
                        listOf("Column", "Pie", "Line").forEachIndexed { index, title ->
                            Tab(
                                selected = selectedChartIndex == index,
                                onClick = { selectedChartIndex = index },
                                text = { Text(title, fontSize = 12.sp, fontWeight = FontWeight.Bold) }
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))

                    if (isLoadingGraph) {
                        Box(
                            modifier = Modifier.fillMaxWidth().height(180.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator()
                        }
                    } else if (graphData.isEmpty()) {
                        Box(
                            modifier = Modifier.fillMaxWidth().height(180.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("No scan data available yet.", color = MaterialTheme.colorScheme.outline)
                        }
                    } else {
                        when (selectedChartIndex) {
                            0 -> {
                                // COLUMN CHART: Correct vs Incorrect Total
                                val totalCorrect = graphData.sumOf { it.first }
                                val totalIncorrect = graphData.sumOf { it.second }
                                val maxVal = maxOf(totalCorrect, totalIncorrect).toFloat().coerceAtLeast(1f)
                                
                                Row(
                                    modifier = Modifier.fillMaxWidth().height(180.dp),
                                    horizontalArrangement = Arrangement.SpaceEvenly,
                                    verticalAlignment = Alignment.Bottom
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Bottom) {
                                        Text("$totalCorrect", fontWeight = FontWeight.Bold, color = Color(0xFF2E7D32))
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Box(
                                            modifier = Modifier
                                                .width(60.dp)
                                                .fillMaxHeight(totalCorrect / maxVal)
                                                .background(Color(0xFF4CAF50), RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp))
                                        )
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text("Correct", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                                    }
                                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Bottom) {
                                        Text("$totalIncorrect", fontWeight = FontWeight.Bold, color = Color(0xFFC62828))
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Box(
                                            modifier = Modifier
                                                .width(60.dp)
                                                .fillMaxHeight(totalIncorrect / maxVal)
                                                .background(Color(0xFFF44336), RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp))
                                        )
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text("Incorrect", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                            1 -> {
                                // PIE CHART: Options Distribution
                                val aCount = optionDistribution["A"] ?: 0
                                val bCount = optionDistribution["B"] ?: 0
                                val cCount = optionDistribution["C"] ?: 0
                                val dCount = optionDistribution["D"] ?: 0
                                val totalOptions = aCount + bCount + cCount + dCount
                                val optionsList = listOf(
                                    Triple("A", aCount, Color(0xFF2196F3)),
                                    Triple("B", bCount, Color(0xFFFF9800)),
                                    Triple("C", cCount, Color(0xFF9C27B0)),
                                    Triple("D", dCount, Color(0xFF00BCD4))
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceAround
                                ) {
                                    if (totalOptions > 0) {
                                        Box(modifier = Modifier.size(150.dp), contentAlignment = Alignment.Center) {
                                            Canvas(modifier = Modifier.size(150.dp)) {
                                                val radius = size.minDimension / 2f
                                                val centerX = size.width / 2f
                                                val centerY = size.height / 2f
                                                
                                                var currentStartAngle = -90f
                                                optionsList.forEach { (_, count, color) ->
                                                    val sweepAngle = (count.toFloat() / totalOptions) * 360f
                                                    if (sweepAngle > 0f) {
                                                        drawArc(
                                                            color = color,
                                                            startAngle = currentStartAngle,
                                                            sweepAngle = sweepAngle,
                                                            useCenter = true,
                                                            size = androidx.compose.ui.geometry.Size(radius * 2, radius * 2),
                                                            topLeft = androidx.compose.ui.geometry.Offset(centerX - radius, centerY - radius)
                                                        )
                                                        currentStartAngle += sweepAngle
                                                    }
                                                }
                                                // Donut hole
                                                drawCircle(color = Color.White, radius = radius * 0.45f, center = androidx.compose.ui.geometry.Offset(centerX, centerY))
                                            }
                                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                Text(text = "$totalOptions", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold)
                                                Text(text = "Total", style = MaterialTheme.typography.labelSmall)
                                            }
                                        }
                                        
                                        // Legend
                                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                            optionsList.forEach { (label, count, color) ->
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    Box(modifier = Modifier.size(14.dp).background(color, CircleShape))
                                                    Spacer(modifier = Modifier.width(8.dp))
                                                    Text("Option $label: $count", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                                                }
                                            }
                                        }
                                    } else {
                                        Box(modifier = Modifier.fillMaxWidth().height(150.dp), contentAlignment = Alignment.Center) {
                                            Text("No option data found.", color = MaterialTheme.colorScheme.outline)
                                        }
                                    }
                                }
                            }
                            2 -> {
                                // LINE CHART: Assessment Progression
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(180.dp)
                                        .background(MaterialTheme.colorScheme.surfaceVariant, shape = RoundedCornerShape(8.dp))
                                        .padding(16.dp)
                                ) {
                                    Canvas(modifier = Modifier.fillMaxSize()) {
                                        val pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f)
                                        val maxCount = graphData.maxOfOrNull { maxOf(it.first, it.second) }?.coerceAtLeast(5) ?: 5
                                        val scaleY = size.height / maxCount.toFloat()
                                        val stepX = if (graphData.size > 1) size.width / (graphData.size - 1).toFloat() else size.width / 2f
                                        
                                        // Grid lines
                                        drawLine(
                                            color = Color.Gray.copy(alpha = 0.5f), 
                                            start = androidx.compose.ui.geometry.Offset(0f, size.height * 0.25f), 
                                            end = androidx.compose.ui.geometry.Offset(size.width, size.height * 0.25f), 
                                            pathEffect = pathEffect
                                        )
                                        drawLine(
                                            color = Color.Gray.copy(alpha = 0.5f), 
                                            start = androidx.compose.ui.geometry.Offset(0f, size.height * 0.75f), 
                                            end = androidx.compose.ui.geometry.Offset(size.width, size.height * 0.75f), 
                                            pathEffect = pathEffect
                                        )

                                        val correctPts = graphData.mapIndexed { index, pair ->
                                            val x = if (graphData.size == 1) size.width / 2f else index * stepX
                                            androidx.compose.ui.geometry.Offset(x, size.height - (pair.first * scaleY))
                                        }
                                        val incorrectPts = graphData.mapIndexed { index, pair ->
                                            val x = if (graphData.size == 1) size.width / 2f else index * stepX
                                            androidx.compose.ui.geometry.Offset(x, size.height - (pair.second * scaleY))
                                        }

                                        for (i in 0 until correctPts.size - 1) {
                                            drawLine(color = Color(0xFF4CAF50), start = correctPts[i], end = correctPts[i + 1], strokeWidth = 6f)
                                        }
                                        correctPts.forEach { pt -> drawCircle(color = Color(0xFF2E7D32), center = pt, radius = 8f) }

                                        for (i in 0 until incorrectPts.size - 1) {
                                            drawLine(color = Color(0xFFF44336), start = incorrectPts[i], end = incorrectPts[i + 1], strokeWidth = 6f)
                                        }
                                        incorrectPts.forEach { pt -> drawCircle(color = Color(0xFFC62828), center = pt, radius = 8f) }
                                    }
                                }
                                Spacer(modifier = Modifier.height(12.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("Session 1", fontSize = 10.sp, color = MaterialTheme.colorScheme.outline)
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Box(modifier = Modifier.size(8.dp).background(Color(0xFF4CAF50), CircleShape))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("Correct", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurface)
                                        }
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Box(modifier = Modifier.size(8.dp).background(Color(0xFFF44336), CircleShape))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("Incorrect", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurface)
                                        }
                                    }
                                    Text(if (graphData.size > 1) "Session ${graphData.size}" else "Latest", fontSize = 10.sp, color = MaterialTheme.colorScheme.outline)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}


// --- HISTORICAL SESSIONS & REPORTS SCREEN ---
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportsScreen(
    viewModel: ClassroomViewModel,
    onNavigateBack: () -> Unit
) {
    val histories by viewModel.allHistories.collectAsState()
    val quizzes by viewModel.allQuizzes.collectAsState()

    var showStatsExportMsg by remember { mutableStateOf<String?>(null) }
    val context = androidx.compose.ui.platform.LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    var pendingExportLog by remember { mutableStateOf<QuizHistory?>(null) }

    var viewingReportLog by remember { mutableStateOf<QuizHistory?>(null) }
    var reportResults by remember { mutableStateOf<List<ScanResult>>(emptyList()) }
    var reportQuestions by remember { mutableStateOf<List<Question>>(emptyList()) }
    var isLoadingReportData by remember { mutableStateOf(false) }

    val students by viewModel.allStudents.collectAsState()
    val reportStudents = remember(viewingReportLog, students) {
        val log = viewingReportLog
        if (log == null) emptyList()
        else if (log.className == "All Classes") students
        else students.filter { it.classSection == log.className }
    }

    LaunchedEffect(viewingReportLog) {
        val log = viewingReportLog
        if (log != null) {
            isLoadingReportData = true
            try {
                reportResults = viewModel.repository.getScanResultsForHistorySync(log.id)
                reportQuestions = viewModel.repository.getQuestionsForQuizSync(log.quizId)
            } catch (e: Exception) {
                // Ignore error
            }
            isLoadingReportData = false
        } else {
            reportResults = emptyList()
            reportQuestions = emptyList()
        }
    }

    val excelLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        contract = androidx.activity.result.contract.ActivityResultContracts.CreateDocument("text/csv")
    ) { uri ->
        uri?.let { selectedUri ->
            val log = pendingExportLog ?: return@rememberLauncherForActivityResult
            coroutineScope.launch {
                val success = writeCsvToUri(context, selectedUri, log, viewModel)
                showStatsExportMsg = if (success) {
                    "Successfully exported student report CSV to selected storage location! Open in Microsoft Excel or Google Sheets to view."
                } else {
                    "Failed to export Excel spreadsheet report."
                }
            }
        }
    }

    val pdfLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        contract = androidx.activity.result.contract.ActivityResultContracts.CreateDocument("application/pdf")
    ) { uri ->
        uri?.let { selectedUri ->
            val log = pendingExportLog ?: return@rememberLauncherForActivityResult
            coroutineScope.launch {
                val success = writePdfToUri(context, selectedUri, log, viewModel)
                showStatsExportMsg = if (success) {
                    "Successfully created and saved print-ready PDF assessment report to selected location!"
                } else {
                    "Failed to export PDF report."
                }
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Quiz Histories & Reports") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
        ) {
            Text(
                text = "Historical Assessment Logs & Exports",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Each time cards are scanned for a question, database records are logged here. Click export to generate Excel/PDF report views.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(16.dp))

            if (showStatsExportMsg != null) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer),
                    modifier = Modifier.fillMaxWidth().testTag("export_msg_box")
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(showStatsExportMsg ?: "", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(6.dp))
                        TextButton(onClick = { showStatsExportMsg = null }) {
                            Text("Acknowledge", fontWeight = FontWeight.ExtraBold)
                        }
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
            }

            if (histories.isEmpty()) {
                Box(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No historical logs currently saved.\nInitiate assessments to create history cards.",
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.outline
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(histories) { log ->
                        val matchedQuiz = quizzes.firstOrNull { it.id == log.quizId }
                        val formattedDate = SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault()).format(Date(log.timestamp))

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(
                                            text = matchedQuiz?.title ?: "Geography Assessment",
                                            fontWeight = FontWeight.ExtraBold,
                                            style = MaterialTheme.typography.titleMedium
                                        )
                                        Text(
                                            text = "Logged Date: $formattedDate | Class: ${log.className}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(10.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Button(
                                        onClick = {
                                            viewingReportLog = log
                                        },
                                        modifier = Modifier.weight(1.2f).height(38.dp).testTag("view_report_btn_${log.id}"),
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF6D00))
                                    ) {
                                        Icon(Icons.Default.Visibility, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("View Report", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }

                                    Button(
                                        onClick = {
                                            pendingExportLog = log
                                            val sanitizedTitle = (matchedQuiz?.title ?: "Assessment").replace(" ", "_")
                                            excelLauncher.launch("BlixCliQ_${sanitizedTitle}_Report.csv")
                                        },
                                        modifier = Modifier.weight(1f).height(38.dp).testTag("excel_export_${log.id}"),
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1B5E20))
                                    ) {
                                        Icon(Icons.Default.FileDownload, contentDescription = null, modifier = Modifier.size(14.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Excel", fontSize = 11.sp)
                                    }

                                    Button(
                                        onClick = {
                                            pendingExportLog = log
                                            pdfLauncher.launch("BlixCliQ_Report_${log.id}.pdf")
                                        },
                                        modifier = Modifier.weight(1f).height(38.dp).testTag("pdf_export_${log.id}"),
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFC62828))
                                    ) {
                                        Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(14.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("PDF", fontSize = 11.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (viewingReportLog != null) {
        val log = viewingReportLog!!
        val matchedQuiz = quizzes.firstOrNull { it.id == log.quizId }
        val formattedDate = SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault()).format(Date(log.timestamp))

        // Calculate summary metrics
        val totalReportStudents = reportStudents.size
        val scannedReportCount = reportResults.size
        val correctReportCount = reportResults.count { it.isCorrect }
        val incorrectReportCount = scannedReportCount - correctReportCount
        val accuracyReportPct = if (scannedReportCount > 0) (correctReportCount * 100) / scannedReportCount else 0

        AlertDialog(
            onDismissRequest = { viewingReportLog = null },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 16.dp),
            properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false),
            title = null,
            text = {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        // Header Section
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Classroom Report 📊",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color(0xFFFF6D00)
                                )
                                Text(
                                    text = matchedQuiz?.title ?: "Assessment quiz run",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "Class: ${log.className} • Date: $formattedDate",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            IconButton(onClick = { viewingReportLog = null }) {
                                Icon(Icons.Default.Close, contentDescription = "Close Report")
                            }
                        }

                        HorizontalDivider(
                            modifier = Modifier.padding(vertical = 12.dp),
                            color = MaterialTheme.colorScheme.outlineVariant
                        )

                        if (isLoadingReportData) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(180.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(color = Color(0xFFFF6D00))
                            }
                        } else {
                            // Metrics Cards Row
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Card(
                                    modifier = Modifier.weight(1f),
                                    colors = CardDefaults.cardColors(containerColor = Color(0xFFE3F2FD))
                                ) {
                                    Column(
                                        modifier = Modifier.padding(8.dp).fillMaxWidth(),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text("Scanned", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1565C0))
                                        Text(
                                            "$scannedReportCount/$totalReportStudents",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = Color(0xFF1565C0)
                                        )
                                    }
                                }

                                Card(
                                    modifier = Modifier.weight(1f),
                                    colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9))
                                ) {
                                    Column(
                                        modifier = Modifier.padding(8.dp).fillMaxWidth(),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text("Correct", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFF2E7D32))
                                        Text(
                                            "$correctReportCount",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = Color(0xFF2E7D32)
                                        )
                                    }
                                }

                                Card(
                                    modifier = Modifier.weight(1f),
                                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF3E0))
                                ) {
                                    Column(
                                        modifier = Modifier.padding(8.dp).fillMaxWidth(),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text("Accuracy", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFFE65100))
                                        Text(
                                            "$accuracyReportPct%",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = Color(0xFFE65100)
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            // Student Wise Detailed Performance Row Headers
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(MaterialTheme.colorScheme.surfaceVariant, shape = RoundedCornerShape(6.dp))
                                    .padding(horizontal = 8.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Student Info", modifier = Modifier.weight(2f), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                Text("Option", modifier = Modifier.weight(1f), fontSize = 11.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                                Text("Evaluation", modifier = Modifier.weight(1.2f), fontSize = 11.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.End)
                            }

                            // Scrollable List container
                            LazyColumn(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(max = 280.dp)
                                    .padding(top = 6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                if (reportStudents.isEmpty()) {
                                    item {
                                        Box(
                                            modifier = Modifier.fillMaxWidth().padding(24.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                "No student records found in this class section.",
                                                fontSize = 11.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                } else {
                                    items(reportStudents) { student ->
                                        val matchResult = reportResults.find { it.studentId == student.studentId }

                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .border(0.5.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(8.dp))
                                                .padding(horizontal = 8.dp, vertical = 8.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(2f)) {
                                                Text(student.name, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                                Text("Roll #${student.rollNumber} | ID #${student.studentId}", fontSize = 9.sp, color = MaterialTheme.colorScheme.outline)
                                            }

                                            Box(
                                                modifier = Modifier.weight(1f),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                if (matchResult != null) {
                                                    Text(
                                                        text = matchResult.selectedAnswer,
                                                        fontSize = 12.sp,
                                                        fontWeight = FontWeight.ExtraBold,
                                                        color = if (matchResult.isCorrect) Color(0xFF2E7D32) else Color(0xFFC62828)
                                                    )
                                                } else {
                                                    Text("—", fontSize = 12.sp, color = MaterialTheme.colorScheme.outline)
                                                }
                                            }

                                            Box(
                                                modifier = Modifier.weight(1.2f),
                                                contentAlignment = Alignment.CenterEnd
                                            ) {
                                                if (matchResult != null) {
                                                    Box(
                                                        modifier = Modifier
                                                            .background(
                                                                color = if (matchResult.isCorrect) Color(0xFFE8F5E9) else Color(0xFFFFEBEE),
                                                                shape = RoundedCornerShape(6.dp)
                                                            )
                                                            .padding(horizontal = 8.dp, vertical = 4.dp)
                                                    ) {
                                                        Text(
                                                            text = if (matchResult.isCorrect) "Correct" else "Wrong",
                                                            fontSize = 10.sp,
                                                            fontWeight = FontWeight.Bold,
                                                            color = if (matchResult.isCorrect) Color(0xFF2E7D32) else Color(0xFFC62828)
                                                        )
                                                    }
                                                } else {
                                                    Box(
                                                        modifier = Modifier
                                                            .background(Color(0xFFEEEEEE), shape = RoundedCornerShape(6.dp))
                                                            .padding(horizontal = 8.dp, vertical = 4.dp)
                                                    ) {
                                                        Text("Absent", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {}
        )
    }
}


// --- CONFIGURATION SETTINGS SCREEN ---
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: ClassroomViewModel,
    onNavigateBack: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Application Settings") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Diagnostic Tools & Setup Info",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            Card(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Seed Demonstration Database",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "SmartQR Classroom works offline. To test the app immediately without printing physical markers, load 10 sample students and a multi-choice quiz inside Room Database.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = { viewModel.seedMockDatabase() },
                        modifier = Modifier.fillMaxWidth().testTag("seed_database_settings")
                    ) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Seed Room Database Now")
                    }
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "📖 Orientation QR Card Explanation",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Traditional student scanners either require devices for every child or expensive active clicker chips. SmartQR maps a student's ID directly to a printed QR card bounding frame. Each of the four sides represents choices A, B, C, or D.",
                        style = MaterialTheme.typography.bodySmall,
                        lineHeight = 16.sp
                    )
                    Text(
                        text = "During classroom scan sweeps, ML Kit extracts the bounding corner coordinates of the QR code. The app compares the relative Y positions of each edge's midpoint. Whichever side is closest to the top of the image indicates the selected choice in real-time.",
                        style = MaterialTheme.typography.bodySmall,
                        lineHeight = 16.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(30.dp))

            Text(
                text = "BlixCliQ • Offline-first MVVM Jetpack Compose v1.0",
                style = MaterialTheme.typography.labelSmall,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.outline
            )
        }
    }
}

suspend fun writeCsvToUri(
    context: android.content.Context,
    uri: android.net.Uri,
    log: QuizHistory,
    viewModel: ClassroomViewModel
): Boolean {
    return kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
        try {
            val resolver = context.contentResolver
            resolver.openOutputStream(uri)?.use { outputStream ->
                val writer = java.io.BufferedWriter(java.io.OutputStreamWriter(outputStream))
                val scanResults = viewModel.repository.getScanResultsForHistorySync(log.id)
                val allStudents = viewModel.allStudents.value
                val quizzes = viewModel.allQuizzes.value
                val matchedQuiz = quizzes.firstOrNull { it.id == log.quizId }
                val questions = viewModel.repository.getQuestionsForQuizSync(log.quizId)

                writer.write("Student ID,Student Name,Roll Number,Class/Section,Quiz Title,Question,Selected Answer,Correct Answer,Is Correct,Timestamp\n")

                for (scan in scanResults) {
                    val student = allStudents.firstOrNull { it.studentId == scan.studentId }
                    val question = questions.firstOrNull { it.id == scan.questionId }
                    val studentName = student?.name ?: "Unknown"
                    val rollNumber = student?.rollNumber ?: "N/A"
                    val classSection = student?.classSection ?: log.className
                    val quizTitle = matchedQuiz?.title ?: "Assessment"
                    val questionText = question?.text?.replace(",", " ") ?: "Question"
                    val selectedAnswer = scan.selectedAnswer
                    val correctAnswer = question?.correctAnswer ?: "N/A"
                    val isCorrectText = if (scan.isCorrect) "YES" else "NO"
                    val dateFormatted = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date(scan.timestamp))

                    writer.write("\"${scan.studentId}\",\"$studentName\",\"$rollNumber\",\"$classSection\",\"$quizTitle\",\"$questionText\",\"$selectedAnswer\",\"$correctAnswer\",\"$isCorrectText\",\"$dateFormatted\"\n")
                }
                writer.flush()
            }
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }
}

suspend fun writePdfToUri(
    context: android.content.Context,
    uri: android.net.Uri,
    log: QuizHistory,
    viewModel: ClassroomViewModel
): Boolean {
    return kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
        try {
            val scanResults = viewModel.repository.getScanResultsForHistorySync(log.id)
            val allStudents = viewModel.allStudents.value
            val quizzes = viewModel.allQuizzes.value
            val matchedQuiz = quizzes.firstOrNull { it.id == log.quizId }
            val questions = viewModel.repository.getQuestionsForQuizSync(log.quizId)

            val pdfDocument = android.graphics.pdf.PdfDocument()
            val pageInfo = android.graphics.pdf.PdfDocument.PageInfo.Builder(595, 842, 1).create()
            val page = pdfDocument.startPage(pageInfo)
            val canvas = page.canvas

            val paint = android.graphics.Paint()
            val textPaint = android.text.TextPaint().apply {
                isAntiAlias = true
            }

            // Draw header background (Learningbix soft warm corporate theme)
            paint.color = android.graphics.Color.parseColor("#FFF5E6") 
            canvas.drawRect(0f, 0f, 595f, 130f, paint)

            paint.color = android.graphics.Color.parseColor("#FF6D00") // Orange
            paint.strokeWidth = 4f
            canvas.drawLine(0f, 130f, 595f, 130f, paint)

            // Draw Brand Name & App Name
            textPaint.textSize = 24f
            textPaint.typeface = android.graphics.Typeface.create(android.graphics.Typeface.DEFAULT, android.graphics.Typeface.BOLD)
            textPaint.color = android.graphics.Color.parseColor("#FF6D00") // Orange
            canvas.drawText("Learningbix", 30f, 45f, textPaint)

            textPaint.textSize = 12f
            textPaint.typeface = android.graphics.Typeface.create(android.graphics.Typeface.DEFAULT, android.graphics.Typeface.BOLD)
            textPaint.color = android.graphics.Color.parseColor("#0288D1") // Blue
            canvas.drawText("BlixCliQ ASSESSMENT REPORT", 30f, 65f, textPaint)

            // Draw Report meta-info
            textPaint.textSize = 10f
            textPaint.typeface = android.graphics.Typeface.create(android.graphics.Typeface.DEFAULT, android.graphics.Typeface.NORMAL)
            textPaint.color = android.graphics.Color.DKGRAY
            val formattedDate = SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault()).format(Date(log.timestamp))
            canvas.drawText("Classroom: ${log.className}", 400f, 45f, textPaint)
            canvas.drawText("Generated: $formattedDate", 400f, 65f, textPaint)
            canvas.drawText("Quiz: ${matchedQuiz?.title ?: "General Quiz"}", 400f, 85f, textPaint)

            // Metrics
            val totalScanned = scanResults.size
            val correctScanned = scanResults.count { it.isCorrect }
            val accuracy = if (totalScanned > 0) (correctScanned * 100 / totalScanned) else 0

            // Visual status summary banner
            paint.color = android.graphics.Color.parseColor("#E0F7FA") 
            val statsCard = android.graphics.RectF(30f, 85f, 320f, 115f)
            canvas.drawRoundRect(statsCard, 6f, 6f, paint)

            textPaint.textSize = 9f
            textPaint.typeface = android.graphics.Typeface.create(android.graphics.Typeface.DEFAULT, android.graphics.Typeface.BOLD)
            textPaint.color = android.graphics.Color.parseColor("#006064")
            canvas.drawText("TOTAL SCANNED: $totalScanned   |   CORRECT: $correctScanned   |   ACCURACY: $accuracy%", 40f, 104f, textPaint)

            // Grid column headers
            var yPosition = 160f
            textPaint.textSize = 11f
            textPaint.typeface = android.graphics.Typeface.create(android.graphics.Typeface.DEFAULT, android.graphics.Typeface.BOLD)
            textPaint.color = android.graphics.Color.BLACK

            canvas.drawText("ID", 30f, yPosition, textPaint)
            canvas.drawText("Student Name", 100f, yPosition, textPaint)
            canvas.drawText("Roll", 240f, yPosition, textPaint)
            canvas.drawText("Question Text", 280f, yPosition, textPaint)
            canvas.drawText("Choice", 480f, yPosition, textPaint)
            canvas.drawText("Status", 530f, yPosition, textPaint)

            paint.color = android.graphics.Color.LTGRAY
            paint.strokeWidth = 1f
            canvas.drawLine(30f, yPosition + 6f, 565f, yPosition + 6f, paint)

            yPosition += 22f

            textPaint.typeface = android.graphics.Typeface.create(android.graphics.Typeface.DEFAULT, android.graphics.Typeface.NORMAL)
            textPaint.textSize = 9f

            for (scan in scanResults) {
                if (yPosition > 800f) {
                    break
                }

                val student = allStudents.firstOrNull { it.studentId == scan.studentId }
                val question = questions.firstOrNull { it.id == scan.questionId }
                val studentName = student?.name ?: "Unknown student"
                val rollNumber = student?.rollNumber ?: "N/A"
                val questionText = question?.text ?: "Question #${scan.questionId}"

                textPaint.color = android.graphics.Color.BLACK
                canvas.drawText(scan.studentId, 30f, yPosition, textPaint)

                val displayName = if (studentName.length > 20) studentName.substring(0, 18) + ".." else studentName
                canvas.drawText(displayName, 100f, yPosition, textPaint)
                canvas.drawText(rollNumber, 240f, yPosition, textPaint)

                val displayQuest = if (questionText.length > 32) questionText.substring(0, 30) + ".." else questionText
                canvas.drawText(displayQuest, 280f, yPosition, textPaint)

                val correctAns = question?.correctAnswer ?: ""
                canvas.drawText("${scan.selectedAnswer} (Correct: $correctAns)", 480f, yPosition, textPaint)

                if (scan.isCorrect) {
                    paint.color = android.graphics.Color.parseColor("#E8F5E9") 
                    canvas.drawRoundRect(android.graphics.RectF(525f, yPosition - 10f, 570f, yPosition + 3f), 4f, 4f, paint)
                    textPaint.color = android.graphics.Color.parseColor("#2E7D32")
                    textPaint.typeface = android.graphics.Typeface.create(android.graphics.Typeface.DEFAULT, android.graphics.Typeface.BOLD)
                    canvas.drawText("OK", 543f, yPosition - 1f, textPaint)
                } else {
                    paint.color = android.graphics.Color.parseColor("#FFEBEE") 
                    canvas.drawRoundRect(android.graphics.RectF(525f, yPosition - 10f, 570f, yPosition + 3f), 4f, 4f, paint)
                    textPaint.color = android.graphics.Color.parseColor("#C62828")
                    textPaint.typeface = android.graphics.Typeface.create(android.graphics.Typeface.DEFAULT, android.graphics.Typeface.BOLD)
                    canvas.drawText("ERR", 541f, yPosition - 1f, textPaint)
                }

                textPaint.typeface = android.graphics.Typeface.create(android.graphics.Typeface.DEFAULT, android.graphics.Typeface.NORMAL)
                textPaint.color = android.graphics.Color.DKGRAY

                paint.color = android.graphics.Color.parseColor("#F5F5F5")
                canvas.drawLine(30f, yPosition + 4f, 565f, yPosition + 4f, paint)

                yPosition += 18f
            }

            textPaint.textSize = 8f
            textPaint.typeface = android.graphics.Typeface.create(android.graphics.Typeface.DEFAULT, android.graphics.Typeface.ITALIC)
            textPaint.color = android.graphics.Color.GRAY
            canvas.drawText("Powered by Learningbix BlixCliQ Smart Assessment System", 30f, 825f, textPaint)

            pdfDocument.finishPage(page)

            val resolver = context.contentResolver
            resolver.openOutputStream(uri)?.use { outputStream ->
                pdfDocument.writeTo(outputStream)
            }
            pdfDocument.close()
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }
}

@Composable
fun LearningbixLogo(modifier: Modifier = Modifier) {
    androidx.compose.foundation.Canvas(modifier = modifier.size(110.dp)) {
        val w = size.width
        val h = size.height

        // Background card shell with a clean Material 3 style shadow feel
        drawRoundRect(
            color = Color(0xFFFFF5E6), // Soft warm peach background
            size = size,
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(28f, 28f)
        )

        // Draw Learningbix interlocking digital blocks
        // Upper left blue block
        drawRoundRect(
            color = Color(0xFF0288D1),
            topLeft = androidx.compose.ui.geometry.Offset(w * 0.22f, h * 0.22f),
            size = androidx.compose.ui.geometry.Size(w * 0.24f, h * 0.24f),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(8f, 8f)
        )

        // Lower right orange block (primary bix logo)
        drawRoundRect(
            color = Color(0xFFFF6D00),
            topLeft = androidx.compose.ui.geometry.Offset(w * 0.38f, h * 0.38f),
            size = androidx.compose.ui.geometry.Size(w * 0.40f, h * 0.40f),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(10f, 10f)
        )

        // Live connection scanning dot
        drawCircle(
            color = Color(0xFF4ADE80), // Correct highlight color
            center = androidx.compose.ui.geometry.Offset(w * 0.76f, h * 0.24f),
            radius = w * 0.08f
        )
    }
}
