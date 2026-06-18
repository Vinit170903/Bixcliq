package com.example.ui.screens

import android.Manifest
import android.graphics.Point
import androidx.camera.core.CameraSelector
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.QrCodeScanner
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.example.data.Student
import com.example.data.Question
import com.example.ui.ClassroomViewModel
import com.example.utils.CardAnswer
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import com.google.mlkit.vision.barcode.BarcodeScannerOptions
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage
import java.util.concurrent.Executors

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun LiveScannerScreen(
    viewModel: ClassroomViewModel,
    onNavigateBack: () -> Unit,
    onNavigateToResults: () -> Unit
) {
    val cameraPermissionState = rememberPermissionState(Manifest.permission.CAMERA)
    val students by viewModel.allStudents.collectAsState()
    val rawScans by viewModel.liveScanResults.collectAsState()
    val activeQuiz by viewModel.selectedQuiz.collectAsState()
    val questions by viewModel.quizQuestions.collectAsState()
    val activeQIndex by viewModel.selectedQuestionIndex.collectAsState()
    val classSections by viewModel.allClassSections.collectAsState()
    val selectedClass by viewModel.selectedScanClass.collectAsState()

    val currentQuestion = questions.getOrNull(activeQIndex)
    
    // Filter active classroom students
    val relevantStudentsList = remember(students, selectedClass) {
        if (selectedClass == "All Classes") {
            students
        } else {
            students.filter { it.classSection == selectedClass }
        }
    }

    Scaffold(
        topBar = {
            // "Clean Minimalism" Top App Bar structure directly matching the design HTML
            Surface(
                color = MaterialTheme.colorScheme.background,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .statusBarsPadding()
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        IconButton(
                            onClick = onNavigateBack,
                            modifier = Modifier
                                .size(40.dp)
                                .background(MaterialTheme.colorScheme.surfaceVariant, shape = CircleShape)
                        ) {
                            Icon(
                                imageVector = Icons.Default.ArrowBack,
                                contentDescription = "Back",
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        }

                        Column {
                            Text(
                                text = "SmartQR Scanner",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "${activeQuiz?.title ?: "Quiz Assessment"} • $selectedClass",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Profile circular badge representing the teacher
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .background(MaterialTheme.colorScheme.primary, shape = CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = viewModel.currentTeacherName.firstOrNull()?.uppercase() ?: "T",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                        }
                    }
                }
            }
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(paddingValues)
        ) {
            if (activeQuiz == null || currentQuestion == null) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Outlined.QrCodeScanner,
                        contentDescription = "No active scanning question",
                        tint = MaterialTheme.colorScheme.outline,
                        modifier = Modifier.size(72.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "No Active Assessment Session",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Please go to 'Quiz Builder' or select an assessment quiz from the main Dashboard before starting the camera stream.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                    Button(
                        onClick = onNavigateBack,
                        modifier = Modifier.testTag("back_to_dashboard")
                    ) {
                        Text("Back to Dashboard")
                    }
                }
            } else {
                if (!cameraPermissionState.status.isGranted) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.Camera,
                            contentDescription = "Camera",
                            modifier = Modifier.size(72.dp),
                            tint = MaterialTheme.colorScheme.error
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "Camera Permission Required",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "SmartQR uses the phone camera to perform live, multi-student assessment scans similar to Plickers.",
                            textAlign = TextAlign.Center,
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Spacer(modifier = Modifier.height(24.dp))
                        Button(
                            onClick = { cameraPermissionState.launchPermissionRequest() },
                            modifier = Modifier.testTag("request_camera_perm_btn")
                        ) {
                            Text("Grant Camera Permission")
                        }
                    }
                } else {
                    CameraScannerLayout(
                        viewModel = viewModel,
                        relevantStudents = relevantStudentsList,
                        currentQuestion = currentQuestion,
                        scannedCount = rawScans.size,
                        totalCount = relevantStudentsList.size,
                        selectedClass = selectedClass,
                        classSections = classSections,
                        onSaveAndFinish = {
                            viewModel.saveScanResults(selectedClass)
                            if (activeQIndex < questions.size - 1) {
                                viewModel.nextQuestion()
                                viewModel.clearLiveScan()
                            } else {
                                onNavigateToResults()
                            }
                        }
                    )
                }
            }
        }
    }
}

@OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
@Composable
fun CameraScannerLayout(
    viewModel: ClassroomViewModel,
    relevantStudents: List<Student>,
    currentQuestion: Question,
    scannedCount: Int,
    totalCount: Int,
    selectedClass: String,
    classSections: List<String>,
    onSaveAndFinish: () -> Unit
) {
    val currentQuestionText = currentQuestion.text
    val correctAnswer = currentQuestion.correctAnswer

    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val rawScans by viewModel.liveScanResults.collectAsState()
    var showClassMenu by remember { mutableStateOf(false) }
    var simulatorExpanded by remember { mutableStateOf(false) }

    // Floating mockup bounding-box display state variables mimicking detected student cards
    var lastDetectedText by remember { mutableStateOf<String?>(null) }
    var lastScannedStudentId by remember { mutableStateOf<String?>(null) }
    var activeTags by remember { mutableStateOf<List<ScannedQRTag>>(emptyList()) }

    var offlineBitmap by remember { mutableStateOf<android.graphics.Bitmap?>(null) }
    var processingOffline by remember { mutableStateOf(false) }

    var isFullScreen by remember { mutableStateOf(false) }

    LaunchedEffect(currentQuestion) {
        lastScannedStudentId = null
        lastDetectedText = null
        activeTags = emptyList()
        offlineBitmap = null
    }

    // Helper to load a full-resolution bitmap from URI with smart downsampling to avoid OOM
    fun loadFullResBitmap(uri: android.net.Uri, context: android.content.Context): android.graphics.Bitmap? {
        try {
            // First pass: get image dimensions without loading into memory
            val options = android.graphics.BitmapFactory.Options().apply {
                inJustDecodeBounds = true
            }
            context.contentResolver.openInputStream(uri)?.use { stream ->
                android.graphics.BitmapFactory.decodeStream(stream, null, options)
            }
            val imgWidth = options.outWidth
            val imgHeight = options.outHeight
            if (imgWidth <= 0 || imgHeight <= 0) return null

            // Calculate sample size: keep image max ~2000px on longest side for reliable QR detection
            val maxDimension = 2000
            var sampleSize = 1
            if (imgWidth > maxDimension || imgHeight > maxDimension) {
                val halfWidth = imgWidth / 2
                val halfHeight = imgHeight / 2
                while ((halfWidth / sampleSize) >= maxDimension || (halfHeight / sampleSize) >= maxDimension) {
                    sampleSize *= 2
                }
            }

            // Second pass: load the bitmap with calculated sample size
            val decodeOptions = android.graphics.BitmapFactory.Options().apply {
                inSampleSize = sampleSize
            }
            return context.contentResolver.openInputStream(uri)?.use { stream ->
                android.graphics.BitmapFactory.decodeStream(stream, null, decodeOptions)
            }
        } catch (e: Exception) {
            e.printStackTrace()
            return null
        }
    }

    // Helper to process bitmap using ML Kit barcode scanner (with enableAllPotentialBarcodes for multi-QR)
    val processBitmap = remember(correctAnswer) {
        { bitmap: android.graphics.Bitmap ->
            processingOffline = true
            val image = InputImage.fromBitmap(bitmap, 0)
            val scanner = BarcodeScanning.getClient(
                com.google.mlkit.vision.barcode.BarcodeScannerOptions.Builder()
                    .setBarcodeFormats(com.google.mlkit.vision.barcode.common.Barcode.FORMAT_QR_CODE)
                    .enableAllPotentialBarcodes()
                    .build()
            )
            scanner.process(image)
                .addOnSuccessListener { barcodes ->
                    val detectedOffline = mutableListOf<DetectedBarcodeInfo>()
                    for (barcode in barcodes) {
                        val rawValue = barcode.rawValue ?: continue
                        val rect = barcode.boundingBox ?: continue
                        var studentId = ""
                        var answer = ""
                        try {
                            // Parse QR JSON payload (same as SmartQRAnalyzer)
                            val json = org.json.JSONObject(rawValue)
                            studentId = json.optString("student_id").ifEmpty { json.optString("studentId") }
                            answer = json.optString("answer").uppercase().trim()
                        } catch (e: Exception) {
                            // Non-JSON QR code scanned, parse as plain text (key-value or CSV/pipe)
                            // First try CSV/pipe format
                            if (rawValue.contains(",") || rawValue.contains("|")) {
                                try {
                                    val csv = if (rawValue.contains(",")) rawValue.split(",") else rawValue.split("|")
                                    if (csv.size >= 2) {
                                        studentId = csv[0].trim()
                                        answer = csv[1].trim().uppercase()
                                    }
                                } catch (_: Exception) {}
                            }
                            // If CSV/pipe didn't work, try line-by-line key-value parsing
                            if (studentId.isEmpty() || answer.isEmpty()) {
                                studentId = ""
                                answer = ""
                                val lines = rawValue.lines()
                                for (line in lines) {
                                    val trimmed = line.trim()
                                    val colonIndex = trimmed.indexOf(':')
                                    if (colonIndex != -1) {
                                        val key = trimmed.substring(0, colonIndex).trim().lowercase()
                                        val value = trimmed.substring(colonIndex + 1).trim()
                                        when (key) {
                                            "id", "student_id", "student id", "studentid", "student" -> {
                                                studentId = value
                                            }
                                            "answer", "ans", "selected_answer", "choice" -> {
                                                answer = value.uppercase().trim()
                                            }
                                        }
                                    } else {
                                        // Check space or tab separated entries
                                        val words = trimmed.split(Regex("\\s+"), limit = 2)
                                        if (words.size == 2) {
                                            val first = words[0].lowercase().trimEnd(':')
                                            val second = words[1].trim()
                                            when (first) {
                                                "id", "student_id", "studentid", "student" -> {
                                                    studentId = second
                                                }
                                                "answer", "ans", "choice" -> {
                                                    answer = second.uppercase().trim()
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        if (studentId.isNotEmpty() && answer.isNotEmpty()) {
                            detectedOffline.add(
                                DetectedBarcodeInfo(
                                    studentId = studentId.trim(),
                                    answer = answer.trim(),
                                    rect = rect,
                                    imgWidth = bitmap.width,
                                    imgHeight = bitmap.height,
                                    rotation = 0
                                )
                            )
                        }
                    }

                    val resolvedTags = detectedOffline.map { info ->
                        val rx = info.rect.exactCenterX() / info.imgWidth.toFloat()
                        val ry = info.rect.exactCenterY() / info.imgHeight.toFloat()
                        val isCorrect = info.answer == correctAnswer

                        val determinedAnswer = when (info.answer) {
                            "A" -> CardAnswer.A
                            "B" -> CardAnswer.B
                            "C" -> CardAnswer.C
                            "D" -> CardAnswer.D
                            else -> null
                        }
                        if (determinedAnswer != null) {
                            viewModel.recordScan(info.studentId, determinedAnswer)
                            lastScannedStudentId = info.studentId
                            val studentName = relevantStudents.find { it.studentId == info.studentId }?.name ?: "Student ${info.studentId}"
                            lastDetectedText = "$studentName\nAnswer: ${info.answer}"
                        }

                        ScannedQRTag(
                            studentId = info.studentId,
                            answer = info.answer,
                            relativeX = rx,
                            relativeY = ry,
                            isCorrect = isCorrect
                        )
                    }
                    activeTags = resolvedTags
                    processingOffline = false
                }
                .addOnFailureListener {
                    processingOffline = false
                }
        }
    }

    // Create a temp file URI for full-resolution photo capture
    var capturePhotoUri by remember { mutableStateOf<android.net.Uri?>(null) }

    fun createCaptureUri(): android.net.Uri {
        val capturesDir = java.io.File(context.cacheDir, "qr_captures")
        if (!capturesDir.exists()) capturesDir.mkdirs()
        val tempFile = java.io.File.createTempFile("qr_capture_", ".jpg", capturesDir)
        return androidx.core.content.FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            tempFile
        )
    }

    // Full-resolution photo capture using TakePicture() instead of TakePicturePreview()
    val launcherTakePicture = androidx.activity.compose.rememberLauncherForActivityResult(
        contract = androidx.activity.result.contract.ActivityResultContracts.TakePicture()
    ) { success ->
        if (success && capturePhotoUri != null) {
            val bitmap = loadFullResBitmap(capturePhotoUri!!, context)
            if (bitmap != null) {
                offlineBitmap = bitmap
                processBitmap(bitmap)
            }
        }
    }

    val launcherImportImage = androidx.activity.compose.rememberLauncherForActivityResult(
        contract = androidx.activity.result.contract.ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            try {
                val bitmap = loadFullResBitmap(uri, context)
                if (bitmap != null) {
                    offlineBitmap = bitmap
                    processBitmap(bitmap)
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    // Pulsing animation for green toast indicator dot
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val alphaAnim by infiniteTransition.animateFloat(
        initialValue = 0.4f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "alpha"
    )

    // Calculate dynamic correct scans based on requirements
    val correctResponses = remember(rawScans, correctAnswer) {
        rawScans.count { (_, ans) -> ans.name == correctAnswer }
    }
    val incorrectResponses = remember(rawScans, correctResponses) {
        rawScans.size - correctResponses
    }
    val pendingScans = remember(rawScans, relevantStudents) {
        (relevantStudents.size - rawScans.size).coerceAtLeast(0)
    }
    val accuracyPercentage = remember(rawScans.size, correctResponses) {
        if (rawScans.isNotEmpty()) (correctResponses * 100) / rawScans.size else 0
    }

    // Active questions and index for navigation on scanner screen
    val questions by viewModel.quizQuestions.collectAsState()
    val activeQIndex by viewModel.selectedQuestionIndex.collectAsState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        if (isFullScreen) {
            // FULL SCREEN VIEWPORT OVERLAY
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black)
            ) {
                if (offlineBitmap != null) {
                    androidx.compose.foundation.Image(
                        bitmap = offlineBitmap!!.asImageBitmap(),
                        contentDescription = "Static uploaded scanned image preview",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = androidx.compose.ui.layout.ContentScale.Fit
                    )
                } else {
                    AndroidView(
                        factory = { ctx ->
                            val previewView = PreviewView(ctx).apply {
                                scaleType = PreviewView.ScaleType.FILL_CENTER
                            }
                            val cameraProviderFuture = ProcessCameraProvider.getInstance(ctx)
                            cameraProviderFuture.addListener({
                                val cameraProvider = cameraProviderFuture.get()
                                val preview = Preview.Builder().build().apply {
                                    setSurfaceProvider(previewView.surfaceProvider)
                                }

                                val imageAnalyzer = ImageAnalysis.Builder()
                                    .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                                    .build()
                                    .also { analysis ->
                                        val cameraExecutor = Executors.newSingleThreadExecutor()
                                        analysis.setAnalyzer(cameraExecutor, SmartQRAnalyzer { detectedList ->
                                            android.os.Handler(android.os.Looper.getMainLooper()).post {
                                                val resolvedTags = detectedList.map { info ->
                                                    val imgW = info.imgWidth.toFloat()
                                                    val imgH = info.imgHeight.toFloat()
                                                    val rect = info.rect
                                                    val rot = info.rotation

                                                    val rx: Float
                                                    val ry: Float

                                                    if (rot == 90 || rot == 270) {
                                                        rx = rect.exactCenterX() / imgH
                                                        ry = rect.exactCenterY() / imgW
                                                    } else {
                                                        rx = 1f - (rect.exactCenterX() / imgW)
                                                        ry = rect.exactCenterY() / imgH
                                                    }

                                                    val isCorrect = info.answer == correctAnswer

                                                    val determinedAnswer = when (info.answer) {
                                                        "A" -> CardAnswer.A
                                                        "B" -> CardAnswer.B
                                                        "C" -> CardAnswer.C
                                                        "D" -> CardAnswer.D
                                                        else -> null
                                                    }
                                                    if (determinedAnswer != null) {
                                                        viewModel.recordScan(info.studentId, determinedAnswer)
                                                        lastScannedStudentId = info.studentId
                                                        val student = relevantStudents.find { it.studentId == info.studentId }
                                                        val studentName = student?.name ?: "Student ${info.studentId}"
                                                        lastDetectedText = "$studentName\nAnswer: ${info.answer}"
                                                    }

                                                    ScannedQRTag(
                                                        studentId = info.studentId,
                                                        answer = info.answer,
                                                        relativeX = rx,
                                                        relativeY = ry,
                                                        isCorrect = isCorrect
                                                    )
                                                }
                                                activeTags = resolvedTags
                                            }
                                        })
                                    }

                                val cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA
                                try {
                                    cameraProvider.unbindAll()
                                    cameraProvider.bindToLifecycle(
                                        lifecycleOwner,
                                        cameraSelector,
                                        preview,
                                        imageAnalyzer
                                    )
                                } catch (exc: Exception) {
                                    // Camera binding failed
                                }
                            }, ContextCompat.getMainExecutor(ctx))
                            previewView
                        },
                        modifier = Modifier.fillMaxSize()
                    )
                }

                // Coordinate-accurate AR Tags overlay
                BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                    val viewW = maxWidth
                    val viewH = maxHeight
                    activeTags.forEach { tag ->
                        val posX = tag.relativeX * viewW.value
                        val posY = tag.relativeY * viewH.value

                        val studentName = relevantStudents.find { it.studentId == tag.studentId }?.name ?: "Student ${tag.studentId}"

                        Box(
                            modifier = Modifier
                                .offset(
                                    x = (posX.dp - 65.dp).coerceAtLeast(8.dp).coerceAtMost(viewW - 138.dp),
                                    y = (posY.dp - 24.dp).coerceAtLeast(8.dp).coerceAtMost(viewH - 48.dp)
                                )
                                .background(
                                    color = Color.Black.copy(alpha = 0.85f),
                                    shape = RoundedCornerShape(8.dp)
                                )
                                .border(
                                    width = 1.dp,
                                    color = if (tag.isCorrect) Color(0xFF4ADE80) else Color(0xFFF87171),
                                    shape = RoundedCornerShape(8.dp)
                                )
                                .padding(horizontal = 8.dp, vertical = 6.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(if (tag.isCorrect) Color(0xFF4ADE80) else Color(0xFFF87171))
                                )
                                Column {
                                    Text(
                                        text = studentName,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "Option: ${tag.answer}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (tag.isCorrect) Color(0xFF86EFAC) else Color(0xFFFECACA),
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 10.sp
                                    )
                                }
                            }
                        }
                    }
                }

                // Singular toast feedback overlay
                if (lastScannedStudentId != null && activeTags.isEmpty()) {
                    val matchedName = relevantStudents.find { it.studentId == lastScannedStudentId!! }?.name ?: "Student $lastScannedStudentId"
                    Box(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .size(width = 190.dp, height = 120.dp)
                            .background(Color.Black.copy(alpha = 0.85f), shape = RoundedCornerShape(12.dp))
                            .border(width = 1.5.dp, color = Color(0xFFB6FFB6), shape = RoundedCornerShape(12.dp))
                            .padding(12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = Color(0xFF4ADE80),
                                modifier = Modifier.size(28.dp)
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = lastDetectedText ?: "$matchedName scanned successfully!",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }

                // Top transparent controls panel
                Surface(
                    color = Color.Black.copy(alpha = 0.5f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.TopCenter)
                ) {
                    Row(
                        modifier = Modifier
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                            .fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        // Removed old minimize button from top bar, moving to bottom right
                        Spacer(modifier = Modifier.width(36.dp))

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.weight(1f).padding(horizontal = 8.dp)
                        ) {
                            Text(
                                text = "Q${activeQIndex + 1}/${questions.size}: $currentQuestionText",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Box(
                            modifier = Modifier
                                .background(Color(0xFFFF6D00), shape = RoundedCornerShape(8.dp))
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "Correct: $correctAnswer",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                }

                // Bottom overlay action panel
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.Black.copy(alpha = 0.75f)),
                    shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "Active Class Scanned: $scannedCount / $totalCount students",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color.White
                                )
                                Text(
                                    text = "Accurate Responses: $correctResponses | Incorrect: $incorrectResponses",
                                    fontSize = 11.sp,
                                    color = Color.LightGray
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .background(Color(0xFF4CAF50), shape = RoundedCornerShape(12.dp))
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = "Accuracy: $accuracyPercentage%",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = {
                                    viewModel.clearLiveScan()
                                    activeTags = emptyList()
                                    lastScannedStudentId = null
                                    offlineBitmap = null
                                },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0x33FFFFFF)),
                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.4f))
                            ) {
                                Icon(Icons.Default.Refresh, contentDescription = "Reset", tint = Color.White)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Reset", color = Color.White, fontWeight = FontWeight.Bold)
                            }

                            Button(
                                onClick = onSaveAndFinish,
                                modifier = Modifier.weight(1.5f),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF6D00))
                            ) {
                                Icon(Icons.Default.Save, contentDescription = "Save", tint = Color.White)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Save Question Results", color = Color.White, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                // Full Screen Exit Button Overlay (Bottom Right like YouTube)
                IconButton(
                    onClick = { isFullScreen = false },
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(bottom = 140.dp, end = 16.dp) // Placed above the bottom card
                        .background(Color.Black.copy(alpha = 0.6f), shape = CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.Default.FullscreenExit,
                        contentDescription = "Minimize Screen",
                        tint = Color.White
                    )
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
                    .padding(12.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
        // Dropdown AND Nav buttons Section Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier
                    .background(MaterialTheme.colorScheme.surfaceVariant, shape = RoundedCornerShape(12.dp))
                    .clickable { showClassMenu = true }
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Class,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "$selectedClass",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Icon(
                    imageVector = Icons.Default.ArrowDropDown,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(16.dp)
                )
            }

            // Question Navigator Buttons right inside Scanner UI
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = { viewModel.prevQuestion() },
                    enabled = activeQIndex > 0,
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.ArrowLeft,
                        contentDescription = "Previous Question",
                        tint = if (activeQIndex > 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                    )
                }
                Text(
                    text = "Q${activeQIndex + 1}/${questions.size}",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                IconButton(
                    onClick = { viewModel.nextQuestion() },
                    enabled = activeQIndex < questions.size - 1,
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.ArrowRight,
                        contentDescription = "Next Question",
                        tint = if (activeQIndex < questions.size - 1) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                    )
                }
            }

            DropdownMenu(
                expanded = showClassMenu,
                onDismissRequest = { showClassMenu = false }
            ) {
                DropdownMenuItem(
                    text = { Text("All Classes") },
                    onClick = {
                        viewModel.setScanClass("All Classes")
                        showClassMenu = false
                    }
                )
                classSections.forEach { section ->
                    DropdownMenuItem(
                        text = { Text(section) },
                        onClick = {
                            viewModel.setScanClass(section)
                            showClassMenu = false
                        }
                    )
                }
            }
        }

        // Active Question Detail Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "QUESTION ${activeQIndex + 1} ASSESSMENT",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Box(
                        modifier = Modifier
                            .background(MaterialTheme.colorScheme.secondaryContainer, shape = CircleShape)
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "Correct: $correctAnswer",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = currentQuestionText,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
                
                // Detailed Options display with correct/incorrect labelling for teacher's reference
                Spacer(modifier = Modifier.height(10.dp))
                Column(
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    val opts = listOf(
                        Triple("A", currentQuestion.optionA, correctAnswer == "A"),
                        Triple("B", currentQuestion.optionB, correctAnswer == "B"),
                        Triple("C", currentQuestion.optionC, correctAnswer == "C"),
                        Triple("D", currentQuestion.optionD, correctAnswer == "D")
                    )

                    opts.forEach { (label, optionText, isCorrect) ->
                        if (label == "A" || label == "B" || optionText.isNotBlank()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(
                                        color = if (isCorrect) Color(0xFFE8F5E9) else Color(0xFFFBFBFB),
                                        shape = RoundedCornerShape(8.dp)
                                    )
                                    .border(
                                        width = 1.dp,
                                        color = if (isCorrect) Color(0xFF4CAF50) else Color(0xFFEEEEEE),
                                        shape = RoundedCornerShape(8.dp)
                                    )
                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    modifier = Modifier.weight(1f),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(20.dp)
                                            .background(
                                                color = if (isCorrect) Color(0xFF2E7D32) else Color(0xFF757575),
                                                shape = CircleShape
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = label,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White,
                                            fontSize = 9.sp
                                        )
                                    }
                                    Text(
                                        text = optionText.ifBlank { "—" },
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = if (isCorrect) FontWeight.Bold else FontWeight.Normal,
                                        color = if (isCorrect) Color(0xFF1B5E20) else Color(0xFF424242)
                                    )
                                }
                                if (isCorrect) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Check,
                                            contentDescription = "Correct Answer",
                                            tint = Color(0xFF2E7D32),
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Text(
                                            text = "Correct Option",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color(0xFF2E7D32),
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 10.sp
                                        )
                                    }
                                } else {
                                    Text(
                                        text = "Wrong",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color(0xFFBBBBBB),
                                        fontSize = 10.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // PHOTO / OFFLINE ASSESSMENT CONTROLS (Interactive child-friendly bar)
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF8E1)),
            border = BorderStroke(2.dp, Color(0xFFFFD54F)),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = "📸 Scanning Mode Selector (Tap below to test static cards / click photo)",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFE65100)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            val uri = createCaptureUri()
                            capturePhotoUri = uri
                            launcherTakePicture.launch(uri)
                        },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50)),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.Camera, contentDescription = "Take snapshot photo", modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Click Photo", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }

                    Button(
                        onClick = { launcherImportImage.launch("image/*") },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0288D1)),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.FileUpload, contentDescription = "Upload from gallery", modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Import Image", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }

                    if (offlineBitmap != null) {
                        Button(
                            onClick = {
                                offlineBitmap = null
                                activeTags = emptyList()
                            },
                            modifier = Modifier.weight(0.9f),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE53935)),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Default.Videocam, contentDescription = "Resume stream", modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Live Cam", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // HIGH POLISH CAMERA VIEWPORT BOX (Rounded 2xl with outline, fixed compact height)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(220.dp)
                .clip(RoundedCornerShape(24.dp))
                .border(3.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(24.dp))
                .background(Color(0xFF1C1B1F))
        ) {
            if (offlineBitmap != null) {
                androidx.compose.foundation.Image(
                    bitmap = offlineBitmap!!.asImageBitmap(),
                    contentDescription = "Static uploaded scanned image preview",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = androidx.compose.ui.layout.ContentScale.Fit
                )
                // Cute child friendly feedback badge
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(10.dp)
                        .background(Color(0xFF4CAF50), shape = RoundedCornerShape(12.dp))
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "Static Image Active 🤩",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
            } else {
                AndroidView(
                    factory = { ctx ->
                        val previewView = PreviewView(ctx).apply {
                            scaleType = PreviewView.ScaleType.FILL_CENTER
                        }
                        val cameraProviderFuture = ProcessCameraProvider.getInstance(ctx)
                        cameraProviderFuture.addListener({
                            val cameraProvider = cameraProviderFuture.get()
                            val preview = Preview.Builder().build().apply {
                                setSurfaceProvider(previewView.surfaceProvider)
                            }

                            val imageAnalyzer = ImageAnalysis.Builder()
                                .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                                .build()
                                .also { analysis ->
                                    val cameraExecutor = Executors.newSingleThreadExecutor()
                                    analysis.setAnalyzer(cameraExecutor, SmartQRAnalyzer { detectedList ->
                                        android.os.Handler(android.os.Looper.getMainLooper()).post {
                                            val resolvedTags = detectedList.map { info ->
                                                val imgW = info.imgWidth.toFloat()
                                                val imgH = info.imgHeight.toFloat()
                                                val rect = info.rect
                                                val rot = info.rotation

                                                val rx: Float
                                                val ry: Float

                                                // Fixed inversion: When block moves right, the physical coordinate on the portrait sensor
                                                // mapped coordinate needs a straightforward rx mapping instead of mirroring.
                                                if (rot == 90 || rot == 270) {
                                                    rx = rect.exactCenterX() / imgH
                                                    ry = rect.exactCenterY() / imgW
                                                } else {
                                                    rx = 1f - (rect.exactCenterX() / imgW)
                                                    ry = rect.exactCenterY() / imgH
                                                }

                                                val isCorrect = info.answer == correctAnswer

                                                val determinedAnswer = when (info.answer) {
                                                    "A" -> CardAnswer.A
                                                    "B" -> CardAnswer.B
                                                    "C" -> CardAnswer.C
                                                    "D" -> CardAnswer.D
                                                    else -> null
                                                }
                                                if (determinedAnswer != null) {
                                                    viewModel.recordScan(info.studentId, determinedAnswer)
                                                    lastScannedStudentId = info.studentId
                                                    val studentName = relevantStudents.find { it.studentId == info.studentId }?.name ?: "Student ${info.studentId}"
                                                    lastDetectedText = "$studentName\nAnswer: ${info.answer}"
                                                }

                                                ScannedQRTag(
                                                    studentId = info.studentId,
                                                    answer = info.answer,
                                                    relativeX = rx,
                                                    relativeY = ry,
                                                    isCorrect = isCorrect
                                                )
                                            }
                                            activeTags = resolvedTags
                                        }
                                    })
                                }

                            val cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA
                            try {
                                cameraProvider.unbindAll()
                                cameraProvider.bindToLifecycle(
                                    lifecycleOwner,
                                    cameraSelector,
                                    preview,
                                    imageAnalyzer
                                )
                            } catch (exc: Exception) {
                                // Camera binding failed
                            }
                        }, ContextCompat.getMainExecutor(ctx))
                        previewView
                    },
                    modifier = Modifier.fillMaxSize()
                )
            }

            // REAL-TIME AR TAG OVERLAYS ATTACHED TO SCREEN COORDINATES OF DETECTED CARDS
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val viewW = maxWidth
                val viewH = maxHeight
                activeTags.forEach { tag ->
                    val posX = tag.relativeX * viewW.value
                    val posY = tag.relativeY * viewH.value

                    Box(
                        modifier = Modifier
                            .offset(
                                x = (posX.dp - 65.dp).coerceAtLeast(8.dp).coerceAtMost(viewW - 138.dp),
                                y = (posY.dp - 24.dp).coerceAtLeast(8.dp).coerceAtMost(viewH - 48.dp)
                            )
                            .background(
                                color = Color.Black.copy(alpha = 0.82f),
                                shape = RoundedCornerShape(8.dp)
                            )
                            .border(
                                width = 1.dp,
                                color = if (tag.isCorrect) Color(0xFF4ADE80) else Color(0xFFF87171),
                                shape = RoundedCornerShape(8.dp)
                            )
                            .padding(horizontal = 8.dp, vertical = 6.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(if (tag.isCorrect) Color(0xFF4ADE80) else Color(0xFFF87171))
                            )
                            val studentName = relevantStudents.find { it.studentId == tag.studentId }?.name ?: "Student ${tag.studentId}"
                            Column {
                                Text(
                                    text = studentName,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "Option: ${tag.answer}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (tag.isCorrect) Color(0xFF86EFAC) else Color(0xFFFECACA),
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 10.sp
                                )
                            }
                        }
                    }
                }
            }

            // OVERLAY BOUNDING BOXES FOR DETECTED STUDENTS (Mimicking scan indicator when single detection is highlighted)
            if (lastScannedStudentId != null && activeTags.isEmpty()) {
                Box(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .size(width = 170.dp, height = 110.dp)
                        .background(Color.Black.copy(alpha = 0.85f), shape = RoundedCornerShape(12.dp))
                        .border(width = 1.5.dp, color = Color(0xFFB6FFB6), shape = RoundedCornerShape(12.dp))
                        .padding(12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = Color(0xFF4ADE80),
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = lastDetectedText ?: "Scan success",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            // Central Camera Scanner Outline frame
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(150.dp)
                    .border(width = 1.dp, color = Color.White.copy(alpha = 0.25f), shape = RoundedCornerShape(16.dp))
            )

            // Live Scan Toast overlay floating at bottom center of Camera Viewport
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 12.dp)
                    .background(Color(0xFF313033), shape = CircleShape)
                    .padding(horizontal = 14.dp, vertical = 6.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .background(Color(0xFF4ADE80).copy(alpha = alphaAnim), shape = CircleShape)
                    )
                    Text(
                        text = "Real-time SmartQR Stream Active",
                        color = Color(0xFFF4EFF4),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            // Full Screen Toggle Action Button Overlay (Bottom Right like YouTube)
            IconButton(
                onClick = { isFullScreen = true },
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(12.dp)
                    .background(Color.Black.copy(alpha = 0.6f), shape = CircleShape)
            ) {
                Icon(
                    imageVector = Icons.Default.Fullscreen,
                    contentDescription = "Maximize Screen",
                    tint = Color.White
                )
            }
        }

        // REAL-TIME ANALYTICS GRID (5 cells)
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Live Session Statistics",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )

                // Stats rows container
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    // Row 1: Total, Scanned, Pending
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        // Total Students
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp)
                                .background(Color.White.copy(alpha = 0.5f), shape = RoundedCornerShape(10.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "$totalCount",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                Text(
                                    text = "TOTAL STUDENTS",
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.75f)
                                )
                            }
                        }

                        // Scanned
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp)
                                .background(Color.White.copy(alpha = 0.5f), shape = RoundedCornerShape(10.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "$scannedCount",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                Text(
                                    text = "SCANNED",
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.75f)
                                )
                            }
                        }

                        // Pending
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp)
                                .background(Color.White.copy(alpha = 0.5f), shape = RoundedCornerShape(10.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "$pendingScans",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                Text(
                                    text = "PENDING",
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.75f)
                                )
                            }
                        }
                    }

                    // Row 2: Correct, Incorrect, Accuracy
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        // Correct Responses
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp)
                                .background(Color(0xFFC7F9CC).copy(alpha = 0.8f), shape = RoundedCornerShape(10.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "$correctResponses",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF0D5F13)
                                )
                                Text(
                                    text = "CORRECT RESPONSES",
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF0D5F13)
                                )
                            }
                        }

                        // Incorrect
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp)
                                .background(Color(0xFFFFD6D5).copy(alpha = 0.8f), shape = RoundedCornerShape(10.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "$incorrectResponses",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF8B0000)
                                )
                                Text(
                                    text = "INCORRECT",
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF8B0000)
                                )
                            }
                        }

                        // Accuracy
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp)
                                .background(Color.White.copy(alpha = 0.5f), shape = RoundedCornerShape(10.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "$accuracyPercentage%",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                Text(
                                    text = "ACCURACY",
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.75f)
                                )
                            }
                        }
                    }
                }

                // Progress Bar
                val progressRatio = if (totalCount > 0) scannedCount.toFloat() / totalCount.toFloat() else 0f
                LinearProgressIndicator(
                    progress = progressRatio,
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = Color.White.copy(alpha = 0.3f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp))
                )
            }
        }

        // REAL-TIME SCANNED RESULTS TABLE (Live feedback scrolling list)
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 180.dp, max = 320.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                // Table title and summary
                Row(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Detected Student Scans",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "${rawScans.size} scanned",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                }

                Divider(color = MaterialTheme.colorScheme.outlineVariant, thickness = 1.dp)

                // Table Header row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .padding(vertical = 8.dp, horizontal = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "StudentID & Name",
                        modifier = Modifier.weight(2.2f),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "Scanned",
                        modifier = Modifier.weight(1.0f),
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "Correct",
                        modifier = Modifier.weight(1.0f),
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "Status",
                        modifier = Modifier.weight(1.3f),
                        textAlign = TextAlign.End,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                if (rawScans.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No active student scans detected yet.\nHold custom student QR cards to camera.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.outline,
                            textAlign = TextAlign.Center
                        )
                    }
                } else {
                    // List of scanned student items
                    val scannedList = remember(rawScans, relevantStudents) {
                        rawScans.map { (studentId, answer) ->
                            val s = relevantStudents.find { it.studentId == studentId }
                            val sName = s?.name ?: ("Student $studentId")
                            val isCorrect = answer.name == correctAnswer
                            Triple(studentId, sName, Pair(answer.name, isCorrect))
                        }
                    }

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        scannedList.forEach { (studentId, studentName, scanData) ->
                            val (scannedAnswer, isCorrect) = scanData
                            val isLastScanned = studentId == lastScannedStudentId

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(
                                        if (isLastScanned) MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.45f)
                                        else Color.Transparent,
                                        shape = RoundedCornerShape(8.dp)
                                    )
                                    .border(
                                        width = if (isLastScanned) 1.dp else 0.dp,
                                        color = if (isLastScanned) MaterialTheme.colorScheme.tertiary else Color.Transparent,
                                        shape = RoundedCornerShape(8.dp)
                                    )
                                    .padding(vertical = 8.dp, horizontal = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // ID and Name
                                Column(modifier = Modifier.weight(2.2f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = studentId,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        if (isLastScanned) {
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Icon(
                                                imageVector = Icons.Default.FlashOn,
                                                contentDescription = "Last Updated",
                                                tint = MaterialTheme.colorScheme.tertiary,
                                                modifier = Modifier.size(12.dp)
                                            )
                                        }
                                    }
                                    Text(
                                        text = studentName,
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }

                                // Scanned Answer
                                Box(
                                    modifier = Modifier.weight(1.0f),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = scannedAnswer,
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }

                                // Correct Answer
                                Box(
                                    modifier = Modifier.weight(1.0f),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = correctAnswer,
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.outline
                                    )
                                }

                                // Status Badge
                                Box(
                                    modifier = Modifier
                                        .weight(1.3f)
                                        .align(Alignment.CenterVertically)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.CenterEnd)
                                            .background(
                                                color = if (isCorrect) Color(0xFFC7F9CC) else Color(0xFFFFD6D5),
                                                shape = RoundedCornerShape(6.dp)
                                            )
                                            .padding(horizontal = 8.dp, vertical = 4.dp)
                                    ) {
                                        Text(
                                            text = if (isCorrect) "Correct" else "Incorrect",
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = if (isCorrect) Color(0xFF0D5F13) else Color(0xFF8B0000)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Action buttons row (Child friendly & colorful BixCliQ design theme)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedButton(
                onClick = {
                    viewModel.clearLiveScan()
                    activeTags = emptyList()
                    lastScannedStudentId = null
                    offlineBitmap = null
                },
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp),
                border = BorderStroke(2.dp, Color(0xFFFFB74D)),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFFF6D00))
            ) {
                Icon(Icons.Default.Refresh, contentDescription = "Reset Scans")
                Spacer(modifier = Modifier.width(6.dp))
                Text("Reset Session", fontWeight = FontWeight.Bold)
            }

            Button(
                onClick = onSaveAndFinish,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .weight(1.2f)
                    .height(48.dp)
                    .testTag("submit_scanned_session_btn"),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF6D00))
            ) {
                Icon(Icons.Default.Save, contentDescription = "Complete Session")
                Spacer(modifier = Modifier.width(6.dp))
                Text("Save Class Results", fontWeight = FontWeight.Bold)
            }
        }
    }
}
}
}

