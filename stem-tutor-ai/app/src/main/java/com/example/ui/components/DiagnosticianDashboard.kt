@file:OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
package com.example.ui.components

import android.graphics.BitmapFactory
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.database.EvaluationEntity
import com.example.network.EvaluationParser
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.input.pointer.pointerInput
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import com.example.viewmodel.DrawingStroke
import com.example.viewmodel.EvaluationViewModel
import com.example.viewmodel.StemTemplatesProvider
import com.example.viewmodel.StemTemplate
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DiagnosticianDashboard(
    viewModel: EvaluationViewModel,
    modifier: Modifier = Modifier
) {
    val savedEvaluations by viewModel.savedEvaluations.collectAsState()
    val isEvaluating by viewModel.isEvaluating.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()
    val currentEvaluation by viewModel.currentEvaluation.collectAsState()
    val selectedHistoryEvaluation by viewModel.selectedHistoryEvaluation.collectAsState()

    val studentName by viewModel.studentName.collectAsState()
    val selectedSubject by viewModel.selectedSubject.collectAsState()
    val selectedTopic by viewModel.selectedTopic.collectAsState()
    val questionText by viewModel.questionText.collectAsState()
    val activeDrawingStrokes by viewModel.activeDrawingStrokes.collectAsState()
    val activeTemplateId by viewModel.activeTemplateId.collectAsState()

    var activeTab by remember { mutableStateOf(0) } // 0: Live Lab, 1: Case Files (Logs), 2: Analytics

    var drawColor by remember { mutableStateOf(Color.White) }
    var drawWidth by remember { mutableStateOf(6f) }

    val formattedDate = remember {
        SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault())
    }

    val loggedInUser by viewModel.loggedInUser.collectAsState()

    if (loggedInUser.isBlank()) {
        LoginScreen(
            onLogin = { viewModel.login(it) },
            modifier = modifier
        )
    } else {
        Scaffold(
            modifier = modifier.fillMaxSize(),
            bottomBar = {
                NavigationBar(
                    modifier = Modifier.navigationBarsPadding(),
                    tonalElevation = 8.dp
                ) {
                    NavigationBarItem(
                        selected = activeTab == 0,
                        onClick = { activeTab = 0 },
                        icon = { Icon(Icons.Default.Create, contentDescription = "Active Lab") },
                        label = { Text("Active Lab") }
                    )
                    NavigationBarItem(
                        selected = activeTab == 1,
                        onClick = { activeTab = 1 },
                        icon = { Icon(Icons.Default.List, contentDescription = "Cases History") },
                        label = { Text("Cases Logs") }
                    )
                    NavigationBarItem(
                        selected = activeTab == 2,
                        onClick = { activeTab = 2 },
                        icon = { Icon(Icons.Default.Person, contentDescription = "DataHub Tracker") },
                        label = { Text("DataHub") }
                    )
                }
            }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .background(MaterialTheme.colorScheme.background)
            ) {
                // Branded Application Header
                HeaderPanel(viewModel)

                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))

                Box(modifier = Modifier.weight(1f)) {
                    when (activeTab) {
                        0 -> LiveLabTab(
                            viewModel = viewModel,
                            studentName = studentName,
                            selectedSubject = selectedSubject,
                            selectedTopic = selectedTopic,
                            questionText = questionText,
                            activeDrawingStrokes = activeDrawingStrokes,
                            activeTemplateId = activeTemplateId,
                            isEvaluating = isEvaluating,
                            errorMessage = errorMessage,
                            drawColor = drawColor,
                            onDrawColorChanged = { drawColor = it },
                            drawWidth = drawWidth,
                            onDrawWidthChanged = { drawWidth = it },
                            onSelectedEvaluationDetailsArgs = { activeTab = 1 }
                        )
                        1 -> CaseLogsTab(
                            savedEvaluations = savedEvaluations,
                            selectedEvaluation = selectedHistoryEvaluation,
                            onSelectEvaluation = { viewModel.selectHistoryEvaluation(it) },
                            onDeleteEvaluation = { viewModel.deleteEvaluation(it) },
                            onClearAll = { viewModel.clearAllEvaluations() },
                            formattedDate = formattedDate
                        )
                        2 -> AnalyticsTab(
                            savedEvaluations = savedEvaluations,
                            onBackToLab = { activeTab = 0 }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun HeaderPanel(viewModel: EvaluationViewModel) {
    val userApiKey by viewModel.userApiKey.collectAsStateWithLifecycle()
    val loggedInUser by viewModel.loggedInUser.collectAsStateWithLifecycle()
    var isSettingsExpanded by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.5f))
            .padding(horizontal = 20.dp, vertical = 14.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(20.dp)) // Half of 40 for fully circular icon
                        .background(MaterialTheme.colorScheme.primary),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = "App Logo",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Column {
                    Text(
                        text = "STEM Tutor AI",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground,
                        letterSpacing = (-0.25).sp
                    )
                    Text(
                        text = if (loggedInUser.isNotBlank()) "Welcome back, $loggedInUser!" else "ASSESSMENT ENGINE V4.2",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (loggedInUser.isNotBlank()) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.8.sp
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                // Expandable settings cog
                IconButton(
                    onClick = { isSettingsExpanded = !isSettingsExpanded }
                ) {
                    Icon(
                        imageVector = Icons.Default.Settings,
                        contentDescription = "Configure API Key",
                        tint = if (userApiKey.isNotBlank()) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                    )
                }

                if (loggedInUser.isNotBlank()) {
                    // Sign out action button
                    IconButton(
                        onClick = { viewModel.logout() }
                    ) {
                        Icon(
                            imageVector = Icons.Default.ExitToApp,
                            contentDescription = "Sign Out",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        }

        AnimatedVisibility(
            visible = isSettingsExpanded,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp)
            ) {
                OutlinedTextField(
                    value = userApiKey,
                    onValueChange = { viewModel.saveApiKey(it) },
                    label = { Text("Enter Gemini API Key") },
                    placeholder = { Text("AIzaSy...") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    visualTransformation = PasswordVisualTransformation(),
                    trailingIcon = {
                        Icon(
                            imageVector = Icons.Default.Lock,
                            contentDescription = "Secure Key",
                            tint = if (userApiKey.isNotBlank()) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onBackground.copy(alpha = 0.4f)
                        )
                    }
                )
                Text(
                    text = "Key is saved locally in SharedPreferences and is sent directly to Gemini REST endpoints to resolve requests.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f),
                    modifier = Modifier.padding(top = 4.dp, start = 4.dp)
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LiveLabTab(
    viewModel: EvaluationViewModel,
    studentName: String,
    selectedSubject: String,
    selectedTopic: String,
    questionText: String,
    activeDrawingStrokes: List<DrawingStroke>,
    activeTemplateId: String?,
    isEvaluating: Boolean,
    errorMessage: String?,
    drawColor: Color,
    onDrawColorChanged: (Color) -> Unit,
    drawWidth: Float,
    onDrawWidthChanged: (Float) -> Unit,
    onSelectedEvaluationDetailsArgs: () -> Unit
) {
    var loadingFactText by remember { mutableStateOf("Ready to diagnose solution...") }

    // Educational facts for the beautiful loading overlay
    val loadingFacts = remember {
        listOf(
            "Transcribing handwritten numbers using vector stroke analysis...",
            "Solving limit values analytically of trigonometric Taylor expansion...",
            "Projecting gravitational acceleration down inclinometer angles...",
            "Balancing stoichiometric oxides to conserve atomic count...",
            "Mapping demonstrated skills to targeted pedagogy metrics...",
            "Validating dimensional units of gravity forces (Newtons)...",
            "Synthesizing next-step recommendations and study references..."
        )
    }

    val context = LocalContext.current
    val inputMode by viewModel.inputMode.collectAsStateWithLifecycle()
    val uploadedImageBitmap by viewModel.uploadedImageBitmap.collectAsStateWithLifecycle()

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let {
            try {
                context.contentResolver.openInputStream(it)?.use { stream ->
                    val bitmap = BitmapFactory.decodeStream(stream)
                    if (bitmap != null) {
                        viewModel.setUploadedImage(bitmap)
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    LaunchedEffect(isEvaluating) {
        if (isEvaluating) {
            var i = 0
            while (isEvaluating) {
                loadingFactText = loadingFacts[i % loadingFacts.size]
                kotlinx.coroutines.delay(2000)
                i++
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Student Setup Information Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "1. Session Parameters",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.size(8.dp))

                    OutlinedTextField(
                        value = studentName,
                        onValueChange = { viewModel.onStudentNameChanged(it) },
                        label = { Text("Student Name") },
                        leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.size(12.dp))

                    Text(
                        text = "Subject Category",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
                        modifier = Modifier.padding(bottom = 6.dp)
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("Math", "Physics", "Chemistry").forEach { subject ->
                            val isSelected = selectedSubject == subject
                            val colorScheme = MaterialTheme.colorScheme
                            val color = when (subject) {
                                "Math" -> Color(0xFF0D9488)
                                "Physics" -> Color(0xFF2563EB)
                                else -> Color(0xFFD97706)
                            }
                            FilterChip(
                                selected = isSelected,
                                onClick = { viewModel.onSubjectChanged(subject) },
                                label = { Text(subject) },
                                leadingIcon = if (isSelected) {
                                    { Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
                                } else null,
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = color.copy(alpha = 0.15f),
                                    selectedLabelColor = color,
                                    selectedLeadingIconColor = color
                                ),
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            // Quick Preset Templates Selector
            Text(
                text = "Preset Hands-On Templates",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(top = 4.dp, bottom = 2.dp)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StemTemplatesProvider.templates.forEach { template ->
                    val isSelected = activeTemplateId == template.id
                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .height(95.dp)
                            .clickable { viewModel.onSelectTemplate(template) },
                        border = BorderStroke(
                            width = if (isSelected) 2.dp else 1.dp,
                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                        ),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.05f) else MaterialTheme.colorScheme.surface
                        )
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(8.dp),
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = template.title,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = template.topic,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            // Question Details Input
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "2. Original Problem Assignment",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.size(8.dp))
                    OutlinedTextField(
                        value = questionText,
                        onValueChange = { viewModel.onQuestionChanged(it) },
                        placeholder = { Text("Type the STEM question description here...") },
                        maxLines = 4,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(95.dp)
                    )
                }
            }

            // Interactive Handwriting Input Pad
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "3. Student's Handwriting Input",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "Provide handwritten answers via canvas scribbling or camera upload.",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.size(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = inputMode == "draw",
                            onClick = { viewModel.setInputMode("draw") },
                            label = { Text("Drawing Canvas") },
                            leadingIcon = if (inputMode == "draw") {
                                { Icon(Icons.Default.Check, null, modifier = Modifier.size(16.dp)) }
                            } else null,
                            modifier = Modifier.weight(1f)
                        )
                        FilterChip(
                            selected = inputMode == "upload",
                            onClick = { viewModel.setInputMode("upload") },
                            label = { Text("Upload Solution Photo") },
                            leadingIcon = if (inputMode == "upload") {
                                { Icon(Icons.Default.Check, null, modifier = Modifier.size(16.dp)) }
                            } else null,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.size(10.dp))

                    if (inputMode == "draw") {
                        // Simulated space chalkboard grid layout
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(280.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFF0F172A))
                                .border(1.dp, MaterialTheme.colorScheme.outline)
                        ) {
                            // Graph Gridlines
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val linePaint = Color(0xFF1E293B)
                                val spacing = 35f
                                var cx = 0f
                                while (cx < size.width) {
                                    drawLine(linePaint, start = androidx.compose.ui.geometry.Offset(cx, 0f), end = androidx.compose.ui.geometry.Offset(cx, size.height), strokeWidth = 1f)
                                    cx += spacing
                                }
                                var cy = 0f
                                while (cy < size.height) {
                                    drawLine(linePaint, start = androidx.compose.ui.geometry.Offset(0f, cy), end = androidx.compose.ui.geometry.Offset(size.width, cy), strokeWidth = 1f)
                                    cy += spacing
                                }
                            }

                            ChalkboardCanvas(
                                strokes = activeDrawingStrokes,
                                onStrokeAdded = { viewModel.onDrawingStrokeAdded(it) },
                                currentColor = drawColor,
                                currentWidth = drawWidth,
                                modifier = Modifier.fillMaxSize()
                            )
                        }

                        Spacer(modifier = Modifier.size(8.dp))

                        // Canvas Toolbar Row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            // Chalk Color Selectors
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                listOf(
                                    Color.White to "White",
                                    Color(0xFF14B8A6) to "Teal",
                                    Color(0xFFF59E0B) to "Amber",
                                    Color(0xFFEF4444) to "Red"
                                ).forEach { (color, name) ->
                                    Box(
                                        modifier = Modifier
                                            .size(24.dp)
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(color)
                                            .border(
                                                width = if (drawColor == color) 2.dp else 0.dp,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                            .clickable { onDrawColorChanged(color) }
                                    )
                                }
                            }

                            // Undo and Clear actions
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedButton(
                                    onClick = { viewModel.onDrawingUndo() },
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                    modifier = Modifier.height(34.dp)
                                ) {
                                    Icon(Icons.Default.ArrowBack, contentDescription = "Undo", modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Undo", style = MaterialTheme.typography.labelSmall)
                                }
                                OutlinedButton(
                                    onClick = { viewModel.onDrawingClear() },
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                    modifier = Modifier.height(34.dp)
                                ) {
                                    Icon(Icons.Default.Delete, contentDescription = "Clear", modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Clear", style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }
                    } else {
                        // Image Upload / Preview Block
                        if (uploadedImageBitmap == null) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(280.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
                                    .border(BorderStroke(1.dp, MaterialTheme.colorScheme.outline), RoundedCornerShape(8.dp))
                                    .clickable { imagePickerLauncher.launch("image/*") },
                                contentAlignment = Alignment.Center
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Add,
                                        contentDescription = "Upload Document",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(48.dp)
                                    )
                                    Text(
                                        text = "Tap to upload solution photo",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = "Accepts .jpg, .png, .jpeg",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                                    )
                                }
                            }
                        } else {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(280.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0xFF0F172A))
                                    .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(8.dp))
                            ) {
                                androidx.compose.foundation.Image(
                                    bitmap = uploadedImageBitmap!!.asImageBitmap(),
                                    contentDescription = "Uploaded Solution Preview",
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = androidx.compose.ui.layout.ContentScale.Fit
                                )
                                Row(
                                    modifier = Modifier
                                        .align(Alignment.BottomEnd)
                                        .padding(12.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    FilledTonalButton(
                                        onClick = { imagePickerLauncher.launch("image/*") },
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                        modifier = Modifier.height(34.dp)
                                    ) {
                                        Icon(Icons.Default.Refresh, contentDescription = "Change Image", modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Change", style = MaterialTheme.typography.labelSmall)
                                    }
                                    Button(
                                        onClick = { viewModel.clearUploadedImage() },
                                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                        modifier = Modifier.height(34.dp)
                                    ) {
                                        Icon(Icons.Default.Delete, contentDescription = "Clear Image", modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Remove", style = MaterialTheme.typography.labelSmall)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Run Competency Assessment Action
            Button(
                onClick = { viewModel.evaluateSolution() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(24.dp)
            ) {
                Icon(Icons.Default.PlayArrow, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Evaluate Handwritten Solution",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            if (errorMessage != null) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Warning,
                            contentDescription = "Error icon",
                            tint = MaterialTheme.colorScheme.error
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = errorMessage ?: "",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(40.dp))
        }

        // Overlay Fact Loading view
        if (isEvaluating) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.75f))
                    .clickable(enabled = false) {},
                contentAlignment = Alignment.Center
            ) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth(0.85f)
                        .padding(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        CircularProgressIndicator(
                            color = MaterialTheme.colorScheme.primary,
                            strokeWidth = 4.dp
                        )
                        Spacer(modifier = Modifier.height(20.dp))
                        Text(
                            text = "Analyzing Solution",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = loadingFactText,
                            style = MaterialTheme.typography.bodyMedium,
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CaseLogsTab(
    savedEvaluations: List<EvaluationEntity>,
    selectedEvaluation: EvaluationEntity?,
    onSelectEvaluation: (EvaluationEntity?) -> Unit,
    onDeleteEvaluation: (Int) -> Unit,
    onClearAll: () -> Unit,
    formattedDate: SimpleDateFormat
) {
    if (selectedEvaluation != null) {
        // Detailed Case view
        CaseDetailView(
            evaluation = selectedEvaluation,
            onClose = { onSelectEvaluation(null) },
            onDelete = { onDeleteEvaluation(selectedEvaluation.id) },
            formattedDate = formattedDate
        )
    } else {
        // List of all cases
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Historical Assessment Logs",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                if (savedEvaluations.isNotEmpty()) {
                    TextButton(
                        onClick = onClearAll,
                        colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                    ) {
                        Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Clear All")
                    }
                }
            }
            Spacer(modifier = Modifier.height(10.dp))

            if (savedEvaluations.isEmpty()) {
                Box(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.3f),
                            modifier = Modifier.size(64.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "No assessments logged yet",
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f)
                        )
                        Text(
                            text = "Submit a student solution in the 'Active Lab' to trigger diagnostic evaluations.",
                            style = MaterialTheme.typography.bodySmall,
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.4f),
                            modifier = Modifier.padding(horizontal = 32.dp, vertical = 4.dp)
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(savedEvaluations) { item ->
                        val subjectColor = when (item.subject) {
                            "Math" -> Color(0xFF0D9488)
                            "Physics" -> Color(0xFF2563EB)
                            else -> Color(0xFFD97706)
                        }

                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onSelectEvaluation(item) },
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // Subject avatar
                                Box(
                                    modifier = Modifier
                                        .size(46.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(subjectColor.copy(alpha = 0.15f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = item.subject.take(2).uppercase(),
                                        fontWeight = FontWeight.Bold,
                                        color = subjectColor,
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                }
                                Spacer(modifier = Modifier.width(14.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = item.studentName,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "${item.topic} • ${formattedDate.format(Date(item.timestamp))}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                                    )
                                }
                                Icon(
                                    imageVector = Icons.Default.Info,
                                    contentDescription = "Details",
                                    tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f)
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
fun CaseDetailView(
    evaluation: EvaluationEntity,
    onClose: () -> Unit,
    onDelete: () -> Unit,
    formattedDate: SimpleDateFormat
) {
    val mastered = remember(evaluation) { EvaluationParser.jsonToList(evaluation.masteredSkillsJson) }
    val gaps = remember(evaluation) { EvaluationParser.jsonToList(evaluation.gapSkillsJson) }

    val context = LocalContext.current
    val saveJsonLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        uri?.let {
            try {
                context.contentResolver.openOutputStream(it)?.use { stream ->
                    stream.write(evaluation.rawResponse.toByteArray(Charsets.UTF_8))
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Detail Header toolbar
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onClose,
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(50))
                    .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f))
            ) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = MaterialTheme.colorScheme.primary)
            }
            Text(
                text = "Diagnostic Log Profile",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
            IconButton(
                onClick = onDelete,
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(50))
                    .background(Color(0xFFF2B8B5).copy(alpha = 0.4f))
            ) {
                Icon(Icons.Default.Delete, contentDescription = "Delete Case", tint = Color(0xFFB3261E))
            }
        }

        // Student Metadata Card (Sleek layout)
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = evaluation.studentName.uppercase(),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "${evaluation.subject} • ${evaluation.topic}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                    Text(
                        text = formattedDate.format(Date(evaluation.timestamp)),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)
                    )
                }

                // Styled indicator badge based on subject
                val subjectColor = when (evaluation.subject) {
                    "Math" -> Color(0xFF0D9488)
                    "Physics" -> Color(0xFF2563EB)
                    else -> Color(0xFFD97706)
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(subjectColor.copy(alpha = 0.12f))
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = evaluation.subject,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = subjectColor
                    )
                }
            }
        }

        // Section 1: Problem Breakdown Card (Sleek Tailwind Border Layout)
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "1. PROBLEM BREAKDOWN",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        letterSpacing = 1.sp
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))

                val breakdownText = remember(evaluation.rawResponse) {
                    EvaluationParser.parseMarkdown(evaluation.rawResponse).problemBreakdown
                }
                Text(
                    text = breakdownText,
                    style = MaterialTheme.typography.bodyMedium,
                    lineHeight = 22.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f)
                )
            }
        }

        // Section 2: Student Workflow purple container (#EADDFF -> PrimaryContainer)
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    text = "2. STUDENT WORKFLOW",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    letterSpacing = 1.sp
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = evaluation.workflowSummary,
                    style = MaterialTheme.typography.bodyMedium,
                    lineHeight = 22.sp,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                )
            }
        }

        // Section 3 & 4: Equal-width Grid (Mastered on left, Gaps on right)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Mastered Column
            Card(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 180.dp),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.background.copy(alpha = 0.6f)),
                border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.15f))
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = null,
                            tint = Color(0xFF10B981),
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "3. MASTERED",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                            letterSpacing = 0.5.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    if (mastered.isEmpty()) {
                        Text(
                            text = "No fully mastered micro-skills parsed.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                        )
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            mastered.forEach { skill ->
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.15f))
                                ) {
                                    Text(
                                        text = skill,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f),
                                        modifier = Modifier.padding(10.dp),
                                        lineHeight = 14.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Gaps Column
            Card(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 180.dp),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.background.copy(alpha = 0.6f)),
                border = BorderStroke(1.5.dp, Color(0xFFB3261E).copy(alpha = 0.15f))
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Warning,
                            contentDescription = null,
                            tint = Color(0xFFB3261E),
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "4. GAPS",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                            letterSpacing = 0.5.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    if (gaps.isEmpty()) {
                        Text(
                            text = "No gaps detected. Excellent work!",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                        )
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            gaps.forEach { gap ->
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.15f))
                                ) {
                                    Text(
                                        text = gap,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f),
                                        modifier = Modifier.padding(10.dp),
                                        lineHeight = 14.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Section 5: Next Step Recommendation Card (Brilliant Purple Solid Card)
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Row(
                modifier = Modifier.padding(20.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // trending up style circle
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color.White.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = "Trending Recommendation",
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "5. NEXT STEP",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color.White.copy(alpha = 0.7f),
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = evaluation.nextStepRecommendation,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium,
                        lineHeight = 20.sp,
                        color = Color.White
                    )
                }
            }
        }

        // Section 6: Raw JSON Download Button
        Button(
            onClick = {
                val sanitizedName = evaluation.studentName.replace(Regex("[^a-zA-Z0-9]"), "_").lowercase()
                val filename = "evaluation_${sanitizedName}_${evaluation.id}.json"
                saveJsonLauncher.launch(filename)
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
            shape = RoundedCornerShape(24.dp)
        ) {
            Icon(imageVector = Icons.Default.Share, contentDescription = "Download")
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Download Evaluation (JSON)",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(40.dp))
    }
}

