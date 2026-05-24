package com.example.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "evaluations")
data class EvaluationEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val studentName: String,
    val subject: String, // Math, Physics, Chemistry
    val topic: String, // e.g., Calculus, Mechanics, Stoichiometry
    val questionText: String,
    val solutionBase64: String?, // Handwritten student solution
    val timestamp: Long = System.currentTimeMillis(),
    val rawResponse: String, // Entire Gemini raw JSON/markdown response
    val workflowSummary: String, // Section 2 Student Workflow Analysis
    val masteredSkillsJson: String, // Section 3 JSON list
    val gapSkillsJson: String, // Section 4 JSON list
    val nextStepRecommendation: String // Section 5 recommendation
)
