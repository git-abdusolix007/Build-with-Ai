package com.example.viewmodel

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.util.Base64
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.BuildConfig
import com.example.database.AppDatabase
import com.example.database.EvaluationEntity
import com.example.database.EvaluationRepository
import com.example.network.Content
import com.example.network.EvaluationParser
import com.example.network.GeminiApiClient
import com.example.network.GenerateContentRequest
import com.example.network.InlineData
import com.example.network.Part
import com.example.network.ParsedEvaluation
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream

class EvaluationViewModel(
    private val repository: EvaluationRepository,
    private val context: Context
) : ViewModel() {

    // SharedPreferences for API Key
    private val prefs = context.getSharedPreferences("stem_tutor_prefs", Context.MODE_PRIVATE)

    private val _userApiKey = MutableStateFlow(prefs.getString("gemini_api_key", "") ?: "")
    val userApiKey = _userApiKey.asStateFlow()

    fun saveApiKey(key: String) {
        _userApiKey.value = key
        prefs.edit().putString("gemini_api_key", key).apply()
    }

    // Logged in user status
    private val _loggedInUser = MutableStateFlow(prefs.getString("logged_in_user", "") ?: "")
    val loggedInUser = _loggedInUser.asStateFlow()

    fun login(username: String) {
        _loggedInUser.value = username
        prefs.edit().putString("logged_in_user", username).apply()
    }

    fun logout() {
        _loggedInUser.value = ""
        prefs.edit().remove("logged_in_user").apply()
    }

    // Saved Evaluations List
    val savedEvaluations: StateFlow<List<EvaluationEntity>> = repository.allEvaluations
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Form states
    private val _studentName = MutableStateFlow("Jane Doe")
    val studentName = _studentName.asStateFlow()

    private val _selectedSubject = MutableStateFlow("Math")
    val selectedSubject = _selectedSubject.asStateFlow()

    private val _selectedTopic = MutableStateFlow("Limits & Series")
    val selectedTopic = _selectedTopic.asStateFlow()

    private val _questionText = MutableStateFlow(StemTemplatesProvider.templates[0].question)
    val questionText = _questionText.asStateFlow()

    // Interactive Handwriting Canvas states
    private val _activeDrawingStrokes = MutableStateFlow<List<DrawingStroke>>(StemTemplatesProvider.templates[0].initialStrokes)
    val activeDrawingStrokes = _activeDrawingStrokes.asStateFlow()

    private val _strokeHistory = MutableStateFlow<List<List<DrawingStroke>>>(emptyList())

    private val _activeTemplateId = MutableStateFlow<String?>("math_taylor")
    val activeTemplateId = _activeTemplateId.asStateFlow()

    // Mode choice: "draw" or "upload"
    private val _inputMode = MutableStateFlow("draw") // "draw" or "upload"
    val inputMode = _inputMode.asStateFlow()

    // Uploaded Image Base64 & Bitmap preview states
    private val _uploadedImageBase64 = MutableStateFlow<String?>(null)
    val uploadedImageBase64 = _uploadedImageBase64.asStateFlow()

    private val _uploadedImageBitmap = MutableStateFlow<Bitmap?>(null)
    val uploadedImageBitmap = _uploadedImageBitmap.asStateFlow()

    // Loading & Network state
    private val _isEvaluating = MutableStateFlow(false)
    val isEvaluating = _isEvaluating.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage = _errorMessage.asStateFlow()

    // Current diagnostic evaluation output
    private val _currentEvaluation = MutableStateFlow<ParsedEvaluation?>(null)
    val currentEvaluation = _currentEvaluation.asStateFlow()

    // Currently selected evaluation details from history
    private val _selectedHistoryEvaluation = MutableStateFlow<EvaluationEntity?>(null)
    val selectedHistoryEvaluation = _selectedHistoryEvaluation.asStateFlow()

    fun setInputMode(mode: String) {
        _inputMode.value = mode
    }

    fun setUploadedImage(bitmap: Bitmap) {
        _uploadedImageBitmap.value = bitmap
        viewModelScope.launch(Dispatchers.Default) {
            val outputStream = ByteArrayOutputStream()
            bitmap.compress(Bitmap.CompressFormat.JPEG, 85, outputStream)
            val byteArray = outputStream.toByteArray()
            val base64Str = Base64.encodeToString(byteArray, Base64.NO_WRAP)
            _uploadedImageBase64.value = base64Str
        }
    }

    fun clearUploadedImage() {
        _uploadedImageBitmap.value = null
        _uploadedImageBase64.value = null
    }

    fun onStudentNameChanged(name: String) {
        _studentName.value = name
    }

    fun onSubjectChanged(subject: String) {
        _selectedSubject.value = subject
        // Automatically set topic helper
        _selectedTopic.value = when (subject) {
            "Math" -> "Limits & Series"
            "Physics" -> "Mechanics / Inclines"
            "Chemistry" -> "Stoichiometry"
            else -> "General Content"
        }
    }

    fun onTopicChanged(topic: String) {
        _selectedTopic.value = topic
    }

    fun onQuestionChanged(question: String) {
        _questionText.value = question
        _activeTemplateId.value = null // custom text
    }

    fun onDrawingStrokeAdded(stroke: DrawingStroke) {
        val currentList = _activeDrawingStrokes.value
        _strokeHistory.value = _strokeHistory.value + listOf(currentList)
        _activeDrawingStrokes.value = currentList + listOf(stroke)
    }

    fun onDrawingUndo() {
        val history = _strokeHistory.value
        if (history.isNotEmpty()) {
            _activeDrawingStrokes.value = history.last()
            _strokeHistory.value = history.subList(0, history.size - 1)
        }
    }

    fun onDrawingClear() {
        _strokeHistory.value = _strokeHistory.value + listOf(_activeDrawingStrokes.value)
        _activeDrawingStrokes.value = emptyList()
        _activeTemplateId.value = null
    }

    fun onSelectTemplate(template: StemTemplate) {
        _activeTemplateId.value = template.id
        _selectedSubject.value = template.subject
        _selectedTopic.value = template.topic
        _questionText.value = template.question
        _activeDrawingStrokes.value = template.initialStrokes
        _strokeHistory.value = emptyList()
    }

    fun selectHistoryEvaluation(evaluation: EvaluationEntity?) {
        _selectedHistoryEvaluation.value = evaluation
    }

    fun deleteEvaluation(id: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.deleteEvaluationById(id)
            if (_selectedHistoryEvaluation.value?.id == id) {
                _selectedHistoryEvaluation.value = null
            }
        }
    }

    fun clearAllEvaluations() {
        viewModelScope.launch(Dispatchers.IO) {
            repository.deleteAll()
            _selectedHistoryEvaluation.value = null
        }
    }

    // Convert strokes list into an educational blackboard-themed JPEG image in base64 string
    private suspend fun renderStrokesToBase64(
        strokes: List<DrawingStroke>,
        width: Int = 500,
        height: Int = 300
    ): String = withContext(Dispatchers.Default) {
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        // Draw slate blackboard background
        val bgPaint = Paint().apply {
            color = android.graphics.Color.parseColor("#121824") // Space Slate Blue
            style = Paint.Style.FILL
        }
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)

        // Draw subgrid graph lines for chalkboard math feeling
        val gridPaint = Paint().apply {
            color = android.graphics.Color.parseColor("#1C2638")
            strokeWidth = 1f
            style = Paint.Style.STROKE
        }
        val gridSpacing = 40f
        var x = 0f
        while (x < width) {
            canvas.drawLine(x, 0f, x, height.toFloat(), gridPaint)
            x += gridSpacing
        }
        var y = 0f
        while (y < height) {
            canvas.drawLine(0f, y, width.toFloat(), y, gridPaint)
            y += gridSpacing
        }

        // Draw customized handwriting strokes
        val strokePaint = Paint().apply {
            style = Paint.Style.STROKE
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
            isAntiAlias = true
        }

        for (stroke in strokes) {
            if (stroke.points.size < 2) continue
            strokePaint.color = stroke.color.toArgb()
            strokePaint.strokeWidth = stroke.width
            val path = Path()
            path.moveTo(stroke.points[0].x, stroke.points[0].y)
            for (i in 1 until stroke.points.size) {
                path.lineTo(stroke.points[i].x, stroke.points[i].y)
            }
            canvas.drawPath(path, strokePaint)
        }

        // Convert to Base64 JPEG byte stream
        val outputStream = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.JPEG, 85, outputStream)
        val byteArray = outputStream.toByteArray()
        Base64.encodeToString(byteArray, Base64.NO_WRAP)
    }

    fun evaluateSolution() {
        _isEvaluating.value = true
        _errorMessage.value = null
        _currentEvaluation.value = null

        viewModelScope.launch(Dispatchers.IO) {
            var apiKey = _userApiKey.value.trim()
            if (apiKey.isEmpty()) {
                apiKey = BuildConfig.GEMINI_API_KEY
            }
            if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY" || apiKey == "null") {
                withContext(Dispatchers.Main) {
                    _isEvaluating.value = false
                    _errorMessage.value = "Gemini API key is unconfigured. Please enter your Gemini API Key in the settings input field at the top of the page."
                }
                return@launch
            }

            try {
                // Determine which source image base64 to use: canvas vs upload
                val base64Image = if (_inputMode.value == "upload") {
                    val uploaded = _uploadedImageBase64.value
                    if (uploaded == null) {
                        withContext(Dispatchers.Main) {
                            _isEvaluating.value = false
                            _errorMessage.value = "Please upload an image of your handwritten solution first, or switch back to Handwriting Canvas mode."
                        }
                        return@launch
                    }
                    uploaded
                } else {
                    renderStrokesToBase64(_activeDrawingStrokes.value)
                }

                val prompt = """
                    You are an expert Educational Diagnostician and STEM Tutor. Examine the attached handwriting image showing a student's handwritten step-by-step solution.

                    Problem Statement (Original Question):
                    $(_questionText.value)

                    Subject Domain: $(_selectedSubject.value)
                    Core Topic: $(_selectedTopic.value)

                    Evaluate the student's solution meticulously. Solve the problem internally first, outline what concepts or formulas are required (algebra, trigonometry, chemical balancing constants), and identify their exact successes and errors.
                    
                    You MUST return your response as a valid JSON object matching the following structure:
                    {
                      "problemBreakdown": "A brief 2-3 sentence description of core topics and specific underlying micro-skills required to complete this solution",
                      "workflowAnalysis": "A short paragraph summarizing the student's approach, what track they took, and a brief statement on their algebraic or conceptual layout",
                      "masteredSkills": ["Skill A successfully executed", "Skill B successfully executed"],
                      "skillGaps": ["Specific Conceptual Gap: detailed description of formula/law misunderstanding, or 'None detected'", "Specific Execution Error: detailed description of mathematical/arithmetic processing errors, or 'None detected'"],
                      "recommendation": "Provide one highly actionable exercise, mental check, or target topic to review that will immediately resolve this concept/error gap before they try another similar issue"
                    }
                """.trimIndent()

                val requestBody = GenerateContentRequest(
                    contents = listOf(
                        Content(
                            parts = listOf(
                                Part(text = prompt),
                                Part(inlineData = InlineData(mimeType = "image/jpeg", data = base64Image))
                            )
                        )
                    ),
                    generationConfig = com.example.network.GenerationConfig(
                        temperature = 0.2f,
                        responseMimeType = "application/json"
                    )
                )

                // Call direct REST API using the user-requested "gemini-3.1-flash-lite" model for structured outputs
                val response = GeminiApiClient.service.generateContent(
                    model = "gemini-3.1-flash-lite",
                    apiKey = apiKey,
                    request = requestBody
                )

                val generatedText = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
                
                if (generatedText != null) {
                    val parsed = EvaluationParser.parseMarkdown(generatedText)
                    
                    // Create and save to local database
                    val entity = EvaluationEntity(
                        studentName = _studentName.value.ifBlank { "Jane Doe" },
                        subject = _selectedSubject.value,
                        topic = _selectedTopic.value,
                        questionText = _questionText.value,
                        solutionBase64 = base64Image,
                        rawResponse = generatedText,
                        workflowSummary = parsed.workflowAnalysis,
                        masteredSkillsJson = EvaluationParser.listToJson(parsed.masteredSkills),
                        gapSkillsJson = EvaluationParser.listToJson(parsed.skillGaps),
                        nextStepRecommendation = parsed.recommendation
                    )

                    val savedId = repository.insertEvaluation(entity)
                    val completeEntity = entity.copy(id = savedId.toInt())

                    withContext(Dispatchers.Main) {
                        _currentEvaluation.value = parsed
                        _selectedHistoryEvaluation.value = completeEntity
                        _isEvaluating.value = false
                    }
                } else {
                    withContext(Dispatchers.Main) {
                        _isEvaluating.value = false
                        _errorMessage.value = "Gemini returned an empty diagnostic report. Please check the solution and try again."
                    }
                }

            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    _isEvaluating.value = false
                    _errorMessage.value = "Evaluation error: ${e.localizedMessage ?: e.message}"
                }
            }
        }
    }
}

// Factory to instantiate the ViewModel with the database context
class EvaluationViewModelFactory(
    private val repository: EvaluationRepository,
    private val context: Context
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(EvaluationViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return EvaluationViewModel(repository, context) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