@Composable
fun CardSection(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accentColor: Color,
    content: @Composable () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            content()
        }
    }
}

@com.squareup.moshi.JsonClass(generateAdapter = true)
data class MockSkill(
    val topic: String,
    val status: String
)

@com.squareup.moshi.JsonClass(generateAdapter = true)
data class MockAssessment(
    val assessment_id: String,
    val date: String,
    val type: String,
    val skills: List<MockSkill>
)

object DataHubMockProvider {
    private val moshi = Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build()
    private val listType = Types.newParameterizedType(List::class.java, MockAssessment::class.java)
    private val adapter = moshi.adapter<List<MockAssessment>>(listType)

    const val mockRawJson = """
[
  {
    "assessment_id": "quiz_1",
    "date": "2026-02-15",
    "type": "Quiz 1",
    "skills": [
      { "topic": "Vector Resolution", "status": "Not Mastered" },
      { "topic": "Applying Newton's 2nd Law", "status": "Not Mastered" },
      { "topic": "1D Kinematics", "status": "Mastered" }
    ]
  },
  {
    "assessment_id": "midterm_1",
    "date": "2026-03-15",
    "type": "Midterm",
    "skills": [
      { "topic": "Vector Resolution", "status": "Mastered" },
      { "topic": "Applying Newton's 2nd Law", "status": "Mastered" },
      { "topic": "Rotational Kinematics", "status": "Not Mastered" },
      { "topic": "Gravitational Potential Energy", "status": "Not Mastered" }
    ]
  },
  {
    "assessment_id": "quiz_3",
    "date": "2026-04-02",
    "type": "Quiz 3",
    "skills": [
      { "topic": "Rotational Kinematics", "status": "Mastered" },
      { "topic": "Gravitational Potential Energy", "status": "Mastered" },
      { "topic": "Lagrangian Dynamics", "status": "Not Mastered" }
    ]
  }
]
    """

