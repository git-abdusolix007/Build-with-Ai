package com.example.viewmodel

import androidx.compose.ui.graphics.Color

data class DrawingPoint(
    val x: Float,
    val y: Float
)

data class DrawingStroke(
    val points: List<DrawingPoint>,
    val color: Color = Color.White,
    val width: Float = 6f
)

data class StemTemplate(
    val id: String,
    val title: String,
    val subject: String, // "Math", "Physics", "Chemistry"
    val topic: String,
    val question: String,
    val detailInstructions: String,
    val initialStrokes: List<DrawingStroke> = emptyList()
)
