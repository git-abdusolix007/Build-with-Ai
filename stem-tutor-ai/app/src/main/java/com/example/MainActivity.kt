package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import com.example.database.AppDatabase
import com.example.database.EvaluationRepository
import com.example.ui.components.DiagnosticianDashboard
import com.example.ui.theme.MyApplicationTheme
import com.example.viewmodel.EvaluationViewModel
import com.example.viewmodel.EvaluationViewModelFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Core data architectures layers
        val database = AppDatabase.getDatabase(applicationContext)
        val repository = EvaluationRepository(database.evaluationDao())
        val factory = EvaluationViewModelFactory(repository, applicationContext)

        setContent {
            MyApplicationTheme {
                val viewModel: EvaluationViewModel by viewModels { factory }
                DiagnosticianDashboard(
                    viewModel = viewModel,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}