/**
 * ImageAnalyzer executing on frames retrieved in real-time from CameraX thread pool provider
 */
data class DetectedBarcodeInfo(
    val studentId: String,
    val answer: String,
    val rect: android.graphics.Rect,
    val imgWidth: Int,
    val imgHeight: Int,
    val rotation: Int
)

data class ScannedQRTag(
    val studentId: String,
    val answer: String,
    val relativeX: Float,
    val relativeY: Float,
    val isCorrect: Boolean
)

class SmartQRAnalyzer(
    private val onBarcodesDetected: (List<DetectedBarcodeInfo>) -> Unit
) : ImageAnalysis.Analyzer {

    private val barcodeScanner = BarcodeScanning.getClient(
        BarcodeScannerOptions.Builder()
            .setBarcodeFormats(Barcode.FORMAT_QR_CODE)
            .build()
    )

    @ExperimentalGetImage
    override fun analyze(imageProxy: ImageProxy) {
        val mediaImage = imageProxy.image
        if (mediaImage != null) {
            val image = InputImage.fromMediaImage(mediaImage, imageProxy.imageInfo.rotationDegrees)
            barcodeScanner.process(image)
                .addOnSuccessListener { barcodes ->
                    val detectedList = mutableListOf<DetectedBarcodeInfo>()
                    for (barcode in barcodes) {
                        val rawValue = barcode.rawValue ?: continue
                        val rect = barcode.boundingBox ?: continue
                        var studentId = ""
                        var answer = ""
                        try {
                            // Parse QR JSON payload
                            val json = org.json.JSONObject(rawValue)
                            studentId = json.optString("student_id").ifEmpty { json.optString("studentId") }
                            answer = json.optString("answer").uppercase().trim()
                        } catch (e: Exception) {
                            // Non-JSON QR code scanned, parse as plain text (line-by-line key-value paired payload)
                            val lines = rawValue.lines()
                            for (line in lines) {
                                val trimmed = line.trim()
                                val colonIndex = trimmed.indexOf(':')
                                if (colonIndex != -1) {
                                    val key = trimmed.substring(0, colonIndex).trim().lowercase()
                                    val value = trimmed.substring(colonIndex + 1).trim()
                                    when (key) {
                                        "id", "student_id", "student id", "studentid", "student" -> {
                                            studentId = value
                                        }
                                        "answer", "ans", "selected_answer", "choice" -> {
                                            answer = value.uppercase().trim()
                                        }
                                    }
                                } else {
                                    // Check space or tab separated entries if no colons exist (e.g. "ID Block2")
                                    val words = trimmed.split(Regex("\\s+"), limit = 2)
                                    if (words.size == 2) {
                                        val first = words[0].lowercase().trimEnd(':')
                                        val second = words[1].trim()
                                        when (first) {
                                            "id", "student_id", "studentid", "student" -> {
                                                studentId = second
                                            }
                                            "answer", "ans", "choice" -> {
                                                answer = second.uppercase().trim()
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        if (studentId.isNotEmpty() && answer.isNotEmpty()) {
                            detectedList.add(
                                DetectedBarcodeInfo(
                                    studentId = studentId.trim(),
                                    answer = answer.trim(),
                                    rect = rect,
                                    imgWidth = imageProxy.width,
                                    imgHeight = imageProxy.height,
                                    rotation = imageProxy.imageInfo.rotationDegrees
                                )
                            )
                        }
                    }
                    onBarcodesDetected(detectedList)
                }
                .addOnFailureListener {
                    // Fail gracefully
                }
                .addOnCompleteListener {
                    imageProxy.close()
                }
        } else {
            imageProxy.close()
        }
    }
}