    fun getAssessments(): List<MockAssessment> {
        return try {
            adapter.fromJson(mockRawJson) ?: emptyList()
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }
}

@Composable
fun AnalyticsTab(
    savedEvaluations: List<EvaluationEntity>,
    onBackToLab: () -> Unit
) {
    var subTab by remember { mutableStateOf("progress") } // "progress" or "class"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "DataHub Diagnostics",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "Student Progress Track & Domain Indexing",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f)
                )
            }

            // Sub-navigation segmented pills for mobile or wide-screen layouts
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.4f))
                    .padding(4.dp)
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (subTab == "progress") MaterialTheme.colorScheme.primary else Color.Transparent)
                        .clickable { subTab = "progress" }
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                ) {
                    Text(
                        text = "Progress",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (subTab == "progress") MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (subTab == "class") MaterialTheme.colorScheme.primary else Color.Transparent)
                        .clickable { subTab = "class" }
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                ) {
                    Text(
                        text = "Class Hub",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (subTab == "class") MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(2.dp))

        if (subTab == "class") {
            ClassAnalyticsContent(savedEvaluations, onBackToLab)
        } else {
            StudentProgressContent()
        }
    }
}

@Composable
fun StudentProgressContent() {
    val assessments = remember { DataHubMockProvider.getAssessments() }
    var selectedAssessmentId by remember { mutableStateOf<String?>("midterm_1") }

    val selectedAssessment = remember(selectedAssessmentId, assessments) {
        assessments.find { it.assessment_id == selectedAssessmentId } ?: assessments.firstOrNull()
    }

    // Strengths & Weaknesses (Aggregate the latest status of each distinct skill)
    val latestSkillsState = remember(assessments) {
        val skillMap = mutableMapOf<String, String>()
        assessments.forEach { ass ->
            ass.skills.forEach { sk ->
                skillMap[sk.topic] = sk.status
            }
        }
        skillMap.toList()
    }

    Column(
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        // Timeline curve visualization card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                Text(
                    text = "Progress Over Time Visualization",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Tap slices on the curve or list nodes to update reports.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Custom Line Chart Canvas
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(160.dp)
                ) {
                    Canvas(
                        modifier = Modifier
                            .fillMaxSize()
                            .pointerInput(assessments) {
                                detectTapGestures { offset ->
                                    val w = size.width
                                    val x0 = w * 0.15f
                                    val x1 = w * 0.50f
                                    val x2 = w * 0.85f

                                    val idx = when {
                                        Math.abs(offset.x - x0) < Math.abs(offset.x - x1) &&
                                        Math.abs(offset.x - x0) < Math.abs(offset.x - x2) -> 0
                                        Math.abs(offset.x - x1) < Math.abs(offset.x - x2) -> 1
                                        else -> 2
                                    }
                                    if (idx < assessments.size) {
                                        selectedAssessmentId = assessments[idx].assessment_id
                                    }
                                }
                            }
                    ) {
                        val w = size.width
                        val h = size.height

                        val x0 = w * 0.15f
                        val x1 = w * 0.50f
                        val x2 = w * 0.85f
                        val xs = listOf(x0, x1, x2)

                        val maxVal = 4f
                        val yOffset = h * 0.15f
                        val usableH = h * 0.70f

                        fun mapY(cnt: Int): Float {
                            return yOffset + usableH * (1f - cnt.toFloat() / maxVal)
                        }

                        // Draw background horizontal grid guides
                        for (i in 0..4) {
                            val lineY = mapY(i)
                            drawLine(
                                color = Color(0xFFE2E8F0),
                                start = Offset(w * 0.08f, lineY),
                                end = Offset(w * 0.92f, lineY),
                                strokeWidth = 1.dp.toPx()
                            )
                        }

                        // Coordinates for lines
                        // Quiz 1: 1 Mastered, 2 Not Mastered
                        // Midterm: 2 Mastered, 2 Not Mastered
                        // Quiz 3: 2 Mastered, 1 Not Mastered
                        val ym = listOf(mapY(1), mapY(2), mapY(2))
                        val yg = listOf(mapY(2), mapY(2), mapY(1))

                        // Draw connection paths
                        for (i in 0..1) {
                            // Mastered Line (Green)
                            drawLine(
                                color = Color(0xFF10B981),
                                start = Offset(xs[i], ym[i]),
                                end = Offset(xs[i+1], ym[i+1]),
                                strokeWidth = 3.dp.toPx(),
                                cap = StrokeCap.Round
                            )
                            // Gap Line (Red)
                            drawLine(
                                color = Color(0xFFEF4444),
                                start = Offset(xs[i], yg[i]),
                                end = Offset(xs[i+1], yg[i+1]),
                                strokeWidth = 3.dp.toPx(),
                                cap = StrokeCap.Round
                            )
                        }

                        // Draw indicators and highlights
                        xs.forEachIndexed { i, x ->
                            val my = ym[i]
                            val gy = yg[i]

                            val isSelected = (selectedAssessmentId == assessments[i].assessment_id)

                            // Mastered indicator
                            if (isSelected) {
                                drawCircle(
                                    color = Color(0xFF10B981).copy(alpha = 0.25f),
                                    radius = 12.dp.toPx(),
                                    center = Offset(x, my)
                                )
                            }
                            drawCircle(
                                color = Color(0xFF10B981),
                                radius = 6.dp.toPx(),
                                center = Offset(x, my)
                            )
                            drawCircle(
                                color = Color.White,
                                radius = 2.5f.dp.toPx(),
                                center = Offset(x, my)
                            )

                            // Gap indicator
                            if (isSelected) {
                                drawCircle(
                                    color = Color(0xFFEF4444).copy(alpha = 0.25f),
                                    radius = 12.dp.toPx(),
                                    center = Offset(x, gy)
                                )
                            }
                            drawCircle(
                                color = Color(0xFFEF4444),
                                radius = 6.dp.toPx(),
                                center = Offset(x, gy)
                            )
                            drawCircle(
                                color = Color.White,
                                radius = 2.5f.dp.toPx(),
                                center = Offset(x, gy)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Timeline X Axis Interactive Labels
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    assessments.forEach { ass ->
                        val isSel = (selectedAssessmentId == ass.assessment_id)
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .clickable { selectedAssessmentId = ass.assessment_id }
                                .padding(4.dp)
                        ) {
                            Text(
                                text = ass.type,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = ass.date,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Chart Legend
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(modifier = Modifier.size(8.dp).clip(RoundedCornerShape(2.dp)).background(Color(0xFF10B981)))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Mastered Skills", style = MaterialTheme.typography.labelSmall)
                    }
                    Spacer(modifier = Modifier.width(20.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(modifier = Modifier.size(8.dp).clip(RoundedCornerShape(2.dp)).background(Color(0xFFEF4444)))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Concept Gaps", style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        }

        // Mastery Milestones (Skill Conversions Highlights)
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.1f)),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.15f))
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = "Milestone Achievements",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = "Maverick Mastery Milestones",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Text(
                    text = "High-velocity progress demonstrating converted 'Not Mastered' topics into 'Mastered' competencies:",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                    modifier = Modifier.padding(vertical = 4.dp)
                )

                Spacer(modifier = Modifier.height(6.dp))

                ConversionMetricRow(
                    skillName = "Vector Resolution",
                    fromVal = "Gap (Quiz 1)",
                    toVal = "Mastered (Midterm)"
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.primary.copy(alpha = 0.08f), modifier = Modifier.padding(vertical = 4.dp))
                ConversionMetricRow(
                    skillName = "Applying Newton's 2nd Law",
                    fromVal = "Gap (Quiz 1)",
                    toVal = "Mastered (Midterm)"
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.primary.copy(alpha = 0.08f), modifier = Modifier.padding(vertical = 4.dp))
                ConversionMetricRow(
                    skillName = "Rotational Kinematics",
                    fromVal = "Gap (Midterm)",
                    toVal = "Mastered (Quiz 3)"
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.primary.copy(alpha = 0.08f), modifier = Modifier.padding(vertical = 4.dp))
                ConversionMetricRow(
                    skillName = "Gravitational Potential Energy",
                    fromVal = "Gap (Midterm)",
                    toVal = "Mastered (Quiz 3)"
                )
            }
        }

        // Current overall strengths & weaknesses block (Binary Format)
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Strengths & Weaknesses Tracker",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Clean binary evaluation metrics mapped across your parsed syllabus syllabus.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                )

                Spacer(modifier = Modifier.height(12.dp))

                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    latestSkillsState.forEach { (topic, status) ->
                        val isMastered = status == "Mastered"
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isMastered) Color(0xFF10B981).copy(alpha = 0.06f) else Color(0xFFEF4444).copy(alpha = 0.06f))
                                .border(
                                    width = 1.dp,
                                    color = (if (isMastered) Color(0xFF10B981) else Color(0xFFEF4444)).copy(alpha = 0.2f),
                                    shape = RoundedCornerShape(8.dp)
                                )
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = if (isMastered) Icons.Default.Check else Icons.Default.Close,
                                    contentDescription = null,
                                    tint = if (isMastered) Color(0xFF10B981) else Color(0xFFEF4444),
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = topic,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }

                            // State tag
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (isMastered) Color(0xFF12B77A) else Color(0xFFF05252))
                                    .padding(horizontal = 10.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = status.uppercase(),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Black,
                                    color = Color.White,
                                    fontSize = 10.sp
                                )
                            }
                        }
                    }
                }
            }
        }

        // Detailed report view details card
        selectedAssessment?.let { ass ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.15f)),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.25f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Assessment Scorecard: ${ass.type}",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.secondary
                            )
                            Text(
                                text = "Examining date: ${ass.date}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                            )
                        }

                        // Compact pill with type code
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(MaterialTheme.colorScheme.secondary.copy(alpha = 0.15f))
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = ass.assessment_id.uppercase(),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Black,
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.15f))
                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "Tested Topic Core Performance Indicators",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        ass.skills.forEach { sk ->
                            val mastery = sk.status == "Mastered"
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.6f))
                                    .padding(horizontal = 8.dp, vertical = 6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = if (mastery) Icons.Default.Check else Icons.Default.Close,
                                        contentDescription = null,
                                        tint = if (mastery) Color(0xFF10B981) else Color(0xFFEF4444),
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = sk.topic,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                Text(
                                    text = if (mastery) "NAILED IT" else "GAPS DETECTED",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Black,
                                    color = if (mastery) Color(0xFF10B981) else Color(0xFFEF4444),
                                    fontSize = 9.sp
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(30.dp))
    }
}

