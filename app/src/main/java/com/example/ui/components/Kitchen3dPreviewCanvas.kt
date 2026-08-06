package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun Kitchen3dPreviewCanvas(
    finishName: String = "أكريليك رمادي فاخر",
    finishColor: Color = Color(0xFF475569),
    hasTallOven: Boolean = true,
    hasIsland: Boolean = false,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(Color(0xFF1E1813), shape = RoundedCornerShape(16.dp))
            .border(1.dp, Color(0xFF3D3228), shape = RoundedCornerShape(16.dp))
            .padding(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "معاينة التصميم 3D Interactive",
                color = Color.White,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = finishName,
                color = Color(0xFFD48C46),
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(220.dp)
                .background(Color(0xFF14100C), shape = RoundedCornerShape(12.dp))
                .border(1.dp, Color(0xFF3D3228), shape = RoundedCornerShape(12.dp))
        ) {
            Canvas(modifier = Modifier.fillMaxSize().padding(12.dp)) {
                val w = size.width
                val h = size.height

                // Wall background grid lines
                for (i in 0..10) {
                    val x = i * (w / 10f)
                    drawLine(
                        color = Color(0xFF2A221B),
                        start = Offset(x, 0f),
                        end = Offset(x, h),
                        strokeWidth = 1f
                    )
                }

                // 1. Tall Oven Column (Left side if enabled)
                val ovenWidth = if (hasTallOven) w * 0.18f else 0f
                if (hasTallOven) {
                    val ovenTop = h * 0.12f
                    val ovenH = h * 0.78f
                    drawRect(
                        color = finishColor.copy(alpha = 0.9f),
                        topLeft = Offset(w * 0.05f, ovenTop),
                        size = Size(ovenWidth, ovenH)
                    )
                    drawRect(
                        color = Color(0xFF38BDF8),
                        topLeft = Offset(w * 0.05f, ovenTop),
                        size = Size(ovenWidth, ovenH),
                        style = Stroke(width = 2f)
                    )

                    // Oven Cutout / Built-in
                    val ovenCutoutY = ovenTop + (ovenH * 0.35f)
                    drawRect(
                        color = Color(0xFF0F172A),
                        topLeft = Offset(w * 0.06f, ovenCutoutY),
                        size = Size(ovenWidth * 0.85f, ovenH * 0.28f)
                    )
                    // Oven Glass Glow
                    drawRect(
                        color = Color(0xFFFB923C).copy(alpha = 0.4f),
                        topLeft = Offset(w * 0.08f, ovenCutoutY + 10f),
                        size = Size(ovenWidth * 0.7f, ovenH * 0.2f)
                    )
                }

                // 2. Base Cabinets (Bottom row)
                val baseLeft = w * 0.05f + ovenWidth + (if (hasTallOven) 10f else 0f)
                val baseW = w * 0.88f - ovenWidth
                val baseTop = h * 0.52f
                val baseH = h * 0.38f

                drawRect(
                    color = finishColor,
                    topLeft = Offset(baseLeft, baseTop),
                    size = Size(baseW, baseH)
                )
                drawRect(
                    color = Color.White.copy(alpha = 0.3f),
                    topLeft = Offset(baseLeft, baseTop),
                    size = Size(baseW, baseH),
                    style = Stroke(width = 2f)
                )

                // Base Cabinet Door Separators
                val cabinetDoors = 4
                val doorW = baseW / cabinetDoors
                for (i in 1 until cabinetDoors) {
                    val doorX = baseLeft + (i * doorW)
                    drawLine(
                        color = Color.Black.copy(alpha = 0.4f),
                        start = Offset(doorX, baseTop),
                        end = Offset(doorX, baseTop + baseH),
                        strokeWidth = 2f
                    )
                    // Metallic Handles
                    drawLine(
                        color = Color(0xFFE2E8F0),
                        start = Offset(doorX - 12f, baseTop + 15f),
                        end = Offset(doorX - 2f, baseTop + 15f),
                        strokeWidth = 3f
                    )
                }

                // 3. Countertop Marble / Quartz
                val marbleH = h * 0.06f
                val marbleTop = baseTop - marbleH
                drawRect(
                    color = Color(0xFFF1F5F9), // White Marble
                    topLeft = Offset(baseLeft - 8f, marbleTop),
                    size = Size(baseW + 16f, marbleH)
                )
                // Marble Edge
                drawRect(
                    color = Color(0xFF94A3B8),
                    topLeft = Offset(baseLeft - 8f, marbleTop),
                    size = Size(baseW + 16f, marbleH),
                    style = Stroke(width = 2f)
                )

                // 4. Upper Wall Cabinets (Top row)
                val upperTop = h * 0.12f
                val upperH = h * 0.32f
                drawRect(
                    color = finishColor.copy(alpha = 0.82f),
                    topLeft = Offset(baseLeft, upperTop),
                    size = Size(baseW, upperH)
                )
                drawRect(
                    color = Color(0xFFD48C46),
                    topLeft = Offset(baseLeft, upperTop),
                    size = Size(baseW, upperH),
                    style = Stroke(width = 2f)
                )

                // Upper Cabinet Doors
                val upperDoorW = baseW / cabinetDoors
                for (i in 1 until cabinetDoors) {
                    val uX = baseLeft + (i * upperDoorW)
                    drawLine(
                        color = Color.Black.copy(alpha = 0.3f),
                        start = Offset(uX, upperTop),
                        end = Offset(uX, upperTop + upperH),
                        strokeWidth = 2f
                    )
                }

                // LED Under-Cabinet Lighting Bar
                drawLine(
                    color = Color(0xFFFEF08A), // LED warm glow
                    start = Offset(baseLeft, upperTop + upperH),
                    end = Offset(baseLeft + baseW, upperTop + upperH),
                    strokeWidth = 4f
                )

                // 5. Island (If enabled)
                if (hasIsland) {
                    val islandW = w * 0.5f
                    val islandH = h * 0.22f
                    val islandX = w * 0.25f
                    val islandY = h * 0.68f

                    val path = Path().apply {
                        moveTo(islandX, islandY)
                        lineTo(islandX + islandW, islandY)
                        lineTo(islandX + islandW + 20f, islandY + islandH)
                        lineTo(islandX - 20f, islandY + islandH)
                        close()
                    }
                    drawPath(path = path, color = Color(0xFF1E293B))
                    drawPath(path = path, color = Color(0xFFD48C46), style = Stroke(width = 2f))
                }
            }
        }
    }
}
