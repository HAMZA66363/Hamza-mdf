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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.random.Random

@Composable
fun ProjectQrCodeCard(
    projectTitle: String,
    clientName: String,
    status: String,
    finalPrice: Double,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(Color(0xFF1E1813), shape = RoundedCornerShape(16.dp))
            .border(1.dp, Color(0xFF3D3228), shape = RoundedCornerShape(16.dp))
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = projectTitle,
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "العميل: $clientName",
                    color = Color(0xFFD3C5B7),
                    fontSize = 12.sp
                )
            }
            Box(
                modifier = Modifier
                    .background(Color(0xFF33200F), shape = RoundedCornerShape(20.dp))
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text(
                    text = status,
                    color = Color(0xFFD48C46),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Visual QR Code Matrix
        Box(
            modifier = Modifier
                .size(130.dp)
                .background(Color.White, shape = RoundedCornerShape(12.dp))
                .border(3.dp, Color(0xFFD48C46), shape = RoundedCornerShape(12.dp))
                .padding(10.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val grid = 12
                val cellW = size.width / grid
                val cellH = size.height / grid

                // Seeded pattern based on project title
                val rand = Random(projectTitle.hashCode())

                for (r in 0 until grid) {
                    for (c in 0 until grid) {
                        // Position corner alignment targets
                        val isCorner = (r < 3 && c < 3) || (r < 3 && c > grid - 4) || (r > grid - 4 && c < 3)
                        val shouldFill = if (isCorner) {
                            true
                        } else {
                            rand.nextBoolean()
                        }

                        if (shouldFill) {
                            drawRect(
                                color = Color.Black,
                                topLeft = Offset(c * cellW, r * cellH),
                                size = Size(cellW - 0.5f, cellH - 0.5f)
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = "رمز QR المشروع للمصنع والعميل",
            color = Color(0xFF38BDF8),
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = "إجمالي التكلفة: $finalPrice $",
            color = Color(0xFF4ADE80),
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold
        )
    }
}