@Composable
fun ConversionMetricRow(skillName: String, fromVal: String, toVal: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = skillName,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(fromVal, style = MaterialTheme.typography.labelSmall, color = Color(0xFFEF4444))
                Icon(Icons.Default.ArrowForward, contentDescription = "Transition", modifier = Modifier.size(10.dp), tint = MaterialTheme.colorScheme.primary)
                Text(toVal, style = MaterialTheme.typography.labelSmall, color = Color(0xFF10B981), fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun ClassAnalyticsContent(
    savedEvaluations: List<EvaluationEntity>,
    onBackToLab: () -> Unit
) {
    if (savedEvaluations.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(260.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    Icons.Default.Info,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.3f),
                    modifier = Modifier.size(48.dp)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "No students logged yet.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f)
                )
                TextButton(onClick = onBackToLab) {
                    Text("Create Student Evaluation Case")
                }
            }
        }
        return
    }

    val totalCases = savedEvaluations.size
    val studentNames = savedEvaluations.map { it.studentName }.distinct()
    val mathCount = savedEvaluations.count { it.subject == "Math" }
    val physicsCount = savedEvaluations.count { it.subject == "Physics" }
    val chemistryCount = savedEvaluations.count { it.subject == "Chemistry" }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.2f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Performance Diagnostics Overview",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(text = "$totalCases", style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Black)
                    Text(text = "Total Cases", style = MaterialTheme.typography.labelSmall)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(text = "${studentNames.size}", style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Black)
                    Text(text = "Students Profiled", style = MaterialTheme.typography.labelSmall)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(text = "3.1 Pro", style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Black, color = MaterialTheme.colorScheme.secondary)
                    Text(text = "Diagnostic Model", style = MaterialTheme.typography.labelSmall)
                }
            }
        }
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Domain Case Spread",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(12.dp))

            val mathWeight = mathCount.toFloat() / totalCases
            val physicsWeight = physicsCount.toFloat() / totalCases
            val chemistryWeight = chemistryCount.toFloat() / totalCases

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(14.dp)
                    .clip(RoundedCornerShape(7.dp))
            ) {
                if (mathCount > 0) {
                    Box(
                        modifier = Modifier
                            .weight(mathWeight.coerceAtLeast(0.01f))
                            .fillMaxHeight()
                            .background(Color(0xFF0D9488))
                    )
                }
                if (physicsCount > 0) {
                    Box(
                        modifier = Modifier
                            .weight(physicsWeight.coerceAtLeast(0.01f))
                            .fillMaxHeight()
                            .background(Color(0xFF2563EB))
                    )
                }
                if (chemistryCount > 0) {
                    Box(
                        modifier = Modifier
                            .weight(chemistryWeight.coerceAtLeast(0.01f))
                            .fillMaxHeight()
                            .background(Color(0xFFD97706))
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.size(10.dp).clip(RoundedCornerShape(2.dp)).background(Color(0xFF0D9488)))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(text = "Math: $mathCount", style = MaterialTheme.typography.labelSmall)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.size(10.dp).clip(RoundedCornerShape(2.dp)).background(Color(0xFF2563EB)))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(text = "Physics: $physicsCount", style = MaterialTheme.typography.labelSmall)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.size(10.dp).clip(RoundedCornerShape(2.dp)).background(Color(0xFFD97706)))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(text = "Chem: $chemistryCount", style = MaterialTheme.typography.labelSmall)
                }
            }
        }
    }

    var selectedStudentNameForProfiler by remember { mutableStateOf(studentNames.firstOrNull() ?: "") }
    var dropdownExpanded by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Global Student Profiler",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Box {
                    TextButton(onClick = { dropdownExpanded = true }) {
                        Text(selectedStudentNameForProfiler)
                        Icon(Icons.Default.Person, contentDescription = null, modifier = Modifier.size(16.dp))
                    }
                    DropdownMenu(
                        expanded = dropdownExpanded,
                        onDismissRequest = { dropdownExpanded = false }
                    ) {
                        studentNames.forEach { name ->
                            DropdownMenuItem(
                                text = { Text(name) },
                                onClick = {
                                    selectedStudentNameForProfiler = name
                                    dropdownExpanded = false
                                }
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            val filteredEvaluations = savedEvaluations.filter { it.studentName.equals(selectedStudentNameForProfiler, ignoreCase = true) }
            val studentMasteredSkills = filteredEvaluations.flatMap { EvaluationParser.jsonToList(it.masteredSkillsJson) }.distinct()
            val studentGapSkills = filteredEvaluations.flatMap { EvaluationParser.jsonToList(it.gapSkillsJson) }.distinct()

            Text(
                text = "Demonstrated Masteries (${studentMasteredSkills.size})",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF10B981)
            )

            if (studentMasteredSkills.isEmpty()) {
                Text(
                    text = "No demonstrated masteries fully logged yet.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                    modifier = Modifier.padding(vertical = 4.dp)
                )
            } else {
                FlowRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    studentMasteredSkills.forEach { skill ->
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color(0xFF10B981).copy(alpha = 0.1f))
                                .border(1.dp, Color(0xFF10B981).copy(alpha = 0.25f))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "✓ $skill",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFF0F766E),
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Observed Concept Gaps (${studentGapSkills.size})",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = Color(0xFFEF4444)
            )

            if (studentGapSkills.isEmpty()) {
                Text(
                    text = "No gaps detected yet. Student is operating with clean success!",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                    modifier = Modifier.padding(vertical = 4.dp)
                )
            } else {
                FlowRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    studentGapSkills.forEach { gap ->
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color(0xFFEF4444).copy(alpha = 0.1f))
                                .border(1.dp, Color(0xFFEF4444).copy(alpha = 0.25f))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "⚡ $gap",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFFB91C1C),
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }

    Spacer(modifier = Modifier.height(30.dp))
}
