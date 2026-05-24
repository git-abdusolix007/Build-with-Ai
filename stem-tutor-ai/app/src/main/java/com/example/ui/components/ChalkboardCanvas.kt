package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import com.example.viewmodel.DrawingPoint
import com.example.viewmodel.DrawingStroke

@Composable
fun ChalkboardCanvas(
    strokes: List<DrawingStroke>,
    onStrokeAdded: (DrawingStroke) -> Unit,
    currentColor: Color = Color.White,
    currentWidth: Float = 6f,
    modifier: Modifier = Modifier
) {
    val currentPoints = remember { mutableStateListOf<DrawingPoint>() }

    Canvas(
        modifier = modifier
            .pointerInput(currentColor, currentWidth) {
                detectDragGestures(
                    onDragStart = { offset ->
                        currentPoints.clear()
                        currentPoints.add(DrawingPoint(offset.x, offset.y))
                    },
                    onDrag = { change, _ ->
                        change.consume()
                        val newPoint = DrawingPoint(change.position.x, change.position.y)
                        currentPoints.add(newPoint)
                    },
                    onDragEnd = {
                        if (currentPoints.isNotEmpty()) {
                            onStrokeAdded(
                                DrawingStroke(
                                    points = currentPoints.toList(),
                                    color = currentColor,
                                    width = currentWidth
                                )
                            )
                            currentPoints.clear()
                        }
                    }
                )
            }
    ) {
        // Draw the static strokes stored in ViewModel
        for (stroke in strokes) {
            if (stroke.points.size < 2) continue
            val path = Path().apply {
                moveTo(stroke.points[0].x, stroke.points[0].y)
                for (i in 1 until stroke.points.size) {
                    lineTo(stroke.points[i].x, stroke.points[i].y)
                }
            }
            drawPath(
                path = path,
                color = stroke.color,
                style = Stroke(
                    width = stroke.width,
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round
                )
            )
        }

        // Draw the temporary stroke currently in active drag
        if (currentPoints.size >= 2) {
            val path = Path().apply {
                moveTo(currentPoints[0].x, currentPoints[0].y)
                for (i in 1 until currentPoints.size) {
                    lineTo(currentPoints[i].x, currentPoints[i].y)
                }
            }
            drawPath(
                path = path,
                color = currentColor,
                style = Stroke(
                    width = currentWidth,
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round
                )
            )
        }
    }
}
