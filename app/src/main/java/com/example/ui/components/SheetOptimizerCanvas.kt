package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke

import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.SheetResult

@Composable
fun SheetOptimizerCanvas(
    sheetResult: SheetResult,
    modifier: Modifier = Modifier
) {
    val sheetW = sheetResult.sheetWidth.toFloat()
    val sheetH = sheetResult.sheetHeight.toFloat()

    val colorsList = listOf(
        Color(0xFFD48C46), // Wood Amber
        Color(0xFF38BDF8), // CNC Blue
        Color(0xFF4ADE80), // Green
        Color(0xFFFB923C), // Orange
        Color(0xFFA855F7), // Purple
        Color(0xFFEC4899), // Pink
        Color(0xFFFACC15)  // Yellow
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(Color(0xFF1E1813), shape = RoundedCornerShape(12.dp))
            .border(1.dp, Color(0xFF3D3228), shape = RoundedCornerShape(12.dp))
            .padding(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "اللوح #${sheetResult.sheetIndex + 1} (${sheetResult.sheetWidth}x${sheetResult.sheetHeight} مم)",
                color = Color.White,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "استغلال: ${String.format("%.1f", sheetResult.usedAreaPercentage)}%",
                color = if (sheetResult.usedAreaPercentage >= 80f) Color(0xFF4ADE80) else Color(0xFFFB923C),
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
                .background(Color(0xFF14100C), shape = RoundedCornerShape(8.dp))
                .border(1.dp, Color(0xFF524438), shape = RoundedCornerShape(8.dp))
        ) {
            Canvas(modifier = Modifier.fillMaxSize().padding(8.dp)) {
                val canvasW = size.width
                val canvasH = size.height

                val scaleX = canvasW / sheetW
                val scaleY = canvasH / sheetH

                // Outer MDF Sheet Boundary
                drawRect(
                    color = Color(0xFF3D3228),
                    size = Size(canvasW, canvasH),
                    style = Stroke(width = 3f)
                )

                // Placed Parts
                sheetResult.placedParts.forEachIndexed { idx, part ->
                    val px = part.x * scaleX
                    val py = part.y * scaleY
                    val pw = part.width * scaleX
                    val ph = part.height * scaleY

                    val color = colorsList[idx % colorsList.size]

                    // Fill Part Box
                    drawRect(
                        color = color.copy(alpha = 0.35f),
                        topLeft = Offset(px, py),
                        size = Size(pw, ph)
                    )

                    // Stroke Part Boundary
                    drawRect(
                        color = color,
                        topLeft = Offset(px, py),
                        size = Size(pw, ph),
                        style = Stroke(width = 2f)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "عدد القطع المركبة: ${sheetResult.placedParts.size} قطعة",
            color = Color(0xFFD3C5B7),
            fontSize = 12.sp
        )
    }
}
